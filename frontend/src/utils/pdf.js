import html2canvas from 'html2canvas-pro'
import { jsPDF } from 'jspdf'

const A4_WIDTH_MM = 210
const A4_HEIGHT_MM = 297
const PAGE_MARGIN_MM = 7
const COLUMN_GAP_PX = 22
const COLUMN_PADDING_PX = 24
const ROW_PADDING_PX = 20
const BREAK_SELECTOR = [
  '.section-block',
  '.hero-card',
  '.about-block',
  '.skill-group',
  '.edu-card',
  '.honor-row',
  '.portfolio-card',
  '.timeline-item',
  '.contact-card'
].join(',')

function nextFrame() {
  return new Promise((resolve) => requestAnimationFrame(() => requestAnimationFrame(resolve)))
}

function relativeY(node, rootRect, scale, edge = 'bottom') {
  const rect = node.getBoundingClientRect()
  return (rect[edge] - rootRect.top) * scale
}

function clusterPositions(items, tolerance) {
  const sorted = [...items].sort((a, b) => a.y - b.y)
  const groups = []

  sorted.forEach((item) => {
    const last = groups[groups.length - 1]
    if (last && item.y - last.last <= tolerance) {
      last.items.push(item)
      last.last = item.y
    } else {
      groups.push({ items: [item], last: item.y })
    }
  })

  return groups.map((group) => ({
    y: group.items.reduce((sum, item) => sum + item.y, 0) / group.items.length,
    count: group.items.length,
    weight: Math.max(...group.items.map((item) => item.weight || 0))
  }))
}

function breakWeight(node) {
  if (node.classList.contains('section-block') || node.classList.contains('hero-card')) return 4
  if (node.classList.contains('about-block') || node.classList.contains('edu-card')) return 3
  if (node.classList.contains('honor-row') || node.classList.contains('portfolio-card')) return 2
  return 1
}

function collectBreakCandidates(container, canvas) {
  const rect = container.getBoundingClientRect()
  if (!rect.width) return []

  const scale = canvas.width / rect.width
  const items = Array.from(container.querySelectorAll(BREAK_SELECTOR))
    .filter((node) => node.getClientRects().length && getComputedStyle(node).display !== 'none')
    .map((node) => ({
      y: relativeY(node, rect, scale),
      weight: breakWeight(node)
    }))
    .filter((item) => item.y > 8 && item.y < canvas.height - 8)

  items.push({ y: canvas.height - 1, weight: 0 })
  return clusterPositions(items, canvas.height * 0.012)
}

function collectHeadingTops(container, canvas) {
  const rect = container.getBoundingClientRect()
  if (!rect.width) return []

  const scale = canvas.width / rect.width
  return Array.from(container.querySelectorAll('h2, h3'))
    .filter((node) => node.getClientRects().length && getComputedStyle(node).display !== 'none')
    .map((node) => relativeY(node, rect, scale, 'top'))
    .filter((value) => value > 0 && value < canvas.height - 8)
}

function chooseBreak(candidates, headings, start, ideal, minGap) {
  const usable = candidates.filter((item) => item.y >= start + minGap && item.y <= ideal)
  if (!usable.length) return ideal

  usable.sort((a, b) =>
    b.weight - a.weight || b.count - a.count || b.y - a.y
  )
  let chosen = usable[0].y

  const orphan = headings.find((value) =>
    value > start + minGap && value <= chosen + 8 && chosen - value < 110
  )

  if (orphan !== undefined) {
    const earlier = candidates
      .filter((item) => item.y >= start + minGap && item.y <= orphan - 2)
      .sort((a, b) => b.weight - a.weight || b.y - a.y)[0]
    chosen = earlier ? earlier.y : orphan
  }

  return chosen
}

function splitColumn(container, canvas, maxSlicePx) {
  const candidates = collectBreakCandidates(container, canvas)
  const headings = collectHeadingTops(container, canvas)
  const breaks = [0]
  let y = 0

  while (y < canvas.height - 2) {
    let end = Math.min(y + maxSlicePx, canvas.height)

    if (end < canvas.height) {
      const preferred = chooseBreak(candidates, headings, y, end, maxSlicePx * 0.45)
      if (preferred > y + 8) end = preferred
    }

    if (canvas.height - end < 12) end = canvas.height
    if (end <= y) break

    breaks.push(end)
    y = end
  }

  if (breaks[breaks.length - 1] < canvas.height) breaks.push(canvas.height)
  return breaks
}

function sliceCanvas(source, start, end) {
  const height = Math.max(0, Math.min(end, source.height) - start)
  const slice = document.createElement('canvas')
  slice.width = source.width
  slice.height = height
  if (height > 0) {
    slice.getContext('2d').drawImage(
      source,
      0,
      start,
      source.width,
      height,
      0,
      0,
      source.width,
      height
    )
  }
  return slice
}

async function capture(element, backgroundColor) {
  return html2canvas(element, {
    useCORS: true,
    backgroundColor,
    scale: 2,
    windowWidth: window.innerWidth,
    scrollX: 0,
    scrollY: -window.scrollY
  })
}

function addSlice(pdf, data, backgroundColor, contentWidthMm, contentHeightMm) {
  const { left, right, gap, padding, rowPadding, background } = data
  const pageWidthPx = left.width + gap + right.width + padding * 2
  const contentHeightPx = Math.max(left.height, right.height)
  const pageHeightPx = contentHeightPx + rowPadding * 2
  if (!pageWidthPx || !contentHeightPx) return

  const page = document.createElement('canvas')
  page.width = pageWidthPx
  page.height = pageHeightPx
  const ctx = page.getContext('2d')
  ctx.fillStyle = background || backgroundColor || '#ffffff'
  ctx.fillRect(0, 0, page.width, page.height)
  if (left.height) ctx.drawImage(left, padding, rowPadding)
  if (right.height) ctx.drawImage(right, padding + left.width + gap, rowPadding)

  const imageHeightMm = page.height * contentWidthMm / page.width
  pdf.addImage(
    page.toDataURL('image/jpeg', 0.92),
    'JPEG',
    PAGE_MARGIN_MM,
    PAGE_MARGIN_MM,
    contentWidthMm,
    Math.min(imageHeightMm, contentHeightMm)
  )
}

export async function exportElementToPdf(element, fileName = 'resume') {
  if (!element) return

  document.documentElement.classList.add('pdf-exporting')
  await document.fonts?.ready
  await nextFrame()

  try {
    const backgroundColor = getComputedStyle(element).backgroundColor || '#ffffff'
    const contentWidthMm = A4_WIDTH_MM - PAGE_MARGIN_MM * 2
    const contentHeightMm = A4_HEIGHT_MM - PAGE_MARGIN_MM * 2
    const side = element.querySelector('.side-column')
    const content = element.querySelector('.content-column')
    const pdf = new jsPDF('p', 'mm', 'a4')

    if (side && content) {
      const [leftCanvas, rightCanvas] = await Promise.all([
        capture(side, backgroundColor),
        capture(content, backgroundColor)
      ])
      if (!leftCanvas.width || !rightCanvas.width) return

      const pageWidthPx = leftCanvas.width + COLUMN_GAP_PX + rightCanvas.width + COLUMN_PADDING_PX * 2
      const pxPerMm = pageWidthPx / contentWidthMm
      const maxSlicePx = contentHeightMm * pxPerMm - ROW_PADDING_PX * 2
      const leftBreaks = splitColumn(side, leftCanvas, maxSlicePx)
      const rightBreaks = splitColumn(content, rightCanvas, maxSlicePx)
      const pageCount = Math.max(leftBreaks.length - 1, rightBreaks.length - 1)

      for (let index = 0; index < pageCount; index += 1) {
        const left = sliceCanvas(
          leftCanvas,
          leftBreaks[index] ?? leftCanvas.height,
          leftBreaks[index + 1] ?? leftCanvas.height
        )
        const right = sliceCanvas(
          rightCanvas,
          rightBreaks[index] ?? rightCanvas.height,
          rightBreaks[index + 1] ?? rightCanvas.height
        )

        if (index > 0) pdf.addPage()
        addSlice(
          pdf,
          {
            left,
            right,
            gap: COLUMN_GAP_PX,
            padding: COLUMN_PADDING_PX,
            rowPadding: ROW_PADDING_PX,
            background: backgroundColor
          },
          backgroundColor,
          contentWidthMm,
          contentHeightMm
        )
      }
    } else {
      const canvas = await capture(element, backgroundColor)
      if (!canvas.width || !canvas.height) return

      const pxPerMm = canvas.width / contentWidthMm
      const maxSlicePx = contentHeightMm * pxPerMm
      const breaks = splitColumn(element, canvas, maxSlicePx)

      breaks.slice(0, -1).forEach((start, index) => {
        const slice = sliceCanvas(canvas, start, breaks[index + 1])
        if (index > 0) pdf.addPage()
        pdf.addImage(
          slice.toDataURL('image/jpeg', 0.92),
          'JPEG',
          PAGE_MARGIN_MM,
          PAGE_MARGIN_MM,
          contentWidthMm,
          slice.height / pxPerMm
        )
      })
    }

    pdf.save(`${fileName || 'resume'}.pdf`)
  } finally {
    document.documentElement.classList.remove('pdf-exporting')
  }
}

/**
 * 轻量 Markdown 渲染：先把文本整体转义，再按行解析成受控标签，
 * 输出结果可直接交给 v-html，不存在注入风险。
 *
 * 支持的语法：
 * - 段落 / 空行分段（段内单换行保留为 <br>）
 * - 标题 # ## ###
 * - 有序 / 无序列表（含缩进续行）
 * - 引用 >、分割线 ---、围栏代码块 ```、行内代码
 * - **粗体**、*斜体*、~~删除线~~、[文字](链接)、裸链接
 * - 中文小节标题【基本信息】这类本地问答格式
 */

const ESCAPE_MAP = {
  '&': '&amp;',
  '<': '&lt;',
  '>': '&gt;',
  '"': '&quot;',
  "'": '&#39;'
}

export function escapeHtml(value) {
  return String(value ?? '').replace(/[&<>"']/g, (char) => ESCAPE_MAP[char])
}

/** 纯文本：转义 + 换行转 <br>，用于访客提问等不需要 Markdown 的场景 */
export function renderPlainText(value) {
  return escapeHtml(value).replace(/\r\n?|\n/g, '<br>')
}

function inline(value) {
  let text = escapeHtml(value)

  text = text.replace(/`([^`\n]+)`/g, '<code>$1</code>')
  text = text.replace(/\*\*([^*\n]+)\*\*/g, '<strong>$1</strong>')
  text = text.replace(/__([^_\n]+)__/g, '<strong>$1</strong>')
  text = text.replace(/~~([^~\n]+)~~/g, '<del>$1</del>')
  text = text.replace(/(^|[^*])\*([^*\n]+)\*/g, '$1<em>$2</em>')
  text = text.replace(
    /\[([^\]]+)\]\((https?:\/\/[^\s)]+)\)/g,
    '<a href="$2" target="_blank" rel="noopener noreferrer">$1</a>'
  )
  text = text.replace(
    /(^|[\s(])(https?:\/\/[^\s<)]+)/g,
    '$1<a href="$2" target="_blank" rel="noopener noreferrer">$2</a>'
  )

  return text
}

const LIST_UL = /^[-*+]\s+(.*)$/
const LIST_OL = /^\d+[.)]\s+(.*)$/
const HEADING = /^(#{1,6})\s+(.*)$/
const SECTION = /^【(.+)】$/
const QUOTE = /^>\s?(.*)$/
const RULE = /^(-{3,}|\*{3,}|_{3,})$/
const FENCE = /^```/

export function renderMarkdown(source) {
  const lines = String(source ?? '').replace(/\r\n?/g, '\n').split('\n')
  const html = []

  let paragraph = []
  let list = null
  let quote = []
  let fence = null

  const flushParagraph = () => {
    if (!paragraph.length) return
    html.push(`<p>${paragraph.map(inline).join('<br>')}</p>`)
    paragraph = []
  }

  const flushList = () => {
    if (!list) return
    const items = list.items
      .map((rows) => `<li>${rows.map(inline).join('<br>')}</li>`)
      .join('')
    html.push(`<${list.tag}>${items}</${list.tag}>`)
    list = null
  }

  const flushQuote = () => {
    if (!quote.length) return
    html.push(`<blockquote>${quote.map(inline).join('<br>')}</blockquote>`)
    quote = []
  }

  const flushAll = () => {
    flushParagraph()
    flushList()
    flushQuote()
  }

  for (const raw of lines) {
    const line = raw.trim()

    if (fence) {
      if (FENCE.test(line)) {
        html.push(`<pre><code>${escapeHtml(fence.lines.join('\n'))}</code></pre>`)
        fence = null
      } else {
        fence.lines.push(raw)
      }
      continue
    }

    if (FENCE.test(line)) {
      flushAll()
      fence = { lines: [] }
      continue
    }

    if (!line) {
      flushAll()
      continue
    }

    if (RULE.test(line)) {
      flushAll()
      html.push('<hr>')
      continue
    }

    const heading = HEADING.exec(line)
    if (heading) {
      flushAll()
      const level = Math.min(heading[1].length + 2, 6)
      html.push(`<h${level}>${inline(heading[2])}</h${level}>`)
      continue
    }

    const section = SECTION.exec(line)
    if (section) {
      flushAll()
      html.push(`<p class="md-section">${inline(section[1])}</p>`)
      continue
    }

    const quoted = QUOTE.exec(line)
    if (quoted) {
      flushParagraph()
      flushList()
      quote.push(quoted[1])
      continue
    }

    const unordered = LIST_UL.exec(line)
    const ordered = unordered ? null : LIST_OL.exec(line)
    if (unordered || ordered) {
      flushParagraph()
      flushQuote()
      const tag = unordered ? 'ul' : 'ol'
      if (!list || list.tag !== tag) {
        flushList()
        list = { tag, items: [] }
      }
      list.items.push([(unordered || ordered)[1]])
      continue
    }

    // 列表项的缩进续行（本地问答里的“职责/描述：…”就是这种）
    if (list && /^\s{2,}|\t/.test(raw)) {
      list.items[list.items.length - 1].push(line)
      continue
    }

    flushList()
    paragraph.push(line)
  }

  if (fence) html.push(`<pre><code>${escapeHtml(fence.lines.join('\n'))}</code></pre>`)
  flushAll()

  return html.join('')
}

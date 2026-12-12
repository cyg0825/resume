<template>
  <section v-reveal class="section-block experience-block">
    <div class="section-kicker">{{ kicker }}</div>
    <h2 class="section-title">
      <el-icon><component :is="icon" /></el-icon>{{ title }}
    </h2>
    <div class="timeline">
      <article v-for="item in items" :key="item.id" class="timeline-item">
        <div class="timeline-dot"></div>
        <div class="timeline-head">
          <strong>{{ item.company }}</strong>
          <span>{{ range(item.startDate, item.endDate) }}</span>
        </div>
        <p class="timeline-role">{{ item.position }}</p>
        <p v-if="item.techStack" class="tech-stack">{{ item.techStack }}</p>
        <ul v-if="item.description" class="timeline-desc">
          <li v-for="(line, index) in splitLines(item.description)" :key="index">{{ line }}</li>
        </ul>
      </article>
    </div>
  </section>
</template>

<script setup>
defineProps({
  title: { type: String, required: true },
  kicker: { type: String, default: '' },
  icon: { type: String, default: 'Briefcase' },
  items: { type: Array, default: () => [] }
})

function formatDate(value) {
  return value ? String(value).slice(0, 10) : ''
}

function range(start, end) {
  const left = formatDate(start) || '至今'
  const right = formatDate(end) || '至今'
  return left === right ? left : `${left} — ${right}`
}

function splitLines(value) {
  return String(value || '')
    .split(/\r?\n/)
    .map((line) => line.trim())
    .filter(Boolean)
}
</script>

<style scoped>
.experience-block {
  position: relative;
}

.timeline {
  position: relative;
  margin-left: 5px;
  padding-left: 22px;
  border-left: 1px solid var(--color-border);
}

.timeline-item {
  position: relative;
  padding-bottom: 20px;
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-dot {
  position: absolute;
  left: -28px;
  top: 7px;
  width: 11px;
  height: 11px;
  border: 3px solid var(--color-card);
  border-radius: 50%;
  background: var(--color-primary);
  box-shadow: 0 0 0 1px var(--color-primary);
}

.timeline-head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: baseline;
}

.timeline-head strong {
  font-size: 15px;
}

.timeline-head span {
  color: var(--color-text-secondary);
  font-size: 11px;
  white-space: nowrap;
}

.timeline-role {
  margin: 3px 0 0;
  color: var(--color-primary);
  font-size: 12px;
  font-weight: 600;
}

.tech-stack {
  display: inline-block;
  margin: 8px 0 0;
  padding: 3px 9px;
  border-radius: 999px;
  background: var(--color-primary-light);
  color: var(--color-primary-dark);
  font-size: 11px;
}

.timeline-desc {
  margin: 8px 0 0;
  padding: 0;
  list-style: none;
}

.timeline-desc li {
  position: relative;
  padding-left: 13px;
  margin: 4px 0;
  color: var(--color-text-secondary);
  font-size: 12.5px;
  line-height: 1.8;
}

.timeline-desc li::before {
  content: '';
  position: absolute;
  left: 2px;
  top: 0.72em;
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: var(--color-accent);
}
</style>

<template>
  <div class="ai-widget no-pdf-export">
    <transition name="panel">
      <section v-if="open" class="ai-panel">
        <header>
          <div>
            <strong>简历问答</strong>
            <small>基于当前简历内容回答</small>
          </div>
          <el-button text circle @click="open = false">
            <el-icon><Close /></el-icon>
          </el-button>
        </header>

        <div ref="messageRef" class="message-list">
          <div v-for="(message, index) in messages" :key="index" class="message" :class="message.role">
            <span class="message-avatar">{{ message.role === 'user' ? '我' : 'AI' }}</span>
            <div
              class="bubble md-body"
              v-html="message.role === 'user' ? renderPlainText(message.content) : renderMarkdown(message.content)"
            ></div>
          </div>
          <div v-if="thinking" class="message assistant">
            <span class="message-avatar">AI</span>
            <div class="bubble typing">正在查阅简历…</div>
          </div>
        </div>

        <div class="quick-row">
          <el-button
            v-for="question in quickQuestions"
            :key="question"
            size="small"
            round
            :disabled="thinking"
            @click="send(question)"
          >
            {{ question }}
          </el-button>
        </div>

        <div class="input-row">
          <el-input
            v-model="input"
            placeholder="问点关于这份简历的事…"
            :disabled="thinking"
            @keyup.enter="send()"
          />
          <el-button type="primary" :loading="thinking" @click="send()">发送</el-button>
        </div>
      </section>
    </transition>

    <el-button class="ai-trigger" type="primary" circle @click="open = !open">
      <el-icon><ChatDotRound /></el-icon>
    </el-button>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, ref } from 'vue'
import { api } from '@/api'
import { renderMarkdown, renderPlainText } from '@/utils/markdown'

const props = defineProps({
  versionId: { type: [String, Number], default: '' }
})

const open = ref(false)
const input = ref('')
const thinking = ref(false)
const messages = ref([
  { role: 'assistant', content: '你好，我是这份简历的智能助手。想了解他的经历、技能或项目？' }
])
const messageRef = ref(null)
const quickQuestions = ['你做过什么项目？', '掌握哪些技能？', '教育背景', '怎么联系？']

function sessionId() {
  let id = sessionStorage.getItem('resume_ai_session')
  if (!id) {
    id = `ai-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`
    sessionStorage.setItem('resume_ai_session', id)
  }
  return id
}

function scrollToBottom() {
  nextTick(() => {
    if (messageRef.value) messageRef.value.scrollTop = messageRef.value.scrollHeight
  })
}

async function typeAnswer(text) {
  const index = messages.value.push({ role: 'assistant', content: '' }) - 1
  const chars = Array.from(text || '')
  for (let i = 0; i < chars.length; i += 2) {
    messages.value[index].content += chars.slice(i, i + 2).join('')
    scrollToBottom()
    await new Promise((resolve) => setTimeout(resolve, 28))
  }
}

async function send(question = input.value) {
  const text = String(question || '').trim()
  if (!text || thinking.value) return

  messages.value.push({ role: 'user', content: text })
  input.value = ''
  thinking.value = true
  scrollToBottom()

  try {
    const res = await api.ai.chat({
      sessionId: sessionId(),
      question: text,
      versionId: props.versionId || undefined
    })
    await typeAnswer(res.data?.answer || res.data?.reply || '暂时没有获得回答。')
  } catch (error) {
    messages.value.push({ role: 'assistant', content: `回答失败：${error.msg || error.message}` })
  } finally {
    thinking.value = false
    scrollToBottom()
  }
}

onBeforeUnmount(() => {
  thinking.value = false
})
</script>

<style scoped>
.ai-widget {
  position: fixed;
  right: 26px;
  bottom: 26px;
  z-index: 1200;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12px;
}

.ai-trigger {
  width: 52px;
  height: 52px;
  box-shadow: var(--shadow-card-hover);
}

.ai-panel {
  width: min(420px, calc(100vw - 32px));
  height: min(520px, calc(100vh - 120px));
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid var(--color-border);
  border-radius: 16px;
  background: var(--color-card);
  box-shadow: var(--shadow-card-hover);
}

.ai-panel header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: var(--color-sidebar);
  color: var(--color-sidebar-text);
}

.ai-panel header strong,
.ai-panel header small {
  display: block;
}

.ai-panel header small {
  margin-top: 2px;
  opacity: 0.7;
  font-size: 11px;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: color-mix(in srgb, var(--color-bg) 50%, var(--color-card));
}

.message {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
  width: 26px;
  height: 26px;
  border-radius: 8px;
  display: grid;
  place-items: center;
  background: var(--color-primary);
  color: #fff;
  font-size: 10px;
}

.message.user .message-avatar {
  background: var(--color-accent);
}

.bubble {
  max-width: 86%;
  min-width: 0;
  padding: 9px 12px;
  border-radius: 12px;
  border-top-left-radius: 2px;
  background: var(--color-card);
  border: 1px solid var(--color-border);
  font-size: 13px;
  line-height: 1.7;
  overflow-wrap: break-word;
}

.bubble.md-body {
  font-size: 13px;
  line-height: 1.75;
}

.message.user .bubble {
  border-top-left-radius: 12px;
  border-top-right-radius: 2px;
  background: var(--color-primary-light);
  border-color: transparent;
}

.typing {
  color: var(--color-text-secondary);
}

.quick-row {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  padding: 10px 12px 0;
}

.input-row {
  display: flex;
  gap: 8px;
  padding: 10px 12px 12px;
}

.panel-enter-active,
.panel-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.panel-enter-from,
.panel-leave-to {
  opacity: 0;
  transform: translateY(12px) scale(0.98);
}

@media (max-width: 768px) {
  .ai-widget {
    right: 14px;
    bottom: 14px;
  }

  .ai-trigger {
    display: none;
  }
}
</style>

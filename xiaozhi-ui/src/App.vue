<script setup>
import { nextTick, ref } from 'vue'

const memoryId = ref(Date.now())
const input = ref('')
const sending = ref(false)
const messages = ref([
  { role: 'assistant', content: '你好，我是硅谷小智。可以帮你进行健康咨询、智能分诊和预约挂号。' }
])
const messageList = ref(null)

async function scrollToBottom() {
  await nextTick()
  messageList.value?.scrollTo({ top: messageList.value.scrollHeight, behavior: 'smooth' })
}

function decodeSse(buffer, onData) {
  const events = buffer.split('\n\n')
  const remainder = events.pop() ?? ''
  for (const event of events) {
    const data = event.split('\n')
      .filter(line => line.startsWith('data:'))
      .map(line => line.slice(5).trimStart())
      .join('\n')
    if (data) onData(data)
  }
  return remainder
}

async function send() {
  const text = input.value.trim()
  if (!text || sending.value) return

  messages.value.push({ role: 'user', content: text })
  const answer = { role: 'assistant', content: '' }
  messages.value.push(answer)
  input.value = ''
  sending.value = true
  await scrollToBottom()

  try {
    const response = await fetch('/xiaozhi/chat', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Accept: 'text/event-stream' },
      body: JSON.stringify({ memoryId: memoryId.value, message: text })
    })
    if (!response.ok || !response.body) throw new Error(`请求失败：${response.status}`)

    const reader = response.body.getReader()
    const decoder = new TextDecoder('utf-8')
    let buffer = ''
    while (true) {
      const { value, done } = await reader.read()
      buffer += decoder.decode(value || new Uint8Array(), { stream: !done })
      buffer = decodeSse(buffer, chunk => {
        answer.content += chunk
        scrollToBottom()
      })
      if (done) break
    }
    if (buffer.trim()) answer.content += buffer.replace(/^data:\s?/gm, '').trim()
  } catch (error) {
    answer.content = `暂时无法连接后端服务：${error.message}`
  } finally {
    sending.value = false
    await scrollToBottom()
  }
}

function newConversation() {
  memoryId.value = Date.now()
  messages.value = [{ role: 'assistant', content: '新会话已创建，请告诉我你需要什么帮助。' }]
}
</script>

<template>
  <main class="shell">
    <aside class="sidebar">
      <div class="brand"><span>✚</span><strong>硅谷小智</strong></div>
      <button class="new-chat" @click="newConversation">＋ 新建会话</button>
      <div class="side-note">
        <p>智能医疗伴诊助手</p>
        <small>回答仅供健康科普参考，不能替代医生诊断。</small>
      </div>
    </aside>

    <section class="chat-panel">
      <header>
        <div>
          <h1>在线问诊助手</h1>
          <p><span class="status"></span> 服务在线</p>
        </div>
        <span class="memory">会话 {{ memoryId }}</span>
      </header>

      <div ref="messageList" class="messages">
        <article v-for="(message, index) in messages" :key="index" :class="['message', message.role]">
          <div class="avatar">{{ message.role === 'assistant' ? '智' : '我' }}</div>
          <div class="bubble">
            <span v-if="!message.content && sending" class="typing">正在思考<span>...</span></span>
            <span v-else>{{ message.content }}</span>
          </div>
        </article>
      </div>

      <footer>
        <div class="composer">
          <textarea v-model="input" rows="1" placeholder="请描述症状、就医需求或预约信息……"
                    @keydown.enter.exact.prevent="send"></textarea>
          <button :disabled="sending || !input.trim()" @click="send">发送</button>
        </div>
        <small>如出现胸痛、呼吸困难、意识障碍等急症，请立即拨打 120。</small>
      </footer>
    </section>
  </main>
</template>

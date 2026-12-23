<template>
  <div class="page-container chat-page">
    <div class="chat-shell">
      <header class="chat-head">
        <div class="head-left">
          <div class="ai-avatar">
            <el-icon><MagicStick /></el-icon>
            <span class="pulse"></span>
          </div>
          <div class="head-meta">
            <h2>AI 设备助手</h2>
            <p>DeepSeek 驱动 · 已接入设备台账数据，支持工具调用查询真实设备情况</p>
          </div>
        </div>
        <div class="head-actions">
          <el-tag effect="plain" type="success" size="small">在线</el-tag>
          <el-button text @click="clearChat">
            <el-icon><Delete /></el-icon>清空会话
          </el-button>
        </div>
      </header>

      <div ref="scrollRef" class="chat-body">
        <div v-if="!messages.length" class="welcome">
          <div class="welcome-mark">
            <el-icon><ChatDotRound /></el-icon>
          </div>
          <h3>你好，我是设备管理系统 AI 助手</h3>
          <p>可以帮你查询设备总览、班级设备、机房分布、维修进度，也可以指导设备台账维护。</p>
          <div class="suggestion-list">
            <button v-for="item in suggestions" :key="item.title" class="suggestion" @click="ask(item.question)">
              <strong>{{ item.title }}</strong>
              <span>{{ item.question }}</span>
            </button>
          </div>
        </div>

        <div v-for="(msg, index) in messages" :key="index" class="message" :class="msg.role">
          <div class="avatar">
            <el-icon v-if="msg.role === 'ai'"><MagicStick /></el-icon>
            <el-icon v-else><User /></el-icon>
          </div>
          <div class="bubble-wrap">
            <div class="bubble">
              <pre v-if="msg.role === 'ai'" class="ai-text">{{ msg.content }}</pre>
              <span v-else>{{ msg.content }}</span>
            </div>
            <div class="time">{{ msg.time }}</div>
          </div>
        </div>

        <div v-if="loading" class="message ai">
          <div class="avatar"><el-icon><MagicStick /></el-icon></div>
          <div class="bubble-wrap">
            <div class="bubble typing">
              <span></span><span></span><span></span>
              <em>正在查询设备数据…</em>
            </div>
          </div>
        </div>
      </div>

      <footer class="chat-foot">
        <div class="input-box">
          <el-input
            v-model="question"
            type="textarea"
            :rows="2"
            resize="none"
            maxlength="500"
            placeholder="例如：24级计算机科学与技术1班的机房设备都有哪些？维修情况怎么样？"
            @keydown.enter.exact.prevent="send"
          />
          <el-button class="send-btn" type="primary" :loading="loading" :disabled="!question.trim()" @click="send">
            <el-icon><Promotion /></el-icon>发送
          </el-button>
        </div>
        <p class="tip">
          <el-icon><InfoFilled /></el-icon>
          回答由 DeepSeek 大模型生成，设备数据来自系统实时查询；AI Key 在后端 application.yml 中配置，不会暴露到前端。
        </p>
      </footer>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { chatApi, aiHistoryApi, clearChatApi, suggestionsApi } from '@/api/ai'

const scrollRef = ref(null)
const messages = ref([])
const question = ref('')
const loading = ref(false)
const suggestions = ref([
  { title: '设备总览', question: '现在全校设备总体情况怎么样？在用和维修中各有多少台？' },
  { title: '班级设备', question: '24级计算机科学与技术1班目前有多少台设备？使用情况如何？' },
  { title: '维修进度', question: '最近有哪些设备在维修？处理进度怎么样？' }
])

const sessionId = (() => {
  let sid = localStorage.getItem('dms_ai_session')
  if (!sid) {
    sid = `s_${Date.now()}_${Math.random().toString(36).slice(2, 8)}`
    localStorage.setItem('dms_ai_session', sid)
  }
  return sid
})()

const now = () => new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })

const scrollToBottom = async () => {
  await nextTick()
  if (scrollRef.value) scrollRef.value.scrollTop = scrollRef.value.scrollHeight
}

const send = async () => {
  const text = question.value.trim()
  if (!text || loading.value) return
  messages.value.push({ role: 'user', content: text, time: now() })
  question.value = ''
  loading.value = true
  scrollToBottom()

  try {
    const data = await chatApi({ sessionId, question: text })
    messages.value.push({ role: 'ai', content: data.answer || '抱歉，暂时没有获取到回答。', time: now() })
  } catch (e) {
    messages.value.push({
      role: 'ai',
      content: '调用 AI 服务失败。请检查后端 application.yml 中 spring.ai.openai.api-key 是否已配置有效的 DeepSeek Key，以及本机网络能否访问 https://api.deepseek.com。',
      time: now()
    })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

const ask = (text) => {
  question.value = text
  send()
}

const clearChat = async () => {
  try {
    await ElMessageBox.confirm('确定清空当前会话记录吗？', '提示', { type: 'warning' })
    await clearChatApi(sessionId)
    messages.value = []
    ElMessage.success('会话已清空')
  } catch (e) {
    // 取消
  }
}

onMounted(async () => {
  try {
    const history = await aiHistoryApi(sessionId)
    messages.value = (history || []).map((item) => ({
      role: item.role,
      content: item.content,
      time: ''
    }))
    scrollToBottom()
  } catch (e) {
    // 无历史记录
  }
  try {
    const list = await suggestionsApi()
    if (list && list.length) suggestions.value = list
  } catch (e) {
    // 使用默认推荐
  }
})
</script>

<style scoped lang="scss">
.chat-page {
  display: flex;
  height: calc(100vh - 88px);
  padding-bottom: 16px;
}

.chat-shell {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
  border-radius: 18px;
  background: #fff;
  border: 1px solid #e6eef9;
  box-shadow: 0 16px 36px rgba(23, 43, 77, 0.08);
  overflow: hidden;
}

.chat-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 24px;
  background: linear-gradient(120deg, #0f2a5c, #1d4ed8 70%, #0f766e);
  color: #fff;
}

.head-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.ai-avatar {
  position: relative;
  width: 46px;
  height: 46px;
  border-radius: 13px;
  background: linear-gradient(135deg, #38bdf8, #14b8a6);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  box-shadow: 0 8px 18px rgba(20, 184, 166, 0.4);

  .pulse {
    position: absolute;
    right: -2px;
    bottom: -2px;
    width: 10px;
    height: 10px;
    border-radius: 50%;
    background: #4ade80;
    border: 2px solid #fff;
  }
}

.head-meta {
  h2 {
    margin: 0;
    font-size: 18px;
    letter-spacing: 1px;
  }

  p {
    margin: 4px 0 0;
    font-size: 11px;
    color: rgba(255, 255, 255, 0.62);
  }
}

.head-actions {
  display: flex;
  align-items: center;
  gap: 10px;

  .el-button {
    color: rgba(255, 255, 255, 0.78);
  }
}

.chat-body {
  flex: 1;
  overflow-y: auto;
  padding: 24px 26px;
  background: linear-gradient(180deg, #f8fbff 0%, #ffffff 60%);
}

.welcome {
  max-width: 760px;
  margin: 10px auto 0;
  text-align: center;

  .welcome-mark {
    width: 62px;
    height: 62px;
    margin: 0 auto 14px;
    border-radius: 18px;
    background: linear-gradient(135deg, #eff6ff, #ecfdf5);
    color: #2563eb;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 30px;
  }

  h3 {
    margin: 0 0 8px;
    font-size: 18px;
    color: #0f2a5c;
  }

  p {
    margin: 0 0 20px;
    font-size: 13px;
    color: #64748b;
    line-height: 1.8;
  }
}

.suggestion-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  text-align: left;
}

.suggestion {
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid #e2eaf7;
  background: #fff;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    border-color: #2563eb;
    box-shadow: 0 10px 20px rgba(37, 99, 235, 0.12);
    transform: translateY(-2px);
  }

  strong {
    display: block;
    font-size: 13px;
    color: #1d4ed8;
    margin-bottom: 4px;
  }

  span {
    font-size: 12px;
    color: #64748b;
    line-height: 1.6;
  }
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 22px;

  .avatar {
    width: 38px;
    height: 38px;
    flex-shrink: 0;
    border-radius: 11px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
  }

  &.ai .avatar {
    background: linear-gradient(135deg, #2563eb, #14b8a6);
    color: #fff;
  }

  &.user {
    flex-direction: row-reverse;

    .avatar {
      background: #e2e8f0;
      color: #475569;
    }

    .bubble-wrap {
      align-items: flex-end;
    }

    .bubble {
      background: linear-gradient(120deg, #2563eb, #1d4ed8);
      color: #fff;
      border-top-right-radius: 4px;
    }
  }
}

.bubble-wrap {
  display: flex;
  flex-direction: column;
  max-width: 76%;
}

.bubble {
  padding: 12px 16px;
  border-radius: 12px;
  background: #f1f5f9;
  color: #1f2937;
  font-size: 13px;
  line-height: 1.85;
  border-top-left-radius: 4px;
 
  .ai-text {
    margin: 0;
    white-space: pre-wrap;
    word-break: break-word;
    font-family: inherit;
  }
}

.time {
  margin-top: 4px;
  font-size: 10px;
  color: #b0bccd;
}

.typing {
  display: flex;
  align-items: center;
  gap: 6px;

  span {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: #2563eb;
    animation: bounce 1.2s infinite;

    &:nth-child(2) {
      animation-delay: 0.2s;
    }

    &:nth-child(3) {
      animation-delay: 0.4s;
    }
  }

  em {
    margin-left: 8px;
    font-style: normal;
    font-size: 12px;
    color: #64748b;
  }
}

@keyframes bounce {
  0%,
  80%,
  100% {
    transform: translateY(0);
    opacity: 0.5;
  }
  40% {
    transform: translateY(-5px);
    opacity: 1;
  }
}

.chat-foot {
  padding: 14px 22px 16px;
  border-top: 1px solid #eef2f7;
  background: #fff;
}

.input-box {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.send-btn {
  height: 56px;
  padding: 0 24px;
  border-radius: 12px;
  background: linear-gradient(120deg, #2563eb, #14b8a6);
  border: none;
}

.tip {
  margin: 10px 0 0;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  color: #94a3b8;
}
</style>

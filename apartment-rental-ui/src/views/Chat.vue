<template>
  <div class="chat-container">
    <div class="chat-box soft-shadow">
      <div class="contact-list">
        <div class="search-bar">我的消息</div>
        <div
            v-for="c in contacts"
            :key="c.contactId"
            class="contact-item"
            :class="{ active: currentContactId === c.contactId }"
            @click="selectContact(c)"
        >
          <el-avatar :size="40" icon="UserFilled" />
          <div class="info">
            <div class="name">{{ c.contactName }}</div>
            <div class="last-msg">{{ c.lastMessage }}</div>
          </div>
        </div>
        <el-empty v-if="contacts.length === 0" description="暂无消息" image-size="60" />
      </div>

      <div class="chat-main" v-if="currentContactId">
        <div class="chat-header">
          <span>{{ currentContactName }}</span>
        </div>

        <div class="message-area" ref="msgBoxRef">
          <div v-for="msg in messages" :key="msg.id" class="msg-row" :class="{ 'msg-self': msg.fromId === user.id }">
            <div class="bubble">
              {{ msg.content }}
            </div>
            <div class="time">{{ formatTime(msg.createTime) }}</div>
          </div>
        </div>

        <div class="input-area">
          <el-input
              v-model="inputContent"
              placeholder="请输入消息..."
              @keyup.enter="sendMessage"
          >
            <template #append>
              <el-button @click="sendMessage">发送</el-button>
            </template>
          </el-input>
        </div>
      </div>

      <div class="chat-empty" v-else>
        <el-icon size="60" color="#ddd"><ChatDotRound /></el-icon>
        <p>选择一个联系人开始聊天</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, onUnmounted } from 'vue'
import axios from 'axios'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const user = ref({})
const contacts = ref([])
const messages = ref([])
const currentContactId = ref(null)
const currentContactName = ref('')
const inputContent = ref('')
const msgBoxRef = ref(null)
let timer = null

onMounted(() => {
  const u = localStorage.getItem('user')
  if(u) {
    user.value = JSON.parse(u)
    loadContacts()

    // 如果URL带了参数（从房源页跳转过来）
    if(route.query.targetId) {
      // 模拟一个联系人对象先选中，稍后刷新
      selectContact({ contactId: parseInt(route.query.targetId), contactName: '房东' })
    }

    // 轮询新消息 (每3秒刷新一次)
    timer = setInterval(() => {
      if(currentContactId.value) loadMessages()
    }, 3000)
  }
})

onUnmounted(() => {
  if(timer) clearInterval(timer)
})

const loadContacts = async () => {
  const res = await axios.get(`/api/message/contacts?userId=${user.value.id}`)
  if(res.data.code === 200) contacts.value = res.data.data
}

const selectContact = (c) => {
  currentContactId.value = c.contactId
  currentContactName.value = c.contactName
  loadMessages()
}

const loadMessages = async () => {
  if(!currentContactId.value) return
  const res = await axios.get(`/api/message/detail?userId=${user.value.id}&contactId=${currentContactId.value}`)
  if(res.data.code === 200) {
    const oldLen = messages.value.length
    messages.value = res.data.data
    // 如果有新消息，滚动到底部
    if(messages.value.length > oldLen) {
      nextTick(scrollToBottom)
    }
  }
}

const sendMessage = async () => {
  if(!inputContent.value.trim()) return
  await axios.post('/api/message/send', {
    fromId: user.value.id,
    toId: currentContactId.value,
    content: inputContent.value
  })
  inputContent.value = ''
  loadMessages()
  // 刷新联系人列表以更新最新消息显示
  loadContacts()
}

const scrollToBottom = () => {
  if(msgBoxRef.value) {
    msgBoxRef.value.scrollTop = msgBoxRef.value.scrollHeight
  }
}

const formatTime = (t) => {
  return t ? t.substring(5, 16) : ''
}
</script>

<style scoped>
.chat-container { padding: 40px; background: #f9f9f9; min-height: 80vh; display: flex; justify-content: center; }
.chat-box { width: 900px; height: 600px; background: white; border-radius: 12px; display: flex; overflow: hidden; border: 1px solid #eee; }

/* 左侧列表 */
.contact-list { width: 250px; border-right: 1px solid #eee; background: #fdfdfd; overflow-y: auto; }
.search-bar { height: 60px; line-height: 60px; padding-left: 20px; font-weight: bold; border-bottom: 1px solid #eee; color: #4a5c3a; }
.contact-item { padding: 15px; display: flex; align-items: center; gap: 10px; cursor: pointer; transition: background 0.2s; border-bottom: 1px solid #fcfcfc; }
.contact-item:hover { background: #f0f0f0; }
.contact-item.active { background: #e3ebe3; }
.contact-item .info { flex: 1; overflow: hidden; }
.contact-item .name { font-weight: bold; font-size: 14px; margin-bottom: 4px; }
.contact-item .last-msg { font-size: 12px; color: #999; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

/* 右侧聊天 */
.chat-main { flex: 1; display: flex; flex-direction: column; }
.chat-header { height: 60px; border-bottom: 1px solid #eee; display: flex; align-items: center; padding: 0 20px; font-weight: bold; font-size: 16px; }
.message-area { flex: 1; padding: 20px; overflow-y: auto; background: #fbfbfb; display: flex; flex-direction: column; gap: 15px; }
.input-area { padding: 20px; border-top: 1px solid #eee; background: white; }

/* 气泡 */
.msg-row { display: flex; flex-direction: column; align-items: flex-start; max-width: 70%; }
.msg-row.msg-self { align-self: flex-end; align-items: flex-end; }
.bubble { padding: 10px 15px; border-radius: 8px; background: white; border: 1px solid #eee; position: relative; font-size: 14px; line-height: 1.5; }
.msg-self .bubble { background: #9caf88; color: white; border-color: #9caf88; }
.time { font-size: 12px; color: #ccc; margin-top: 5px; }

.chat-empty { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #ccc; }
</style>
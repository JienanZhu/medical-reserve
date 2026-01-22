<template>
  <view class="page">
    <view class="chat-header">
      <view class="doctor-info">
        <text class="doctor-avatar">👨‍⚕️</text>
        <view class="info">
          <text class="name">{{ doctorName }}</text>
          <text class="title">{{ doctorTitle }}</text>
        </view>
      </view>
    </view>

    <scroll-view 
      class="chat-content" 
      scroll-y 
      :scroll-top="scrollTop"
      scroll-with-animation
    >
      <view class="messages">
        <view 
          v-for="(msg, idx) in messages" 
          :key="idx" 
          :class="['message', msg.type]"
        >
          <view class="avatar">{{ msg.type === 'doctor' ? '👨‍⚕️' : '👤' }}</view>
          <view class="bubble">
            <text class="sender" v-if="msg.type === 'doctor'">{{ doctorName }}</text>
            <text class="content">{{ msg.content }}</text>
            <text class="time">{{ msg.time }}</text>
          </view>
        </view>
      </view>
    </scroll-view>

    <view class="chat-input">
      <view class="quick-replies" v-if="showQuickReplies">
        <view 
          class="quick-btn" 
          v-for="(reply, idx) in quickReplies" 
          :key="idx"
          @click="sendQuickReply(reply)"
        >
          {{ reply }}
        </view>
      </view>
      <view class="input-bar">
        <input 
          class="input" 
          v-model="inputText" 
          placeholder="输入您的问题..."
          @confirm="sendMessage"
        />
        <button class="send-btn" @click="sendMessage">发送</button>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      doctorId: null,
      doctorName: '',
      doctorTitle: '',
      inputText: '',
      scrollTop: 0,
      showQuickReplies: true,
      messages: [],
      quickReplies: [
        '最近总是头疼怎么办？',
        '感冒了需要吃什么药？',
        '失眠应该如何调理？',
        '咳嗽一直不好怎么办？'
      ],
      autoReplies: [
        '您好，我已经收到您的问题，让我为您详细解答。',
        '根据您描述的症状，建议您注意休息，多喝水。',
        '如果症状持续加重，建议您到医院做进一步检查。',
        '请问您还有其他不适症状吗？',
        '建议您按时服药，注意饮食清淡。',
        '这种情况通常需要1-2周的时间恢复，请耐心调理。'
      ]
    }
  },
  onLoad(options) {
    if (options.doctorId) {
      this.doctorId = options.doctorId
      this.doctorName = decodeURIComponent(options.doctorName || '医生')
      this.doctorTitle = decodeURIComponent(options.doctorTitle || '')
    }
    this.sendWelcomeMessage()
  },
  methods: {
    sendWelcomeMessage() {
      this.messages.push({
        type: 'doctor',
        content: `您好，我是${this.doctorName}，请问有什么可以帮助您的？`,
        time: this.getCurrentTime()
      })
      this.scrollToBottom()
    },
    sendMessage() {
      if (!this.inputText.trim()) return
      
      // 发送用户消息
      this.messages.push({
        type: 'user',
        content: this.inputText,
        time: this.getCurrentTime()
      })
      
      this.inputText = ''
      this.showQuickReplies = false
      this.scrollToBottom()
      
      // 模拟医生回复
      setTimeout(() => {
        this.replyMessage()
      }, 1000 + Math.random() * 1000)
    },
    sendQuickReply(text) {
      this.inputText = text
      this.sendMessage()
    },
    replyMessage() {
      const reply = this.autoReplies[Math.floor(Math.random() * this.autoReplies.length)]
      this.messages.push({
        type: 'doctor',
        content: reply,
        time: this.getCurrentTime()
      })
      this.scrollToBottom()
    },
    getCurrentTime() {
      const now = new Date()
      return `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`
    },
    scrollToBottom() {
      this.$nextTick(() => {
        this.scrollTop = 9999999
      })
    }
  }
}
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #F5F5F5;
}
.chat-header {
  background: #fff;
  padding: 12px 16px;
  border-bottom: 1px solid #e8e8e8;
}
.doctor-info {
  display: flex;
  align-items: center;
  gap: 8px;
}
.doctor-avatar {
  font-size: 32px;
}
.info {
  display: flex;
  flex-direction: column;
}
.name {
  font-size: 16px;
  font-weight: 600;
}
.title {
  font-size: 12px;
  color: #999;
}
.chat-content {
  flex: 1;
  padding: 16px;
}
.messages {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.message {
  display: flex;
  gap: 8px;
}
.message.user {
  flex-direction: row-reverse;
}
.avatar {
  font-size: 32px;
  flex-shrink: 0;
}
.bubble {
  max-width: 70%;
  padding: 10px 12px;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.message.doctor .bubble {
  background: #fff;
}
.message.user .bubble {
  background: #2F7EF7;
  color: #fff;
}
.sender {
  font-size: 12px;
  color: #999;
  font-weight: 600;
}
.content {
  font-size: 14px;
  line-height: 1.6;
}
.time {
  font-size: 10px;
  color: #999;
  align-self: flex-end;
}
.message.user .time {
  color: rgba(255, 255, 255, 0.7);
}
.chat-input {
  background: #fff;
  border-top: 1px solid #e8e8e8;
}
.quick-replies {
  padding: 12px 16px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  border-bottom: 1px solid #e8e8e8;
}
.quick-btn {
  padding: 6px 12px;
  background: #E6F4FF;
  color: #2F7EF7;
  border-radius: 16px;
  font-size: 12px;
}
.input-bar {
  display: flex;
  align-items: center;
  padding: 8px 16px;
  gap: 8px;
}
.input {
  flex: 1;
  padding: 8px 12px;
  background: #F5F5F5;
  border-radius: 20px;
  font-size: 14px;
}
.send-btn {
  padding: 8px 20px;
  background: #2F7EF7;
  color: #fff;
  border-radius: 20px;
  font-size: 14px;
  border: none;
}
</style>

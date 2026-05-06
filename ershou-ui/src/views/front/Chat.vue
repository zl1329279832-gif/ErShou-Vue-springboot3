<template>
  <div class="front-page chat-page">
    <section class="front-hero compact">
      <div>
        <div class="hero-badge">Messages</div>
        <h1>我的消息</h1>
        <p>和卖家围绕具体商品沟通细节，确认无误后再完成购买。</p>
      </div>
    </section>

    <section class="chat-shell front-card">
      <aside class="session-panel" v-loading="sessionLoading">
        <div class="panel-title">商品会话</div>
        <div v-if="!sessions.length" class="empty-tip">暂无会话，去商品详情页联系卖家吧。</div>
        <div
          v-for="item in sessions"
          :key="item.sessionId"
          class="session-item"
          :class="{ active: activeSession && activeSession.sessionId === item.sessionId }"
          @click="selectSession(item)"
        >
          <img :src="goodsImage(item)" alt="" />
          <div class="session-main">
            <div class="session-title">{{ item.goods ? item.goods.title : '商品咨询' }}</div>
            <div class="session-peer">{{ peerName(item) }}</div>
            <div class="session-last">{{ item.lastMessageContent || '还没有消息，先打个招呼吧' }}</div>
          </div>
          <span v-if="unreadCount(item) > 0" class="unread-dot">{{ unreadCount(item) }}</span>
        </div>
      </aside>

      <main class="message-panel">
        <template v-if="activeSession">
          <div class="message-header">
            <div>
              <h2>{{ activeSession.goods ? activeSession.goods.title : '商品咨询' }}</h2>
              <p>正在和 {{ peerName(activeSession) }} 沟通</p>
            </div>
            <el-button class="ghost-btn" size="mini" @click="goGoods(activeSession.goodsId)">查看商品</el-button>
          </div>

          <div ref="messageBody" class="message-body" v-loading="messageLoading">
            <div v-if="!messages.length" class="empty-tip">暂无消息，发送第一条咨询吧。</div>
            <div
              v-for="msg in messages"
              :key="msg.messageId"
              class="message-row"
              :class="{ mine: isMine(msg) }"
            >
              <div class="bubble">
                <div class="msg-meta">{{ isMine(msg) ? '我' : msg.senderNickName || '对方' }}</div>
                <div class="msg-content">{{ msg.content }}</div>
                <div class="msg-time">{{ msg.createTime }}</div>
              </div>
            </div>
          </div>

          <div class="composer">
            <el-input
              v-model="draft"
              type="textarea"
              :rows="3"
              maxlength="1000"
              show-word-limit
              placeholder="请输入想咨询的商品细节，如成色、取货地点、是否可小刀等"
              @keyup.ctrl.enter.native="send"
            />
            <div class="composer-actions">
              <span :class="['socket-state', socketConnected ? 'online' : 'offline']">
                {{ socketConnected ? '实时连接中' : '连接已断开，将尝试普通发送' }}
              </span>
              <el-button type="primary" class="primary-btn" :loading="sending" @click="send">发送</el-button>
            </div>
          </div>
        </template>
        <div v-else class="empty-state">
          <i class="el-icon-chat-dot-round"></i>
          <p>选择一个商品会话开始沟通</p>
        </div>
      </main>
    </section>
  </div>
</template>

<script>
import { listChatSessions, listChatMessages, sendChatMessage, markChatRead } from '@/api/ershou/chat'
import { createChatSocket } from '@/utils/chatSocket'

export default {
  name: 'FrontChat',
  data() {
    return {
      sessions: [],
      activeSession: null,
      messages: [],
      draft: '',
      socket: null,
      socketConnected: false,
      sessionLoading: false,
      messageLoading: false,
      sending: false
    }
  },
  computed: {
    userId() {
      return this.$store.getters.id
    }
  },
  created() {
    this.loadSessions()
    this.openSocket()
  },
  beforeDestroy() {
    if (this.socket) {
      this.socket.close()
    }
  },
  methods: {
    loadSessions(options = {}) {
      this.sessionLoading = true
      listChatSessions().then(res => {
        this.sessions = res.data || []
        const querySessionId = this.$route.query.sessionId
        const activeSessionId = options.preserveActive && this.activeSession ? this.activeSession.sessionId : querySessionId
        const target = this.sessions.find(item => String(item.sessionId) === String(activeSessionId)) || this.sessions[0]
        if (target) {
          if (options.preserveActive && this.activeSession && String(this.activeSession.sessionId) === String(target.sessionId)) {
            this.activeSession = target
            return
          }
          this.selectSession(target)
        }
      }).finally(() => { this.sessionLoading = false })
    },
    selectSession(session) {
      this.activeSession = session
      this.loadMessages()
      if (String(this.$route.query.sessionId) !== String(session.sessionId)) {
        this.$router.replace({ path: '/front/chat', query: { sessionId: session.sessionId } })
      }
    },
    loadMessages() {
      if (!this.activeSession) return
      this.messageLoading = true
      listChatMessages(this.activeSession.sessionId, { pageNum: 1, pageSize: 100 }).then(res => {
        this.messages = res.rows || []
        this.markActiveRead()
        this.scrollBottom()
      }).finally(() => { this.messageLoading = false })
    },
    openSocket() {
      this.socket = createChatSocket({
        onOpen: () => { this.socketConnected = true },
        onClose: () => { this.socketConnected = false },
        onError: () => { this.socketConnected = false },
        onReconnectOpen: () => { this.refreshAfterReconnect() },
        onMessage: payload => this.handleSocketMessage(payload)
      })
    },
    refreshAfterReconnect() {
      this.loadSessions({ preserveActive: true })
      if (this.activeSession) {
        this.loadMessages()
      }
    },
    handleSocketMessage(payload) {
      if (!payload || payload.type === 'connected' || payload.type === 'pong') return
      if (payload.type === 'error') {
        this.$message.error(payload.msg || '消息发送失败')
        this.sending = false
        return
      }
      if (payload.type !== 'message' || !payload.data) return
      const msg = payload.data
      const exists = this.messages.some(item => item.messageId === msg.messageId)
      if (this.activeSession && this.activeSession.sessionId === msg.sessionId && !exists) {
        this.messages.push(msg)
        this.markActiveRead()
        this.scrollBottom()
      }
      this.refreshSessionPreview(msg)
      this.sending = false
    },
    send() {
      if (!this.activeSession || this.sending) return
      const content = (this.draft || '').trim()
      if (!content) {
        this.$message.warning('请输入消息内容')
        return
      }
      const data = { sessionId: this.activeSession.sessionId, content }
      this.sending = true
      if (this.socket && this.socket.send(data)) {
        this.draft = ''
        return
      }
      sendChatMessage(data).then(res => {
        this.draft = ''
        this.handleSocketMessage({ type: 'message', data: res.data })
      }).finally(() => { this.sending = false })
    },
    markActiveRead() {
      if (!this.activeSession) return
      markChatRead(this.activeSession.sessionId).then(() => {
        if (String(this.activeSession.buyerId) === String(this.userId)) {
          this.activeSession.buyerUnread = 0
        }
        if (String(this.activeSession.sellerId) === String(this.userId)) {
          this.activeSession.sellerUnread = 0
        }
      })
    },
    refreshSessionPreview(msg) {
      const target = this.sessions.find(item => item.sessionId === msg.sessionId)
      if (!target) {
        this.loadSessions()
        return
      }
      target.lastMessageId = msg.messageId
      target.lastMessageContent = msg.content
      target.lastSenderId = msg.senderId
      if (!this.activeSession || this.activeSession.sessionId !== msg.sessionId) {
        if (String(target.buyerId) === String(this.userId)) {
          target.buyerUnread = (target.buyerUnread || 0) + 1
        }
        if (String(target.sellerId) === String(this.userId)) {
          target.sellerUnread = (target.sellerUnread || 0) + 1
        }
      }
    },
    scrollBottom() {
      this.$nextTick(() => {
        const el = this.$refs.messageBody
        if (el) el.scrollTop = el.scrollHeight
      })
    },
    isMine(msg) {
      return String(msg.senderId) === String(this.userId)
    },
    unreadCount(session) {
      return String(session.buyerId) === String(this.userId) ? session.buyerUnread || 0 : session.sellerUnread || 0
    },
    peerName(session) {
      if (String(session.buyerId) === String(this.userId)) {
        return session.sellerNickName || '卖家'
      }
      return session.buyerNickName || '买家'
    },
    goodsImage(session) {
      const images = session.goods && session.goods.images
      if (!images) return require('@/assets/images/profile.jpg')
      const first = images.split(',').filter(Boolean)[0]
      return first && first.startsWith('http') ? first : process.env.VUE_APP_BASE_API + first
    },
    goGoods(goodsId) {
      this.$router.push('/front/detail/' + goodsId)
    }
  }
}
</script>

<style scoped>
.front-page {
  color: #172b4d;
}

.front-hero {
  margin-bottom: 22px;
  padding: 34px;
  border-radius: 28px;
  border: 1px solid rgba(255, 255, 255, 0.78);
  background:
    linear-gradient(145deg, rgba(255, 255, 255, 0.92), rgba(238, 255, 248, 0.76)),
    url("../../assets/images/login-background.jpg") center/cover;
  background-blend-mode: screen;
  box-shadow: 0 24px 70px rgba(43, 84, 121, 0.14);
}

.front-hero h1 {
  margin: 16px 0 10px;
  font-size: 32px;
}

.front-hero p {
  margin: 0;
  color: #557077;
  line-height: 1.8;
}

.hero-badge {
  display: inline-flex;
  margin-top: 18px;
  padding: 8px 14px;
  border-radius: 999px;
  color: #119f73;
  font-size: 13px;
  font-weight: 800;
  background: rgba(24, 184, 133, 0.1);
}

.front-card {
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(255, 255, 255, 0.82);
  box-shadow: 0 16px 38px rgba(43, 84, 121, 0.1);
}

.chat-shell {
  min-height: 620px;
  display: grid;
  grid-template-columns: 330px 1fr;
  overflow: hidden;
}

.session-panel {
  border-right: 1px solid #e9f1f0;
  background: rgba(247, 251, 250, 0.78);
}

.panel-title {
  padding: 22px;
  font-size: 18px;
  font-weight: 800;
}

.session-item {
  position: relative;
  display: flex;
  gap: 12px;
  padding: 14px 18px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.session-item:hover,
.session-item.active {
  background: rgba(24, 184, 133, 0.1);
}

.session-item img {
  width: 58px;
  height: 58px;
  border-radius: 16px;
  object-fit: cover;
  background: #eef5f4;
}

.session-main {
  min-width: 0;
  flex: 1;
}

.session-title,
.session-peer,
.session-last {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-title {
  font-weight: 800;
}

.session-peer {
  margin-top: 4px;
  color: #119f73;
  font-size: 12px;
}

.session-last {
  margin-top: 6px;
  color: #8aa1a8;
  font-size: 12px;
}

.unread-dot {
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  border-radius: 999px;
  color: #fff;
  background: #ff6b3d;
  font-size: 12px;
  line-height: 20px;
  text-align: center;
}

.message-panel {
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.message-header {
  min-height: 76px;
  padding: 18px 22px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e9f1f0;
}

.message-header h2 {
  margin: 0 0 6px;
  font-size: 18px;
}

.message-header p {
  margin: 0;
  color: #8aa1a8;
}

.message-body {
  height: 390px;
  padding: 20px;
  overflow-y: auto;
  background:
    radial-gradient(circle at 12% 12%, rgba(24, 184, 133, 0.08), transparent 24%),
    linear-gradient(180deg, #fbfefd, #f6faf9);
}

.message-row {
  display: flex;
  margin-bottom: 14px;
}

.message-row.mine {
  justify-content: flex-end;
}

.bubble {
  max-width: 70%;
  padding: 12px 14px;
  border-radius: 18px;
  color: #52656f;
  background: #fff;
  box-shadow: 0 10px 24px rgba(43, 84, 121, 0.08);
}

.message-row.mine .bubble {
  color: #fff;
  background: linear-gradient(135deg, #18b885, #4d8bff);
}

.msg-meta,
.msg-time {
  font-size: 12px;
  opacity: 0.72;
}

.msg-content {
  margin: 7px 0;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
}

.composer {
  padding: 18px;
  border-top: 1px solid #e9f1f0;
}

.composer-actions {
  margin-top: 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.socket-state {
  color: #8aa1a8;
  font-size: 12px;
}

.socket-state.online {
  color: #119f73;
}

.socket-state.offline {
  color: #ff8a3d;
}

.primary-btn {
  border: none;
  border-radius: 14px;
  font-weight: 700;
  background: linear-gradient(135deg, #18b885, #4d8bff);
}

.ghost-btn {
  border-radius: 14px;
  color: #2f78ff;
  border-color: rgba(47, 120, 255, 0.22);
  background: rgba(255, 255, 255, 0.72);
}

.empty-tip,
.empty-state {
  color: #8aa1a8;
  text-align: center;
}

.empty-tip {
  padding: 36px 20px;
}

.empty-state {
  margin: auto;
  font-size: 16px;
}

.empty-state i {
  display: block;
  margin-bottom: 12px;
  font-size: 42px;
  color: #18b885;
}

@media (max-width: 900px) {
  .chat-shell {
    grid-template-columns: 1fr;
  }

  .session-panel {
    border-right: none;
    border-bottom: 1px solid #e9f1f0;
  }

  .message-body {
    height: 360px;
  }
}
</style>

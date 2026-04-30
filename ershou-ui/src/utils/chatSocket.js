import { getToken } from '@/utils/auth'

function buildWsUrl() {
  const token = getToken()
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  const baseApi = process.env.VUE_APP_BASE_API || ''
  return `${protocol}//${window.location.host}${baseApi}/ws/chat?token=${encodeURIComponent(token || '')}`
}

export function createChatSocket({ onMessage, onOpen, onClose, onError } = {}) {
  const socket = new WebSocket(buildWsUrl())

  socket.onopen = event => {
    if (onOpen) onOpen(event)
  }

  socket.onmessage = event => {
    let payload = null
    try {
      payload = JSON.parse(event.data)
    } catch (e) {
      payload = { type: 'error', msg: '消息解析失败' }
    }
    if (onMessage) onMessage(payload)
  }

  socket.onclose = event => {
    if (onClose) onClose(event)
  }

  socket.onerror = event => {
    if (onError) onError(event)
  }

  return {
    send(data) {
      if (socket.readyState !== WebSocket.OPEN) {
        return false
      }
      socket.send(JSON.stringify(data))
      return true
    },
    close() {
      if (socket.readyState === WebSocket.OPEN || socket.readyState === WebSocket.CONNECTING) {
        socket.close()
      }
    },
    get readyState() {
      return socket.readyState
    }
  }
}

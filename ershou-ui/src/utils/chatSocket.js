import { getToken } from '@/utils/auth'

const DEFAULT_RECONNECT_DELAY = 3000
const DEFAULT_HEARTBEAT_INTERVAL = 25000

function buildWsUrl() {
  const token = getToken()
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  const baseApi = process.env.VUE_APP_BASE_API || ''
  return `${protocol}//${window.location.host}${baseApi}/ws/chat?token=${encodeURIComponent(token || '')}`
}

export function createChatSocket(
  { onMessage, onOpen, onClose, onError, onReconnectOpen } = {},
  { reconnectDelay = DEFAULT_RECONNECT_DELAY, heartbeatInterval = DEFAULT_HEARTBEAT_INTERVAL } = {}
) {
  let socket = null
  let manualClosed = false
  let reconnectTimer = null
  let heartbeatTimer = null
  let hasOpened = false

  const clearReconnectTimer = () => {
    if (reconnectTimer) {
      clearTimeout(reconnectTimer)
      reconnectTimer = null
    }
  }

  const stopHeartbeat = () => {
    if (heartbeatTimer) {
      clearInterval(heartbeatTimer)
      heartbeatTimer = null
    }
  }

  const startHeartbeat = () => {
    stopHeartbeat()
    heartbeatTimer = setInterval(() => {
      if (socket && socket.readyState === WebSocket.OPEN) {
        socket.send(JSON.stringify({ type: 'ping' }))
      }
    }, heartbeatInterval)
  }

  const scheduleReconnect = () => {
    if (manualClosed || reconnectTimer) return
    reconnectTimer = setTimeout(() => {
      reconnectTimer = null
      connect(true)
    }, reconnectDelay)
  }

  const connect = isReconnect => {
    socket = new WebSocket(buildWsUrl())

    socket.onopen = event => {
      startHeartbeat()
      if (onOpen) onOpen(event)
      if (isReconnect && hasOpened && onReconnectOpen) onReconnectOpen(event)
      hasOpened = true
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
      stopHeartbeat()
      if (onClose) onClose(event)
      scheduleReconnect()
    }

    socket.onerror = event => {
      if (onError) onError(event)
      if (socket && socket.readyState !== WebSocket.CLOSED && socket.readyState !== WebSocket.CLOSING) {
        socket.close()
      }
    }
  }

  connect(false)

  return {
    send(data) {
      if (!socket || socket.readyState !== WebSocket.OPEN) {
        return false
      }
      socket.send(JSON.stringify(data))
      return true
    },
    close() {
      manualClosed = true
      clearReconnectTimer()
      stopHeartbeat()
      if (socket && (socket.readyState === WebSocket.OPEN || socket.readyState === WebSocket.CONNECTING)) {
        socket.close()
      }
    },
    get readyState() {
      return socket ? socket.readyState : WebSocket.CLOSED
    }
  }
}

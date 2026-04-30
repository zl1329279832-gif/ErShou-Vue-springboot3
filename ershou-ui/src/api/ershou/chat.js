import request from '@/utils/request'

export function createChatSession(goodsId) {
  return request({ url: '/ershou/chat/session/' + goodsId, method: 'post' })
}

export function listChatSessions() {
  return request({ url: '/ershou/chat/sessions', method: 'get' })
}

export function listChatMessages(sessionId, query) {
  return request({ url: '/ershou/chat/messages/' + sessionId, method: 'get', params: query })
}

export function sendChatMessage(data) {
  return request({ url: '/ershou/chat/message', method: 'post', data })
}

export function markChatRead(sessionId) {
  return request({ url: '/ershou/chat/read/' + sessionId, method: 'put' })
}

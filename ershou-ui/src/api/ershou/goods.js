import request from '@/utils/request'

export function listPublicGoods(query) {
  return request({ url: '/ershou/goods/public/list', method: 'get', params: query })
}

export function getPublicGoods(id) {
  return request({ url: '/ershou/goods/public/' + id, method: 'get' })
}

export function listAdminGoods(query) {
  return request({ url: '/ershou/goods/admin/list', method: 'get', params: query })
}

export function listSellerCandidates(query) {
  return request({ url: '/ershou/goods/admin/sellers', method: 'get', params: query })
}

export function getAdminGoods(goodsId) {
  return request({ url: '/ershou/goods/admin/' + goodsId, method: 'get' })
}

export function adminPublishGoods(data) {
  return request({ url: '/ershou/goods/admin', method: 'post', data })
}

export function adminUpdateGoods(data) {
  return request({ url: '/ershou/goods/admin', method: 'put', data })
}

export function listMyGoods(query) {
  return request({ url: '/ershou/goods/my/list', method: 'get', params: query })
}

export function publishGoods(data) {
  return request({ url: '/ershou/goods', method: 'post', data })
}

export function updateGoods(data) {
  return request({ url: '/ershou/goods', method: 'put', data })
}

export function offlineGoods(id) {
  return request({ url: '/ershou/goods/offline/' + id, method: 'put' })
}

export function auditPass(id, auditRemark) {
  return request({ url: '/ershou/goods/audit/pass/' + id, method: 'put', params: { auditRemark } })
}

export function auditReject(id, auditRemark) {
  return request({ url: '/ershou/goods/audit/reject/' + id, method: 'put', params: { auditRemark } })
}

export function forceOfflineGoods(id) {
  return request({ url: '/ershou/goods/admin/forceOffline/' + id, method: 'put' })
}

export function adminOnlineGoods(id) {
  return request({ url: '/ershou/goods/admin/online/' + id, method: 'put' })
}

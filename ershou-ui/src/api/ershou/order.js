import request from '@/utils/request'

export function createOrder(goodsId) {
  return request({ url: '/ershou/order/create/' + goodsId, method: 'post' })
}

export function listMyBuy(query) {
  return request({ url: '/ershou/order/my/buy', method: 'get', params: query })
}

export function listMySell(query) {
  return request({ url: '/ershou/order/my/sell', method: 'get', params: query })
}

export function getOrderDetail(orderId) {
  return request({ url: '/ershou/order/detail/' + orderId, method: 'get' })
}

export function cancelOrder(orderId) {
  return request({ url: '/ershou/order/cancel/' + orderId, method: 'put' })
}

export function completeOrder(orderId) {
  return request({ url: '/ershou/order/complete/' + orderId, method: 'put' })
}

export function listAdminOrders(query) {
  return request({ url: '/ershou/order/admin/list', method: 'get', params: query })
}

import request from '@/utils/request'

export function getAlipayPage(orderId, returnUrl) {
  return request({ url: '/ershou/pay/alipay/page/' + orderId, method: 'get', params: { returnUrl } })
}

export function confirmAlipayReturn(params) {
  return request({ url: '/ershou/pay/alipay/return', method: 'get', params })
}

import request from '@/utils/request'

export function getAlipayPage(orderId) {
  return request({ url: '/ershou/pay/alipay/page/' + orderId, method: 'get' })
}

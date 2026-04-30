import request from '@/utils/request'

export function listAdminPayRecord(query) {
  return request({ url: '/ershou/payRecord/admin/list', method: 'get', params: query })
}

export function listMyPayRecord(query) {
  return request({ url: '/ershou/payRecord/my/list', method: 'get', params: query })
}

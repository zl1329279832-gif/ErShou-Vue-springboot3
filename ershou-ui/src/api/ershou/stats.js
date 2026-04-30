import request from '@/utils/request'

export function getDashboard(recentDays) {
  return request({ url: '/ershou/stats/dashboard', method: 'get', params: { recentDays } })
}

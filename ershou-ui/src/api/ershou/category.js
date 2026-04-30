import request from '@/utils/request'

export function listPublicCategory() {
  return request({ url: '/ershou/category/public/list', method: 'get' })
}

export function listCategory(query) {
  return request({ url: '/ershou/category/list', method: 'get', params: query })
}

export function listCategoryExcludeChild(id) {
  return request({ url: '/ershou/category/list/exclude/' + id, method: 'get' })
}

export function getCategory(id) {
  return request({ url: '/ershou/category/get/' + id, method: 'get' })
}

export function addCategory(data) {
  return request({ url: '/ershou/category', method: 'post', data })
}

export function updateCategory(data) {
  return request({ url: '/ershou/category', method: 'put', data })
}

export function delCategory(ids) {
  return request({ url: '/ershou/category/' + ids, method: 'delete' })
}

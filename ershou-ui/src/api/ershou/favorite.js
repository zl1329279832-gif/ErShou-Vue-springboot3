import request from '@/utils/request'

export function addFavorite(goodsId) {
  return request({ url: '/ershou/favorite/' + goodsId, method: 'post' })
}

export function removeFavorite(goodsId) {
  return request({ url: '/ershou/favorite/' + goodsId, method: 'delete' })
}

export function favoriteExists(goodsId) {
  return request({ url: '/ershou/favorite/exists/' + goodsId, method: 'get' })
}

export function listFavorites() {
  return request({ url: '/ershou/favorite/list', method: 'get' })
}

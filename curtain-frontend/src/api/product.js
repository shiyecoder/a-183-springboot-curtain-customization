import request from '@/utils/request'

export function getProductList(params) {
  return request({ url: '/api/product', method: 'get', params })
}

export function getAllProducts() {
  return request({ url: '/api/product/all', method: 'get' })
}

export function addProduct(data) {
  return request({ url: '/api/product', method: 'post', data })
}

export function updateProduct(data) {
  return request({ url: '/api/product', method: 'put', data })
}

export function deleteProduct(id) {
  return request({ url: '/api/product/' + id, method: 'delete' })
}

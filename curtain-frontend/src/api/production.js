import request from '@/utils/request'

export function getProductionList(params) {
  return request({ url: '/api/production', method: 'get', params })
}

export function addProduction(data) {
  return request({ url: '/api/production', method: 'post', data })
}

export function updateProduction(data) {
  return request({ url: '/api/production', method: 'put', data })
}

export function deleteProduction(id) {
  return request({ url: '/api/production/' + id, method: 'delete' })
}

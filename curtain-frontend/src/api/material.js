import request from '@/utils/request'

export function getMaterialList(params) {
  return request({ url: '/api/material', method: 'get', params })
}

export function getAllMaterials() {
  return request({ url: '/api/material/all', method: 'get' })
}

export function addMaterial(data) {
  return request({ url: '/api/material', method: 'post', data })
}

export function updateMaterial(data) {
  return request({ url: '/api/material', method: 'put', data })
}

export function deleteMaterial(id) {
  return request({ url: '/api/material/' + id, method: 'delete' })
}

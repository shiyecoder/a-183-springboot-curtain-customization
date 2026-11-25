import request from '@/utils/request'

export function getAnnouncementList(params) {
  return request({ url: '/api/announcement', method: 'get', params })
}

export function addAnnouncement(data) {
  return request({ url: '/api/announcement', method: 'post', data })
}

export function updateAnnouncement(data) {
  return request({ url: '/api/announcement', method: 'put', data })
}

export function deleteAnnouncement(id) {
  return request({ url: '/api/announcement/' + id, method: 'delete' })
}

/** 修改公告状态(发布/取消) */
export function updateAnnouncementStatus(data) {
  return request({ url: '/api/announcement/status', method: 'put', data })
}

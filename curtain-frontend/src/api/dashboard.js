import request from '@/utils/request'

/** 获取首页Dashboard统计数据(所有图表数据) */
export function getDashboardStats() {
  return request({ url: '/api/dashboard/stats', method: 'get' })
}

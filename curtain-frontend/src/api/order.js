import request from '@/utils/request'

/** 获取订单列表(管理员-分页) */
export function getOrderList(params) {
  return request({ url: '/api/order', method: 'get', params })
}

/** 获取我的订单(客户) */
export function getMyOrders(params) {
  return request({ url: '/api/order/my', method: 'get', params })
}

/** 新增订单 */
export function addOrder(data) {
  return request({ url: '/api/order', method: 'post', data })
}

/** 修改订单 */
export function updateOrder(data) {
  return request({ url: '/api/order', method: 'put', data })
}

/** 删除订单 */
export function deleteOrder(id) {
  return request({ url: '/api/order/' + id, method: 'delete' })
}

/** 修改订单状态 */
export function updateOrderStatus(data) {
  return request({ url: '/api/order/status', method: 'put', data })
}

/** 支付订单 */
export function payOrder(data) {
  return request({ url: '/api/order/pay', method: 'post', data })
}

/** 取消订单(含退款) */
export function cancelOrder(data) {
  return request({ url: '/api/order/cancel', method: 'post', data })
}

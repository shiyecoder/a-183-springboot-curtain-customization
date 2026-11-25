import request from '@/utils/request'

/** 获取用户列表(分页) */
export function getUserList(params) {
  return request({ url: '/api/user', method: 'get', params })
}

/** 获取当前登录用户信息 */
export function getUserInfo() {
  return request({ url: '/api/user/info', method: 'get' })
}

/** 新增用户 */
export function addUser(data) {
  return request({ url: '/api/user', method: 'post', data })
}

/** 修改用户 */
export function updateUser(data) {
  return request({ url: '/api/user', method: 'put', data })
}

/** 删除用户 */
export function deleteUser(id) {
  return request({ url: '/api/user/' + id, method: 'delete' })
}

/** 修改密码 */
export function updatePassword(data) {
  return request({ url: '/api/user/password', method: 'put', data })
}

/** 修改头像 */
export function updateAvatar(data) {
  return request({ url: '/api/user/avatar', method: 'put', data })
}

/** 修改个人信息 */
export function updateProfile(data) {
  return request({ url: '/api/user/profile', method: 'put', data })
}

/** 设置支付密码 */
export function setPayPassword(data) {
  return request({ url: '/api/user/pay-password', method: 'post', data })
}

/** 修改支付密码 */
export function updatePayPassword(data) {
  return request({ url: '/api/user/pay-password', method: 'put', data })
}

/** 充值余额 */
export function rechargeBalance(data) {
  return request({ url: '/api/user/recharge', method: 'post', data })
}

/** 获取余额 */
export function getBalance() {
  return request({ url: '/api/user/balance', method: 'get' })
}

/** 获取钱包流水 */
export function getWalletRecords(params) {
  return request({ url: '/api/wallet-record', method: 'get', params })
}

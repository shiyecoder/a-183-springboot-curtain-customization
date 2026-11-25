/**
 * 认证工具 - 管理token的存储和获取
 */

const TOKEN_KEY = 'curtain_token'
const USER_KEY = 'curtain_user'

/** 获取token */
export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

/** 设置token */
export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

/** 移除token */
export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
}

/** 获取用户信息 */
export function getUser() {
  const userStr = localStorage.getItem(USER_KEY)
  return userStr ? JSON.parse(userStr) : null
}

/** 设置用户信息 */
export function setUser(user) {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

/** 移除用户信息 */
export function removeUser() {
  localStorage.removeItem(USER_KEY)
}

/** 清除所有登录信息 */
export function clearAuth() {
  removeToken()
  removeUser()
}

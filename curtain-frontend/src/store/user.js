/**
 * Pinia 用户状态管理 - 管理登录状态、用户信息、动态菜单
 */
import { defineStore } from 'pinia'
import { getToken, setToken, setUser, getUser, clearAuth } from '@/utils/auth'
import { getUserInfo } from '@/api/user'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken() || '',
    userInfo: getUser() || {},
    menus: JSON.parse(localStorage.getItem('menus') || '[]'),
    hasPayPassword: JSON.parse(localStorage.getItem('hasPayPassword') || 'false')
  }),

  getters: {
    /** 是否已登录 */
    isLogin: (state) => !!state.token,
    /** 用户名 */
    username: (state) => state.userInfo.username || '',
    /** 昵称 */
    nickname: (state) => state.userInfo.nickname || state.userInfo.username || '',
    /** 头像 */
    avatar: (state) => state.userInfo.avatar || '',
    /** 角色key */
    roleKey: (state) => state.userInfo.roleKey || '',
    /** 是否为管理员 */
    isAdmin: (state) => state.userInfo.roleKey === 'admin',
    /** 用户余额 */
    balance: (state) => state.userInfo.balance || 0
  },

  actions: {
    /** 设置登录信息（登录成功后调用） */
    setLoginInfo(data) {
      this.token = data.token
      this.userInfo = data.user || data
      this.menus = data.user?.menus || data.menus || []
      this.hasPayPassword = data.hasPayPassword || false
      setToken(data.token)
      setUser(this.userInfo)
      localStorage.setItem('menus', JSON.stringify(this.menus))
      localStorage.setItem('hasPayPassword', JSON.stringify(this.hasPayPassword))
    },

    /** 获取用户信息（刷新页面时重新获取） */
    async fetchUserInfo() {
      try {
        const res = await getUserInfo()
        if (res.data) {
          this.userInfo = res.data.user || res.data
          this.menus = res.data.menus || this.menus
          this.hasPayPassword = res.data.hasPayPassword || false
          setUser(this.userInfo)
          localStorage.setItem('menus', JSON.stringify(this.menus))
          localStorage.setItem('hasPayPassword', JSON.stringify(this.hasPayPassword))
        }
        return res
      } catch (err) {
        return Promise.reject(err)
      }
    },

    /** 更新头像 */
    updateUserAvatar(avatar) {
      this.userInfo.avatar = avatar
      setUser(this.userInfo)
    },

    /** 更新用户信息 */
    updateUserInfo(info) {
      Object.assign(this.userInfo, info)
      setUser(this.userInfo)
    },

    /** 退出登录 */
    logout() {
      this.token = ''
      this.userInfo = {}
      this.menus = []
      this.hasPayPassword = false
      localStorage.removeItem('menus')
      localStorage.removeItem('hasPayPassword')
      clearAuth()
    }
  }
})

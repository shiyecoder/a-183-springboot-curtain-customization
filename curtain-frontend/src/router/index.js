/**
 * Vue Router 路由配置 - 所有页面路由 + 导航守卫
 */
import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/auth'
import { useUserStore } from '@/store/user'
import Layout from '@/layout/index.vue'
import UserLayout from '@/layout/UserLayout.vue'

// 静态路由（所有角色都可以访问）
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册' }
  },
  // ======== 用户端路由（UserLayout 顶部导航） ========
  {
    path: '/',
    component: UserLayout,
    children: [
      {
        path: 'home',
        name: 'UserHome',
        component: () => import('@/views/user/home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'products',
        name: 'UserProducts',
        component: () => import('@/views/user/products.vue'),
        meta: { title: '窗帘展厅' }
      },
      {
        path: 'my-orders',
        name: 'UserOrders',
        component: () => import('@/views/user/orders.vue'),
        meta: { title: '我的订单' }
      },
      {
        path: 'user-profile',
        name: 'UserProfile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人信息' }
      }
    ]
  },
  // ======== 管理端路由（Layout 侧边栏） ========
  {
    path: '/admin',
    component: Layout,
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', requireAdmin: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人信息' }
      },
      // 系统管理
      {
        path: 'system/user',
        name: 'SystemUser',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', requireAdmin: true }
      },
      {
        path: 'system/role',
        name: 'SystemRole',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', requireAdmin: true }
      },
      {
        path: 'system/menu',
        name: 'SystemMenu',
        component: () => import('@/views/system/menu/index.vue'),
        meta: { title: '菜单管理', requireAdmin: true }
      },
      // 窗帘管理
      {
        path: 'curtain/category',
        name: 'CurtainCategory',
        component: () => import('@/views/curtain/category/index.vue'),
        meta: { title: '窗帘分类', requireAdmin: true }
      },
      {
        path: 'curtain/product',
        name: 'CurtainProduct',
        component: () => import('@/views/curtain/product/index.vue'),
        meta: { title: '窗帘产品', requireAdmin: true }
      },
      {
        path: 'curtain/material',
        name: 'CurtainMaterial',
        component: () => import('@/views/curtain/material/index.vue'),
        meta: { title: '面料材质', requireAdmin: true }
      },
      // 订单管理
      {
        path: 'order',
        name: 'Order',
        component: () => import('@/views/order/index.vue'),
        meta: { title: '订单管理', requireAdmin: true }
      },
      // 生产管理
      {
        path: 'production',
        name: 'Production',
        component: () => import('@/views/production/index.vue'),
        meta: { title: '生产管理', requireAdmin: true }
      },
      // 库存管理
      {
        path: 'inventory',
        name: 'Inventory',
        component: () => import('@/views/inventory/index.vue'),
        meta: { title: '库存管理', requireAdmin: true }
      },
      // 系统公告
      {
        path: 'announcement',
        name: 'Announcement',
        component: () => import('@/views/announcement/index.vue'),
        meta: { title: '系统公告', requireAdmin: true }
      }
    ]
  },
  // 404
  {
    path: '/:pathMatch(.*)*',
    redirect: '/home'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 白名单路由（不需要登录就能访问）
const whiteList = ['/login', '/register']

// 获取角色对应的首页
function getHomePage(userStore) {
  return userStore.isAdmin ? '/admin/dashboard' : '/home'
}

// 导航守卫
router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? to.meta.title + ' - 窗帘定制管理系统' : '窗帘定制管理系统'
  const token = getToken()
  if (token) {
    // 已登录
    if (to.path === '/login' || to.path === '/register') {
      const userStore = useUserStore()
      next(getHomePage(userStore))
    } else {
      const userStore = useUserStore()
      // 刷新页面时菜单为空，重新获取用户信息
      if (userStore.menus.length === 0) {
        try {
          await userStore.fetchUserInfo()
        } catch (e) { /* ignore */ }
      }

      // 权限控制：普通用户不能访问 admin 路由
      if (to.meta.requireAdmin && !userStore.isAdmin) {
        next('/home')
        return
      }

      // 根路径重定向到对应首页
      if (to.path === '/') {
        next(getHomePage(userStore))
        return
      }

      next()
    }
  } else {
    // 未登录
    if (whiteList.includes(to.path)) {
      next()
    } else {
      next('/login')
    }
  }
})

export default router

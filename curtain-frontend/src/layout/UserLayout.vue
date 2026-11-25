<template>
  <div class="user-layout">
    <!-- 顶部导航栏 -->
    <header class="top-nav">
      <div class="nav-inner">
        <div class="nav-brand" @click="$router.push('/home')">
          <svg class="brand-icon" viewBox="0 0 36 36" fill="none">
            <rect x="4" y="2" width="28" height="2.5" rx="1.25" fill="#c8a86e"/>
            <path d="M6,4.5 Q8,7 7,14 Q6,21 9,28 L6,28 Q4,21 5,14 Q6,7 6,4.5Z" fill="#2d8cf0" opacity="0.7"/>
            <path d="M11,4.5 Q14,8 12,15 Q10,22 14,28 L11,28 Q9,21 10,14 Q11,7 11,4.5Z" fill="#2d8cf0" opacity="0.8"/>
            <path d="M16,4.5 Q18,7 17,15 Q16,23 19,28 L16,28 Q14,22 15,15 Q16,7 16,4.5Z" fill="#2d8cf0" opacity="0.9"/>
            <path d="M21,4.5 Q23,8 22,15 Q21,22 24,28 L21,28 Q19,21 20,14 Q21,7 21,4.5Z" fill="#2d8cf0" opacity="0.8"/>
            <path d="M26,4.5 Q28,7 27,14 Q26,21 29,28 L26,28 Q24,21 25,14 Q26,7 26,4.5Z" fill="#2d8cf0" opacity="0.7"/>
          </svg>
          <span class="brand-text">窗帘定制</span>
        </div>

        <nav class="nav-menu">
          <router-link to="/home" class="nav-item" :class="{ active: $route.path === '/home' }">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </router-link>
          <router-link to="/products" class="nav-item" :class="{ active: $route.path === '/products' }">
            <el-icon><Goods /></el-icon>
            <span>窗帘展厅</span>
          </router-link>
          <router-link to="/my-orders" class="nav-item" :class="{ active: $route.path === '/my-orders' }">
            <el-icon><List /></el-icon>
            <span>我的订单</span>
          </router-link>
        </nav>

        <div class="nav-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="avatarUrl" class="nav-avatar">
                <el-icon :size="16"><UserFilled /></el-icon>
              </el-avatar>
              <span class="user-name">{{ userStore.nickname }}</span>
              <el-icon class="arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile"><el-icon><User /></el-icon>个人信息</el-dropdown-item>
                <el-dropdown-item divided command="logout"><el-icon><SwitchButton /></el-icon>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- 页面主体 -->
    <main class="user-main">
      <router-view />
    </main>

    <!-- 页脚 -->
    <footer class="user-footer">
      <p>© 2026 窗帘定制管理系统 · 为您打造专属居家体验</p>
    </footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const avatarUrl = computed(() => {
  if (userStore.avatar) {
    if (userStore.avatar.startsWith('http')) return userStore.avatar
    return '/uploads/' + userStore.avatar
  }
  return ''
})

const handleCommand = (cmd) => {
  if (cmd === 'profile') {
    router.push('/user-profile')
  } else if (cmd === 'logout') {
    ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' }).then(() => {
      userStore.logout()
      router.push('/login')
      ElMessage.success('已退出登录')
    }).catch(() => {})
  }
}
</script>

<style scoped>
.user-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

/* ========== 顶部导航 ========== */
.top-nav {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}
.nav-inner {
  max-width: 1280px;
  margin: 0 auto;
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 24px;
}

.nav-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  margin-right: 48px;
  flex-shrink: 0;
}
.brand-icon { width: 32px; height: 32px; }
.brand-text {
  font-size: 18px;
  font-weight: 700;
  color: #1d2b3a;
  letter-spacing: 2px;
}

.nav-menu {
  display: flex;
  gap: 6px;
  flex: 1;
}
.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 20px;
  border-radius: 8px;
  color: #606266;
  text-decoration: none;
  font-size: 15px;
  transition: all 0.25s;
}
.nav-item:hover {
  background: #f0f7ff;
  color: #2d8cf0;
}
.nav-item.active {
  background: linear-gradient(135deg, #2d8cf0, #1a6ed0);
  color: #fff;
  font-weight: 600;
}

.nav-right { margin-left: auto; }
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.2s;
}
.user-info:hover { background: #f5f7fa; }
.nav-avatar { background: #2d8cf0; flex-shrink: 0; }
.user-name { font-size: 14px; color: #333; }
.arrow { color: #909399; font-size: 12px; }

/* ========== 主体内容 ========== */
.user-main {
  flex: 1;
  max-width: 1280px;
  width: 100%;
  margin: 0 auto;
  padding: 24px;
}

/* ========== 页脚 ========== */
.user-footer {
  text-align: center;
  padding: 20px;
  color: #909399;
  font-size: 13px;
  border-top: 1px solid #ebeef5;
  background: #fff;
}
.user-footer p { margin: 0; }

@media (max-width: 768px) {
  .nav-inner { padding: 0 12px; }
  .nav-brand { margin-right: 16px; }
  .brand-text { display: none; }
  .nav-item span { display: none; }
  .nav-item { padding: 8px 12px; }
  .user-name { display: none; }
  .user-main { padding: 16px; }
}
</style>

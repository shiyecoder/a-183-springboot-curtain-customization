<template>
  <div class="register-container">
    <!-- SVG窗帘主题背景图 -->
    <svg class="bg-svg" viewBox="0 0 1920 1080" preserveAspectRatio="xMidYMid slice" xmlns="http://www.w3.org/2000/svg">
      <defs>
        <linearGradient id="rSkyGrad" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="#0b1a2e"/>
          <stop offset="50%" stop-color="#132d4f"/>
          <stop offset="100%" stop-color="#0e2240"/>
        </linearGradient>
        <linearGradient id="rCurtainL" x1="1" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="#1a4a7a"/>
          <stop offset="40%" stop-color="#1e5a90"/>
          <stop offset="100%" stop-color="#0f2d4d"/>
        </linearGradient>
        <linearGradient id="rCurtainR" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0%" stop-color="#1a4a7a"/>
          <stop offset="40%" stop-color="#1e5a90"/>
          <stop offset="100%" stop-color="#0f2d4d"/>
        </linearGradient>
        <linearGradient id="rRod" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="#d4b87c"/>
          <stop offset="50%" stop-color="#a07840"/>
          <stop offset="100%" stop-color="#c8a86e"/>
        </linearGradient>
        <linearGradient id="rTie" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0%" stop-color="#c8a86e"/>
          <stop offset="100%" stop-color="#8a6530"/>
        </linearGradient>
        <radialGradient id="rGlow1" cx="30%" cy="60%"><stop offset="0%" stop-color="rgba(45,140,240,0.12)"/><stop offset="100%" stop-color="transparent"/></radialGradient>
        <radialGradient id="rGlow2" cx="75%" cy="40%"><stop offset="0%" stop-color="rgba(45,140,240,0.08)"/><stop offset="100%" stop-color="transparent"/></radialGradient>
      </defs>
      <rect width="1920" height="1080" fill="url(#rSkyGrad)"/>
      <rect width="1920" height="1080" fill="url(#rGlow1)"/>
      <rect width="1920" height="1080" fill="url(#rGlow2)"/>
      <!-- 星星 -->
      <g fill="#fff" opacity="0.4"><circle cx="180" cy="100" r="1.5"/><circle cx="500" cy="70" r="1"/><circle cx="750" cy="180" r="1.2"/><circle cx="1050" cy="130" r="1.5"/><circle cx="1350" cy="90" r="1"/><circle cx="1700" cy="110" r="1.3"/><circle cx="350" cy="280" r="0.8"/><circle cx="1800" cy="220" r="1"/><circle cx="960" cy="60" r="1.5"/></g>
      <!-- 窗帘杆 -->
      <rect x="0" y="0" width="1920" height="14" fill="url(#rRod)"/>
      <circle cx="40" cy="7" r="10" fill="#b8963e" stroke="#8a6530" stroke-width="1.5"/>
      <circle cx="1880" cy="7" r="10" fill="#b8963e" stroke="#8a6530" stroke-width="1.5"/>
      <g fill="none" stroke="#c8a86e" stroke-width="2" opacity="0.6">
        <circle cx="120" cy="14" r="6"/><circle cx="200" cy="14" r="6"/><circle cx="280" cy="14" r="6"/><circle cx="360" cy="14" r="6"/>
        <circle cx="1560" cy="14" r="6"/><circle cx="1640" cy="14" r="6"/><circle cx="1720" cy="14" r="6"/><circle cx="1800" cy="14" r="6"/>
      </g>
      <!-- 左侧窗帘 -->
      <path d="M0,14 C80,14 100,14 420,14 C410,200 440,400 380,600 C350,720 300,850 260,1080 L0,1080 Z" fill="url(#rCurtainL)" opacity="0.85"/>
      <path d="M0,14 C40,14 60,14 180,14 C170,250 200,500 160,750 C140,880 100,950 80,1080 L0,1080 Z" fill="url(#rCurtainL)" opacity="0.4"/>
      <g stroke="rgba(255,255,255,0.06)" stroke-width="1" fill="none">
        <path d="M60,14 C55,300 70,600 40,1080"/><path d="M140,14 C130,300 160,600 110,1080"/><path d="M220,14 C210,250 240,500 200,800"/>
        <path d="M300,14 C290,200 320,450 270,700"/><path d="M370,14 C360,180 380,350 340,550"/>
      </g>
      <ellipse cx="280" cy="420" rx="35" ry="18" fill="url(#rTie)" opacity="0.7"/>
      <path d="M260,400 Q280,440 300,400" stroke="#d4b87c" stroke-width="2.5" fill="none" opacity="0.8"/>
      <!-- 右侧窗帘 -->
      <path d="M1920,14 C1840,14 1820,14 1500,14 C1510,200 1480,400 1540,600 C1570,720 1620,850 1660,1080 L1920,1080 Z" fill="url(#rCurtainR)" opacity="0.85"/>
      <path d="M1920,14 C1880,14 1860,14 1740,14 C1750,250 1720,500 1760,750 C1780,880 1820,950 1840,1080 L1920,1080 Z" fill="url(#rCurtainR)" opacity="0.4"/>
      <g stroke="rgba(255,255,255,0.06)" stroke-width="1" fill="none">
        <path d="M1860,14 C1865,300 1850,600 1880,1080"/><path d="M1780,14 C1790,300 1760,600 1810,1080"/><path d="M1700,14 C1710,250 1680,500 1720,800"/>
        <path d="M1620,14 C1630,200 1600,450 1650,700"/><path d="M1550,14 C1560,180 1540,350 1580,550"/>
      </g>
      <ellipse cx="1640" cy="420" rx="35" ry="18" fill="url(#rTie)" opacity="0.7"/>
      <path d="M1620,400 Q1640,440 1660,400" stroke="#d4b87c" stroke-width="2.5" fill="none" opacity="0.8"/>
      <!-- 窗帘顶部褶边 -->
      <path d="M0,14 Q60,55 120,20 Q180,55 240,20 Q300,55 360,22 Q420,50 480,14" fill="rgba(20,60,110,0.5)"/>
      <path d="M1440,14 Q1500,50 1560,22 Q1620,55 1680,20 Q1740,55 1800,20 Q1860,55 1920,14" fill="rgba(20,60,110,0.5)"/>
      <!-- 地板 -->
      <rect x="0" y="980" width="1920" height="100" fill="rgba(10,20,35,0.5)"/>
      <line x1="0" y1="980" x2="1920" y2="980" stroke="rgba(45,140,240,0.08)" stroke-width="1"/>
      <ellipse cx="960" cy="350" rx="300" ry="250" fill="rgba(45,140,240,0.03)"/>
    </svg>

    <!-- 注册卡片 -->
    <div class="register-card">
      <div class="card-header">
        <div class="logo-wrap">
          <svg class="logo-icon" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
            <rect x="8" y="4" width="32" height="3" rx="1.5" fill="#c8a86e"/>
            <path d="M10,7 Q12,10 11,20 Q10,30 14,40 L10,40 Q8,30 9,20 Q10,10 10,7Z" fill="#2d8cf0" opacity="0.7"/>
            <path d="M16,7 Q19,12 17,22 Q15,32 20,40 L16,40 Q13,30 15,20 Q17,10 16,7Z" fill="#2d8cf0" opacity="0.8"/>
            <path d="M22,7 Q25,11 24,22 Q23,33 26,40 L22,40 Q20,31 21,22 Q22,11 22,7Z" fill="#2d8cf0" opacity="0.9"/>
            <path d="M28,7 Q30,12 29,22 Q28,32 32,40 L28,40 Q26,30 27,20 Q28,10 28,7Z" fill="#2d8cf0" opacity="0.8"/>
            <path d="M34,7 Q36,10 35,20 Q34,30 38,40 L34,40 Q32,30 33,20 Q34,10 34,7Z" fill="#2d8cf0" opacity="0.7"/>
            <ellipse cx="24" cy="28" rx="6" ry="3" fill="none" stroke="#c8a86e" stroke-width="1.5" opacity="0.8"/>
          </svg>
        </div>
        <h1 class="system-title">创建账号</h1>
        <p class="system-subtitle">注册后即可使用系统全部功能</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" class="register-form" label-width="0">
        <div class="form-row">
          <el-form-item prop="username" class="form-col">
            <el-input v-model="form.username" prefix-icon="User" placeholder="用户名" size="large" />
          </el-form-item>
          <el-form-item prop="nickname" class="form-col">
            <el-input v-model="form.nickname" prefix-icon="UserFilled" placeholder="昵称" size="large" />
          </el-form-item>
        </div>
        <el-form-item prop="phone">
          <el-input v-model="form.phone" prefix-icon="Phone" placeholder="手机号" size="large" />
        </el-form-item>
        <div class="form-row">
          <el-form-item prop="password" class="form-col">
            <el-input v-model="form.password" prefix-icon="Lock" type="password" show-password placeholder="密码" size="large" />
          </el-form-item>
          <el-form-item prop="confirmPassword" class="form-col">
            <el-input v-model="form.confirmPassword" prefix-icon="Lock" type="password" show-password placeholder="确认密码" size="large" />
          </el-form-item>
        </div>
        <el-form-item prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择角色" size="large" style="width: 100%">
            <el-option v-for="r in roleOptions" :key="r.id" :label="r.roleName" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" class="register-btn" :loading="loading" @click="handleRegister">
            注 册
          </el-button>
        </el-form-item>
      </el-form>

      <div class="card-footer">
        <span>已有账号？</span>
        <router-link to="/login" class="link">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '@/api/login'
import { getAllRoles } from '@/api/role'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const roleOptions = ref([])

const form = ref({
  username: '',
  nickname: '',
  phone: '',
  password: '',
  confirmPassword: '',
  roleId: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== form.value.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3到20个字符', trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6到20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const handleRegister = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    const res = await register({
      username: form.value.username,
      nickname: form.value.nickname,
      phone: form.value.phone,
      password: form.value.password,
      roleId: form.value.roleId
    })
    if (res.code === 200) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    }
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  try {
    const res = await getAllRoles()
    roleOptions.value = res.data || []
  } catch (e) {
    console.error('加载角色列表失败', e)
  }
})
</script>

<style scoped>
.register-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: #0b1a2e;
}

.bg-svg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.register-card {
  position: relative;
  z-index: 1;
  width: 480px;
  padding: 40px 36px 32px;
  background: rgba(255, 255, 255, 0.06);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  box-shadow:
    0 32px 64px rgba(0, 0, 0, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.08);
}

.card-header {
  text-align: center;
  margin-bottom: 28px;
}
.logo-wrap {
  width: 56px;
  height: 56px;
  margin: 0 auto 14px;
  background: rgba(45, 140, 240, 0.1);
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(45, 140, 240, 0.2);
}
.logo-icon { width: 36px; height: 36px; }
.system-title {
  color: #fff;
  font-size: 22px;
  font-weight: 700;
  margin: 0 0 6px;
  letter-spacing: 2px;
}
.system-subtitle {
  color: rgba(255, 255, 255, 0.4);
  font-size: 13px;
  margin: 0;
}

/* 表单双列布局 */
.form-row {
  display: flex;
  gap: 12px;
}
.form-col {
  flex: 1;
}

.register-form :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: none;
  border-radius: 10px;
}
.register-form :deep(.el-input__wrapper:hover) {
  border-color: rgba(45, 140, 240, 0.4);
}
.register-form :deep(.el-input__wrapper.is-focus) {
  border-color: #2d8cf0;
  box-shadow: 0 0 0 3px rgba(45, 140, 240, 0.15);
}
.register-form :deep(.el-input__inner) {
  color: #fff;
}
.register-form :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.35);
}
.register-form :deep(.el-input__prefix .el-icon) {
  color: rgba(255, 255, 255, 0.4);
}
.register-form :deep(.el-select .el-input__wrapper) {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: none;
  border-radius: 10px;
}

.register-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  letter-spacing: 6px;
  border-radius: 10px;
  background: linear-gradient(135deg, #2d8cf0, #1a6ed0);
  border: none;
  transition: all 0.3s;
}
.register-btn:hover {
  background: linear-gradient(135deg, #4da3f7, #2d8cf0);
  box-shadow: 0 8px 24px rgba(45, 140, 240, 0.3);
  transform: translateY(-1px);
}

.card-footer {
  text-align: center;
  color: rgba(255, 255, 255, 0.4);
  font-size: 14px;
  margin-top: 4px;
}
.link {
  color: #5cb8ff;
  text-decoration: none;
  margin-left: 4px;
  transition: color 0.2s;
}
.link:hover {
  color: #8dd0ff;
  text-decoration: underline;
}

@media (max-width: 540px) {
  .register-card {
    width: calc(100vw - 32px);
    padding: 32px 20px 24px;
  }
  .form-row { flex-direction: column; gap: 0; }
}
</style>

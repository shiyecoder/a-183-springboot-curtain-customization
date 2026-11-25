<template>
  <div class="profile-page">
    <el-row :gutter="24">
      <!-- 左侧：头像信息 -->
      <el-col :span="8">
        <div class="profile-card">
          <div class="avatar-section">
            <el-upload
              class="avatar-uploader"
              action="/api/file/upload"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload"
              accept="image/*"
            >
              <el-avatar :size="100" :src="avatarUrl" class="profile-avatar">
                <el-icon :size="40"><UserFilled /></el-icon>
              </el-avatar>
              <div class="avatar-overlay">
                <el-icon><Camera /></el-icon>
                <span>更换头像</span>
              </div>
            </el-upload>
          </div>
          <div class="user-meta">
            <h3 class="nickname">{{ userStore.nickname }}</h3>
            <p class="role-badge">{{ userStore.userInfo.roleName || '用户' }}</p>
          </div>
          <div class="info-list">
            <div class="info-item">
              <el-icon><User /></el-icon>
              <span>用户名: {{ userStore.username }}</span>
            </div>
            <div class="info-item">
              <el-icon><Phone /></el-icon>
              <span>手机: {{ userStore.userInfo.phone || '未设置' }}</span>
            </div>
            <div class="info-item">
              <el-icon><Message /></el-icon>
              <span>邮箱: {{ userStore.userInfo.email || '未设置' }}</span>
            </div>
            <div class="info-item">
              <el-icon><Calendar /></el-icon>
              <span>注册: {{ $formatTime(userStore.userInfo.createTime) }}</span>
            </div>
            <div class="info-item highlight">
              <el-icon><Wallet /></el-icon>
              <span>余额: ¥{{ Number(userStore.balance || 0).toFixed(2) }}</span>
            </div>
            <div class="info-item">
              <el-icon><Lock /></el-icon>
              <span>支付密码: {{ userStore.hasPayPassword ? '已设置' : '未设置' }}</span>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 右侧：编辑信息 -->
      <el-col :span="16">
        <div class="profile-card">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本信息" name="info">
              <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="80px" style="max-width: 480px;">
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="infoForm.nickname" placeholder="请输入昵称" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item label="性别">
                  <el-radio-group v-model="infoForm.gender">
                    <el-radio :label="1">男</el-radio>
                    <el-radio :label="2">女</el-radio>
                    <el-radio :label="0">未知</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="submitInfo">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="修改密码" name="password">
              <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="90px" style="max-width: 480px;">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="submitPassword">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="钱包与支付" name="wallet">
              <div class="wallet-panel">
                <div class="wallet-card">
                  <span class="wallet-label">当前余额</span>
                  <strong class="wallet-value">¥{{ Number(userStore.balance || 0).toFixed(2) }}</strong>
                  <p class="wallet-tip">余额支付用于窗帘定制订单结算，取消或审核拒绝后原路退回。</p>
                </div>

                <el-form ref="rechargeFormRef" :model="rechargeForm" :rules="rechargeRules" label-width="90px" style="max-width: 520px; margin-top: 24px;">
                  <el-form-item label="充值金额" prop="amount">
                    <div class="recharge-row">
                      <el-input-number v-model="rechargeForm.amount" :min="1" :max="50000" :precision="2" style="width: 220px" />
                      <div class="quick-amounts">
                        <el-button v-for="amount in [200, 500, 1000]" :key="amount" @click="rechargeForm.amount = amount">{{ amount }}元</el-button>
                      </div>
                    </div>
                  </el-form-item>
                  <el-form-item label="支付密码" prop="payPassword">
                    <el-input v-model="rechargeForm.payPassword" type="password" show-password maxlength="6" placeholder="请输入6位支付密码" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="submitRecharge">确认充值</el-button>
                  </el-form-item>
                </el-form>

                <el-divider />

                <el-form
                  ref="payPwdFormRef"
                  :model="payPwdForm"
                  :rules="payPwdRules"
                  label-width="110px"
                  style="max-width: 520px;"
                >
                  <el-form-item v-if="userStore.hasPayPassword" label="原支付密码" prop="oldPayPassword">
                    <el-input v-model="payPwdForm.oldPayPassword" type="password" show-password maxlength="6" placeholder="请输入原支付密码" />
                  </el-form-item>
                  <el-form-item :label="userStore.hasPayPassword ? '新支付密码' : '支付密码'" prop="newPayPassword">
                    <el-input v-model="payPwdForm.newPayPassword" type="password" show-password maxlength="6" placeholder="请输入6位数字支付密码" />
                  </el-form-item>
                  <el-form-item label="确认支付密码" prop="confirmPayPassword">
                    <el-input v-model="payPwdForm.confirmPayPassword" type="password" show-password maxlength="6" placeholder="请再次输入支付密码" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="submitPayPassword">{{ userStore.hasPayPassword ? '修改支付密码' : '设置支付密码' }}</el-button>
                  </el-form-item>
                </el-form>

                <el-divider />

                <div class="record-header">
                  <span class="record-title">余额变动明细</span>
                  <el-select v-model="walletQuery.changeType" placeholder="全部类型" clearable style="width: 140px" @change="handleWalletTypeChange">
                    <el-option label="充值" :value="1" />
                    <el-option label="支付" :value="2" />
                    <el-option label="退款" :value="3" />
                  </el-select>
                </div>
                <el-table :data="walletRecords" border stripe style="width: 100%; margin-top: 16px;">
                  <el-table-column label="类型" width="90">
                    <template #default="{ row }">
                      <el-tag :type="walletTypeTag(row.changeType)" size="small">{{ walletTypeText(row.changeType) }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="金额" width="110">
                    <template #default="{ row }">
                      <span :style="{ color: Number(row.amount) >= 0 ? '#67c23a' : '#f56c6c', fontWeight: 600 }">
                        {{ Number(row.amount) >= 0 ? '+' : '' }}{{ row.amount }}
                      </span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="balanceAfter" label="变动后余额" width="120" />
                  <el-table-column prop="relatedOrderNo" label="关联订单号" min-width="160" show-overflow-tooltip />
                  <el-table-column prop="remark" label="说明" min-width="160" show-overflow-tooltip />
                  <el-table-column label="时间" width="170">
                    <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
                  </el-table-column>
                </el-table>
                <div class="wallet-pagination" v-if="walletTotal > 0">
                  <el-pagination
                    v-model:current-page="walletQuery.pageNum"
                    v-model:page-size="walletQuery.pageSize"
                    :total="walletTotal"
                    layout="total, prev, pager, next"
                    @current-change="loadWalletRecords"
                  />
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { updateProfile, updatePassword, updateAvatar, rechargeBalance, setPayPassword, updatePayPassword, getWalletRecords } from '@/api/user'
import { getToken } from '@/utils/auth'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('info')

// 头像上传
const uploadHeaders = computed(() => ({
  Authorization: 'Bearer ' + (getToken() || '')
}))

const avatarUrl = computed(() => {
  if (userStore.avatar) {
    if (userStore.avatar.startsWith('http')) return userStore.avatar
    return '/uploads/' + userStore.avatar
  }
  return ''
})

const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) { ElMessage.error('只能上传图片！'); return false }
  if (!isLt5M) { ElMessage.error('图片不能超过5MB！'); return false }
  return true
}

const handleAvatarSuccess = async (res) => {
  if (res.code === 200) {
    await updateAvatar({ avatar: res.data })
    userStore.updateUserAvatar(res.data)
    ElMessage.success('头像更新成功')
  }
}

// 基本信息修改
const infoFormRef = ref(null)
const infoForm = ref({ nickname: '', phone: '', email: '', gender: 0 })

const infoRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}

const submitInfo = async () => {
  await infoFormRef.value.validate()
  await updateProfile(infoForm.value)
  userStore.updateUserInfo(infoForm.value)
  ElMessage.success('信息修改成功')
}

// 修改密码
const pwdFormRef = ref(null)
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.value.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6到20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const submitPassword = async () => {
  await pwdFormRef.value.validate()
  await updatePassword({
    oldPassword: pwdForm.value.oldPassword,
    newPassword: pwdForm.value.newPassword
  })
  ElMessage.success('密码修改成功，请重新登录')
  userStore.logout()
  router.push('/login')
}

// 钱包与支付密码
const rechargeFormRef = ref(null)
const rechargeForm = ref({ amount: 200, payPassword: '' })
const rechargeRules = {
  amount: [{ required: true, message: '请输入充值金额', trigger: 'blur' }],
  payPassword: [
    { required: true, message: '请输入支付密码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '支付密码必须为6位数字', trigger: 'blur' }
  ]
}

const payPwdFormRef = ref(null)
const payPwdForm = ref({ oldPayPassword: '', newPayPassword: '', confirmPayPassword: '' })
const validatePayPwdConfirm = (rule, value, callback) => {
  if (value !== payPwdForm.value.newPayPassword) {
    callback(new Error('两次输入的支付密码不一致'))
    return
  }
  callback()
}

const validateOldPayPassword = (rule, value, callback) => {
  if (userStore.hasPayPassword && !value) {
    callback(new Error('请输入原支付密码'))
    return
  }
  callback()
}

const payPwdRules = {
  oldPayPassword: [{ validator: validateOldPayPassword, trigger: 'blur' }],
  newPayPassword: [
    { required: true, message: '请输入支付密码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '支付密码必须为6位数字', trigger: 'blur' }
  ],
  confirmPayPassword: [
    { required: true, message: '请再次输入支付密码', trigger: 'blur' },
    { validator: validatePayPwdConfirm, trigger: 'blur' }
  ]
}

const walletRecords = ref([])
const walletTotal = ref(0)
const walletQuery = ref({ pageNum: 1, pageSize: 8, changeType: null })

const walletTypeText = (type) => ({ 1: '充值', 2: '支付', 3: '退款' }[type] || '其他')
const walletTypeTag = (type) => ({ 1: 'success', 2: 'danger', 3: 'warning' }[type] || 'info')

const loadWalletRecords = async () => {
  const res = await getWalletRecords(walletQuery.value)
  walletRecords.value = res.data?.list || []
  walletTotal.value = res.data?.total || 0
}

const handleWalletTypeChange = () => {
  walletQuery.value.pageNum = 1
  loadWalletRecords()
}

const submitRecharge = async () => {
  await rechargeFormRef.value.validate()
  await rechargeBalance({
    amount: String(rechargeForm.value.amount),
    payPassword: rechargeForm.value.payPassword
  })
  await userStore.fetchUserInfo()
  await loadWalletRecords()
  rechargeForm.value.payPassword = ''
  ElMessage.success('充值成功')
}

const submitPayPassword = async () => {
  await payPwdFormRef.value.validate()
  if (userStore.hasPayPassword) {
    await updatePayPassword({
      oldPayPassword: payPwdForm.value.oldPayPassword,
      newPayPassword: payPwdForm.value.newPayPassword
    })
    ElMessage.success('支付密码修改成功')
  } else {
    await setPayPassword({ payPassword: payPwdForm.value.newPayPassword })
    ElMessage.success('支付密码设置成功')
  }
  payPwdForm.value = { oldPayPassword: '', newPayPassword: '', confirmPayPassword: '' }
  await userStore.fetchUserInfo()
}

// 初始化表单数据
onMounted(() => {
  const u = userStore.userInfo
  infoForm.value = {
    nickname: u.nickname || '',
    phone: u.phone || '',
    email: u.email || '',
    gender: u.gender || 0
  }
  loadWalletRecords()
})
</script>

<style scoped>
.profile-page {
  min-height: 100%;
}
.profile-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}
.avatar-section {
  display: flex;
  justify-content: center;
  margin-bottom: 16px;
  position: relative;
}
.avatar-uploader {
  position: relative;
  cursor: pointer;
}
.avatar-overlay {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 100px;
  height: 32px;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  font-size: 12px;
  border-radius: 0 0 50px 50px;
  opacity: 0;
  transition: opacity 0.2s;
}
.avatar-uploader:hover .avatar-overlay {
  opacity: 1;
}
.profile-avatar {
  background-color: #2d8cf0;
}
.user-meta {
  text-align: center;
  margin-bottom: 24px;
}
.nickname {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #333;
}
.role-badge {
  display: inline-block;
  background: #e8f4ff;
  color: #2d8cf0;
  padding: 2px 12px;
  border-radius: 10px;
  font-size: 12px;
  margin: 0;
}
.info-list {
  border-top: 1px solid #f0f0f0;
  padding-top: 16px;
}
.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  color: #666;
  font-size: 13px;
}
.info-item .el-icon {
  color: #2d8cf0;
}
.info-item.highlight {
  color: #c9891f;
  font-weight: 600;
}
.wallet-panel {
  padding-top: 8px;
}
.wallet-card {
  padding: 20px 24px;
  border-radius: 12px;
  background: linear-gradient(135deg, #fff7e8, #fff1d6);
  border: 1px solid #f7d7a2;
}
.wallet-label {
  display: block;
  color: #8c6a2b;
  font-size: 14px;
  margin-bottom: 8px;
}
.wallet-value {
  display: block;
  color: #ad6800;
  font-size: 32px;
  line-height: 1.2;
}
.wallet-tip {
  margin: 10px 0 0;
  color: #8c6a2b;
  font-size: 13px;
}
.recharge-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.quick-amounts {
  display: flex;
  gap: 8px;
}
.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-top: 8px;
}
.record-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
.wallet-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>

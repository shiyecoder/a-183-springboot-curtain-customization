<template>
  <div class="products-page">
    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-left">
        <span class="filter-label">分类：</span>
        <el-radio-group v-model="activeCategory" size="default" @change="handleFilter">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button v-for="c in categories" :key="c.id" :label="c.id">{{ c.name }}</el-radio-button>
        </el-radio-group>
      </div>
      <div class="filter-right">
        <el-input v-model="keyword" placeholder="搜索窗帘名称..." prefix-icon="Search" clearable style="width: 240px" @clear="handleFilter" @keyup.enter="handleFilter" />
      </div>
    </div>

    <!-- 产品列表 -->
    <div class="product-grid" v-loading="loading">
      <div v-for="item in displayList" :key="item.id" class="product-card" @click="openDetail(item)">
        <div class="card-img">
          <el-image v-if="item.image" :src="'/uploads/' + item.image" fit="cover" class="img" />
          <div v-else class="img-placeholder">
            <svg viewBox="0 0 64 64" fill="none" width="56" height="56">
              <rect x="8" y="6" width="48" height="4" rx="2" fill="#c8a86e" opacity="0.4"/>
              <path d="M14,10 Q17,18 15,30 Q13,42 18,54 L14,54 Q11,42 13,30 Q15,18 14,10Z" fill="#2d8cf0" opacity="0.15"/>
              <path d="M26,10 Q29,16 27,32 Q25,46 30,54 L26,54 Q23,44 25,30 Q27,16 26,10Z" fill="#2d8cf0" opacity="0.2"/>
              <path d="M38,10 Q41,16 39,32 Q37,46 42,54 L38,54 Q35,44 37,30 Q39,16 38,10Z" fill="#2d8cf0" opacity="0.2"/>
              <path d="M50,10 Q52,18 51,30 Q50,42 53,54 L50,54 Q47,42 49,30 Q51,18 50,10Z" fill="#2d8cf0" opacity="0.15"/>
            </svg>
          </div>
        </div>
        <div class="card-body">
          <div class="card-header">
            <h3 class="card-title">{{ item.name }}</h3>
          </div>
          <div class="card-tags">
            <el-tag size="small" type="success" effect="light" v-if="item.style">{{ item.style }}</el-tag>
            <el-tag size="small" effect="plain" type="info">{{ item.categoryName || '未分类' }}</el-tag>
            <el-tag v-if="item.materialName !== '不限'" size="small" effect="plain" color="#f8f9fa" style="border-color:#e4e7ed;color:#606266;">{{ item.materialName }}</el-tag>
          </div>
          <p class="card-desc" v-if="item.description">{{ truncate(item.description, 45) }}</p>
          <div class="card-size" v-if="item.minWidth">
            支持尺寸: 宽{{ item.minWidth }}-{{ item.maxWidth }}cm / 高{{ item.minHeight }}-{{ item.maxHeight }}cm
          </div>
          <div class="card-footer">
            <div class="card-price">
              <span class="price-symbol">¥</span><span class="price-value">{{ item.basePrice }}</span><span class="price-unit"> /平米</span>
            </div>
            <el-button type="primary" size="default" class="order-btn" @click.stop="openOrder(item)">立即定制</el-button>
          </div>
        </div>
      </div>
    </div>
    <el-empty v-if="!loading && displayList.length === 0" description="暂无符合条件的窗帘" />

    <!-- 产品详情弹窗 -->
    <el-dialog v-model="detailVisible" :title="detailData.name" width="680px">
      <div class="detail-layout">
        <div class="detail-img">
          <el-image v-if="detailData.image" :src="'/uploads/' + detailData.image" fit="contain" style="width: 100%; height: 300px; border-radius: 8px;" :preview-src-list="['/uploads/' + detailData.image]" />
          <div v-else class="detail-img-empty">暂无图片</div>
        </div>
        <div class="detail-info">
          <el-descriptions :column="1" border size="default">
            <el-descriptions-item label="分类">{{ detailData.categoryName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="面料">{{ detailData.materialName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="风格">{{ detailData.style || '-' }}</el-descriptions-item>
            <el-descriptions-item label="尺寸范围">
              宽 {{ detailData.minWidth }}-{{ detailData.maxWidth }} cm / 高 {{ detailData.minHeight }}-{{ detailData.maxHeight }} cm
            </el-descriptions-item>
            <el-descriptions-item label="基础价格"><span style="color: #e6393d; font-size: 18px; font-weight: 700;">¥{{ detailData.basePrice }}</span></el-descriptions-item>
          </el-descriptions>
          <p class="detail-desc" v-if="detailData.description">{{ detailData.description }}</p>
          <el-button type="primary" size="large" style="width: 100%; margin-top: 16px;" @click="openOrder(detailData); detailVisible = false">立即定制</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 下单弹窗 -->
    <el-dialog v-model="orderVisible" title="窗帘定制下单" width="600px" :close-on-click-modal="false" custom-class="order-dialog">
      <el-form ref="orderFormRef" :model="orderForm" :rules="orderRules" label-width="85px" class="order-form">
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="选择产品">
              <el-input :value="orderForm.productName" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="面料材质" prop="materialId">
              <el-select v-model="orderForm.materialId" placeholder="请选择面料" filterable style="width: 100%">
                <el-option v-for="m in materials" :key="m.id" :label="m.name" :value="m.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <div class="form-section-title">尺寸与数量</div>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="宽度(cm)" prop="width">
              <el-input-number v-model="orderForm.width" :min="1" :precision="1" style="width: 100%" controls-position="right" placeholder="输入宽度" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="高度(cm)" prop="height">
              <el-input-number v-model="orderForm.height" :min="1" :precision="1" style="width: 100%" controls-position="right" placeholder="输入高度" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="定制数量" prop="quantity">
              <el-input-number v-model="orderForm.quantity" :min="1" style="width: 100%" controls-position="right" placeholder="输入数量" />
            </el-form-item>
          </el-col>
        </el-row>

        <div class="form-section-title">联系人信息</div>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactName">
              <el-input v-model="orderForm.contactName" placeholder="姓名" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="orderForm.contactPhone" placeholder="手机号码" clearable />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="收货地址" prop="address">
          <el-input v-model="orderForm.address" placeholder="请输入详细的收货地址" clearable />
        </el-form-item>
        <el-form-item label="需求备注">
          <el-input v-model="orderForm.remark" type="textarea" :rows="3" placeholder="特殊工艺要求、发货时间等说明..." resize="none" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="orderVisible = false" size="large">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="submitOrder" size="large">立即提交订单</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 支付弹窗 -->
    <el-dialog v-model="payVisible" title="" width="460px" :close-on-click-modal="false" custom-class="pay-dialog" :show-close="false">
      <div class="pay-container">
        <!-- 支付头部 -->
        <div class="pay-header">
          <div class="pay-icon">
            <svg viewBox="0 0 48 48" width="48" height="48" fill="none">
              <circle cx="24" cy="24" r="24" fill="#52c41a"/>
              <path d="M24 8C15.16 8 8 15.16 8 24s7.16 16 16 16 16-7.16 16-16S32.84 8 24 8zm0 28c-6.62 0-12-5.38-12-12S17.38 12 24 12s12 5.38 12 12-5.38 12-12 12z" fill="#52c41a"/>
              <text x="24" y="30" text-anchor="middle" fill="white" font-size="20" font-weight="bold">¥</text>
            </svg>
          </div>
          <div class="pay-amount">
            <span class="pay-label">支付金额</span>
            <span class="pay-value">¥{{ pendingOrder?.totalPrice || '0.00' }}</span>
          </div>
        </div>

        <!-- 订单摘要 -->
        <div class="pay-summary">
          <div class="summary-row">
            <span>订单编号</span>
            <span>{{ pendingOrder?.orderNo || '-' }}</span>
          </div>
          <div class="summary-row">
            <span>商品名称</span>
            <span>{{ pendingOrder?.productName || '-' }}</span>
          </div>
          <div class="summary-row">
            <span>账户余额</span>
            <span :class="{ 'balance-warn': currentBalance < (pendingOrder?.totalPrice || 0) }">¥{{ currentBalance.toFixed(2) }}</span>
          </div>
        </div>

        <!-- 支付密码输入 -->
        <div class="pay-password-section">
          <p class="pay-pwd-label">请输入6位支付密码</p>
          <div class="password-input-wrap" @click="focusPayInput">
            <input
              ref="payPwdInputRef"
              v-model="payPassword"
              type="password"
              maxlength="6"
              class="pay-password-input"
              @input="onPayPasswordInput"
              autocomplete="off"
              inputmode="numeric"
              pattern="[0-9]*"
            />
            <div class="password-dots">
              <div v-for="i in 6" :key="i" class="dot-box" :class="{ filled: payPassword.length >= i }">
                <span v-if="payPassword.length >= i" class="dot"></span>
              </div>
            </div>
          </div>
          <p class="pay-tip" v-if="!userStore.hasPayPassword" style="color:#e6a23c;">
            您还未设置支付密码，请先到个人中心设置
          </p>
          <p class="pay-tip" v-else-if="currentBalance < (pendingOrder?.totalPrice || 0)" style="color:#f56c6c;">
            余额不足，请先充值
          </p>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="closePayDialog" size="large">取消支付</el-button>
          <el-button type="primary" :loading="paying" @click="confirmPay" size="large"
            :disabled="payPassword.length !== 6 || !userStore.hasPayPassword || currentBalance < (pendingOrder?.totalPrice || 0)">
            确认支付
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 支付结果弹窗 -->
    <el-dialog v-model="payResultVisible" title="" width="400px" :show-close="false" :close-on-click-modal="false">
      <div class="pay-result">
        <div class="result-icon success" v-if="paySuccess">
          <svg viewBox="0 0 52 52" width="64" height="64">
            <circle cx="26" cy="26" r="25" fill="none" stroke="#52c41a" stroke-width="2"/>
            <path fill="none" stroke="#52c41a" stroke-width="3" d="M14.1 27.2l7.1 7.2 16.7-16.8"/>
          </svg>
        </div>
        <div class="result-icon fail" v-else>
          <svg viewBox="0 0 52 52" width="64" height="64">
            <circle cx="26" cy="26" r="25" fill="none" stroke="#f56c6c" stroke-width="2"/>
            <path fill="none" stroke="#f56c6c" stroke-width="3" d="M17 17l18 18M35 17L17 35"/>
          </svg>
        </div>
        <h3 class="result-title">{{ paySuccess ? '支付成功' : '支付失败' }}</h3>
        <p class="result-desc">{{ payResultMsg }}</p>
        <el-button type="primary" @click="payResultVisible = false; paySuccess && $router.push('/orders')" size="large" style="width: 100%; margin-top: 16px;">
          {{ paySuccess ? '查看订单' : '知道了' }}
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAllProducts } from '@/api/product'
import { getAllCategories } from '@/api/category'
import { getAllMaterials } from '@/api/material'
import { addOrder, payOrder } from '@/api/order'
import { getBalance } from '@/api/user'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const allProducts = ref([])
const categories = ref([])
const materials = ref([])
const activeCategory = ref('')
const keyword = ref('')

const displayList = computed(() => {
  let list = allProducts.value.filter(p => p.status === 1)
  if (activeCategory.value) {
    list = list.filter(p => p.categoryId === activeCategory.value)
  }
  if (keyword.value.trim()) {
    const kw = keyword.value.trim().toLowerCase()
    list = list.filter(p => (p.name || '').toLowerCase().includes(kw))
  }
  return list.map(item => {
    const cat = categories.value.find(c => c.id === item.categoryId)
    const mat = materials.value.find(m => m.id === item.materialId)
    return {
      ...item,
      categoryName: cat ? cat.name : '未分类',
      materialName: mat ? mat.name : '不限'
    }
  })
})

const truncate = (str, len) => {
  if (!str) return ''
  return str.length > len ? str.substring(0, len) + '...' : str
}

const handleFilter = () => { /* computed auto-updates */ }

// 详情
const detailVisible = ref(false)
const detailData = ref({})
const openDetail = (item) => {
  detailData.value = { ...item }
  detailVisible.value = true
}

// 下单
const orderVisible = ref(false)
const orderFormRef = ref(null)
const submitting = ref(false)
const orderForm = ref({})

const orderRules = {
  width: [{ required: true, message: '请输入宽度', trigger: 'blur' }],
  height: [{ required: true, message: '请输入高度', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  address: [{ required: true, message: '请输入收货地址', trigger: 'blur' }]
}

const openOrder = (item) => {
  orderForm.value = {
    productId: item.id,
    productName: item.name,
    materialId: item.materialId || '',
    width: item.minWidth || 100,
    height: item.minHeight || 100,
    quantity: 1,
    totalPrice: item.basePrice || 0,
    contactName: userStore.userInfo.nickname || userStore.userInfo.username || '',
    contactPhone: userStore.userInfo.phone || '',
    address: '',
    remark: ''
  }
  orderVisible.value = true
}

const submitOrder = async () => {
  await orderFormRef.value.validate()
  submitting.value = true
  try {
    const data = { ...orderForm.value }
    const productName = data.productName
    delete data.productName
    const res = await addOrder(data)
    ElMessage.success('订单创建成功，正在跳转支付...')
    orderVisible.value = false
    // 打开支付弹窗
    const orderNo = res.data?.orderNo || res.message || ''
    pendingOrder.value = {
      ...data,
      productName,
      orderNo,
      id: res.data?.id
    }
    // 获取最新余额
    try {
      const balRes = await getBalance()
      currentBalance.value = Number(balRes.data) || 0
    } catch (e) { /* ignore */ }
    payPassword.value = ''
    payVisible.value = true
    focusPayInput()
  } finally {
    submitting.value = false
  }
}

// ========== 支付流程 ==========
const payVisible = ref(false)
const payResultVisible = ref(false)
const paySuccess = ref(false)
const payResultMsg = ref('')
const paying = ref(false)
const payPassword = ref('')
const payPwdInputRef = ref(null)
const pendingOrder = ref(null)
const currentBalance = ref(0)

const onPayPasswordInput = () => {
  // 只允许数字
  payPassword.value = payPassword.value.replace(/\D/g, '').slice(0, 6)
  if (payPassword.value.length === 6) {
    confirmPay()
  }
}

const focusPayInput = () => {
  nextTick(() => payPwdInputRef.value?.focus())
}

const closePayDialog = () => {
  payVisible.value = false
  pendingOrder.value = null
  payPassword.value = ''
}

const confirmPay = async () => {
  if (paying.value) return
  if (payPassword.value.length !== 6) return
  if (!pendingOrder.value) return
  paying.value = true
  try {
    await payOrder({ orderId: pendingOrder.value.id, payPassword: payPassword.value })
    payVisible.value = false
    paySuccess.value = true
    payResultMsg.value = `已成功支付 ¥${pendingOrder.value.totalPrice}，订单将尽快处理`
    payResultVisible.value = true
    // 刷新用户余额
    userStore.fetchUserInfo()
  } catch (err) {
    paySuccess.value = false
    payResultMsg.value = err.response?.data?.message || err.message || '支付失败，请重试'
    payResultVisible.value = true
    payVisible.value = false
  } finally {
    paying.value = false
    payPassword.value = ''
  }
}

onMounted(async () => {
  loading.value = true
  try {
    const [pRes, cRes, mRes] = await Promise.all([
      getAllProducts(),
      getAllCategories(),
      getAllMaterials()
    ])
    allProducts.value = pRes.data || []
    categories.value = (cRes.data || []).filter(c => c.status === 1)
    materials.value = (mRes.data || []).filter(m => m.status === 1)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.products-page { padding-bottom: 16px; }

/* ========== 筛选栏 ========== */
.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  background: #fff;
  border-radius: 12px;
  padding: 16px 20px;
  margin-bottom: 20px;
  border: 1px solid #ebeef5;
}
.filter-left { display: flex; align-items: center; gap: 8px; }
.filter-label { font-size: 14px; color: #606266; font-weight: 500; }

/* ========== 产品网格 ========== */
.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.product-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s;
  border: 1px solid #ebeef5;
  cursor: pointer;
}
.product-card:hover {
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.1);
  transform: translateY(-4px);
}
.card-img {
  position: relative;
  height: 200px;
  overflow: hidden;
  background: #f5f7fa;
}
.card-img .img { width: 100%; height: 100%; }
.img-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f0f7ff, #e8f0fe);
}
.card-body { padding: 16px; display: flex; flex-direction: column; flex: 1; justify-content: space-between; }
.card-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 6px; }
.card-title {
  font-size: 17px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.card-desc {
  font-size: 13px;
  color: #909399;
  margin: 0 0 10px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 39px;
}
.card-tags { display: flex; gap: 8px; margin-bottom: 12px; }
.card-size { font-size: 12px; color: #a8abb2; margin-bottom: 16px; background: #f4f4f5; padding: 4px 8px; border-radius: 4px; display: inline-block;}
.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: auto;
}
.price-symbol { font-size: 14px; color: #f56c6c; font-weight: bold; }
.price-value { font-size: 24px; font-weight: 700; color: #f56c6c; }
.price-unit { font-size: 12px; color: #909399; margin-left: 2px; }
.order-btn {
  border-radius: 8px;
  font-weight: 500;
  padding: 8px 16px;
  transition: all 0.3s;
}
.order-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

/* ========== 详情弹窗 ========== */
.detail-layout { display: flex; gap: 24px; }
.detail-img { flex: 0 0 280px; }
.detail-img-empty {
  width: 280px; height: 300px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
}
.detail-info { flex: 1; }
.detail-desc {
  margin-top: 16px;
  color: #666;
  line-height: 1.7;
  font-size: 14px;
}

/* ========== 下单弹窗 ========== */
.form-section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 1px dashed #ebeef5;
}
.order-form .el-form-item { margin-bottom: 20px; }
.dialog-footer { display: flex; justify-content: flex-end; gap: 12px; }

/* ========== 支付弹窗 ========== */
.pay-container { text-align: center; }
.pay-header {
  padding: 24px 0 20px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 20px;
}
.pay-icon { margin-bottom: 12px; }
.pay-label { display: block; color: #909399; font-size: 14px; margin-bottom: 4px; }
.pay-value { font-size: 36px; font-weight: 700; color: #303133; }
.pay-summary {
  background: #fafbfc;
  border-radius: 8px;
  padding: 16px 20px;
  margin-bottom: 24px;
  text-align: left;
}
.summary-row {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  font-size: 14px;
  color: #606266;
}
.summary-row span:first-child { color: #909399; }
.balance-warn { color: #f56c6c !important; font-weight: 600; }
.pay-password-section { padding: 0 20px; }
.pay-pwd-label { color: #606266; font-size: 14px; margin-bottom: 16px; }
.password-input-wrap {
  position: relative;
  width: fit-content;
  margin: 0 auto 12px;
}
.password-dots {
  display: flex;
  justify-content: center;
  gap: 8px;
  cursor: pointer;
}
.dot-box {
  width: 48px;
  height: 48px;
  border: 2px solid #dcdfe6;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  transition: border-color 0.2s;
}
.dot-box.filled { border-color: #409eff; }
.dot {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: #303133;
}
.pay-password-input {
  position: absolute;
  inset: 0;
  opacity: 0;
  width: 100%;
  height: 100%;
  cursor: text;
}
.pay-tip { font-size: 12px; margin-top: 8px; }

/* ========== 支付结果 ========== */
.pay-result { text-align: center; padding: 20px 0; }
.result-icon { margin-bottom: 16px; }
.result-title { font-size: 20px; font-weight: 600; color: #303133; margin: 0 0 8px; }
.result-desc { font-size: 14px; color: #909399; margin: 0; }

@media (max-width: 1024px) {
  .product-grid { grid-template-columns: repeat(3, 1fr); }
}
@media (max-width: 640px) {
  .product-grid { grid-template-columns: repeat(2, 1fr); }
  .detail-layout { flex-direction: column; }
  .detail-img { flex: none; }
}
</style>

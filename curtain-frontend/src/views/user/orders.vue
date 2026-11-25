<template>
  <div class="orders-page">
    <div class="page-header">
      <h2 class="page-title">我的订单</h2>
      <el-button type="primary" round @click="$router.push('/products')">
        <el-icon class="el-icon--left"><Plus /></el-icon>去定制窗帘
      </el-button>
    </div>

    <!-- 状态筛选 -->
    <div class="status-tabs">
      <el-radio-group v-model="activeStatus" @change="loadData">
        <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="0">待支付</el-radio-button>
          <el-radio-button label="1">待确认</el-radio-button>
          <el-radio-button label="2">已确认</el-radio-button>
          <el-radio-button label="3">生产中</el-radio-button>
          <el-radio-button label="4">已完成</el-radio-button>
          <el-radio-button label="5">已取消</el-radio-button>
          <el-radio-button label="6">已拒绝</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 订单列表 -->
    <div class="order-list" v-loading="loading">
      <div v-for="order in tableData" :key="order.id" class="order-card">
        <div class="order-header">
          <span class="order-no">订单号: {{ order.orderNo }}</span>
          <el-tag :type="statusTagType(order.status)" size="small">{{ statusText(order.status) }}</el-tag>
        </div>
        <div class="order-body">
          <div class="order-product">
            <div class="product-thumb">
              <el-icon :size="28" color="#2d8cf0"><Goods /></el-icon>
            </div>
            <div class="product-detail">
              <h4 class="product-name">{{ order.productName || '窗帘产品' }}</h4>
              <p class="product-spec">
                面料: {{ order.materialName || '-' }} · 尺寸: {{ order.width }} × {{ order.height }} cm · 数量: {{ order.quantity }}
              </p>
            </div>
            <div class="order-price">
              <span class="price-label">总价</span>
              <span class="price-amount">¥{{ order.totalPrice }}</span>
            </div>
          </div>
        </div>
        <div class="order-footer">
          <span class="order-time">{{ formatDate(order.createTime) }}</span>
          <div class="order-actions">
            <el-button size="small" @click="viewOrder(order)">查看详情</el-button>
            <el-button v-if="order.status === 0" size="small" type="primary" @click="openPay(order)">立即支付</el-button>
            <el-button v-if="order.status === 0 || order.status === 1" size="small" type="danger" plain @click="cancelOrder(order)">取消订单</el-button>
          </div>
        </div>
      </div>
      <el-empty v-if="!loading && tableData.length === 0" description="暂无订单记录">
        <el-button type="primary" @click="$router.push('/products')">去选购窗帘</el-button>
      </el-empty>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20]"
        layout="total, prev, pager, next"
        @current-change="loadData"
      />
    </div>

    <!-- 订单详情 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ detailData.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(detailData.status)" size="small">{{ statusText(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="产品名称">{{ detailData.productName }}</el-descriptions-item>
        <el-descriptions-item label="面料材质">{{ detailData.materialName }}</el-descriptions-item>
        <el-descriptions-item label="尺寸">{{ detailData.width }} × {{ detailData.height }} cm</el-descriptions-item>
        <el-descriptions-item label="数量">{{ detailData.quantity }}</el-descriptions-item>
        <el-descriptions-item label="总价"><span style="color: #e6393d; font-weight: 600;">¥{{ detailData.totalPrice }}</span></el-descriptions-item>
        <el-descriptions-item label="支付状态">{{ paymentStatusText(detailData.paymentStatus) }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ formatDate(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ detailData.contactName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detailData.contactPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ detailData.address || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog v-model="payVisible" title="订单支付" width="420px" :close-on-click-modal="false">
      <div class="pay-box">
        <div class="pay-box-amount">¥{{ currentOrder.totalPrice || '0.00' }}</div>
        <div class="pay-box-meta">订单号：{{ currentOrder.orderNo || '-' }}</div>
        <div class="pay-box-meta">当前余额：¥{{ Number(userStore.balance || 0).toFixed(2) }}</div>
        <el-input v-model="payPassword" type="password" maxlength="6" show-password placeholder="请输入6位支付密码" style="margin-top: 16px;" />
      </div>
      <template #footer>
        <el-button @click="payVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPay">确认支付</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyOrders, cancelOrder as cancelOrderApi, payOrder } from '@/api/order'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const activeStatus = ref('')
const queryParams = ref({ pageNum: 1, pageSize: 10 })

const statusText = (s) => ['待支付', '待确认', '已确认', '生产中', '已完成', '已取消', '已拒绝'][s] || '未知'
const statusTagType = (s) => ['warning', 'primary', 'success', '', 'success', 'info', 'danger'][s] || 'info'
const paymentStatusText = (s) => ['未支付', '已支付', '已退款'][s] || '未知'

const formatDate = (dt) => {
  if (!dt) return ''
  return dt.replace('T', ' ').substring(0, 16)
}

const loadData = async () => {
  loading.value = true
  try {
    const params = { ...queryParams.value }
    if (activeStatus.value !== '') params.status = activeStatus.value
    const res = await getMyOrders(params)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const detailVisible = ref(false)
const detailData = ref({})
const viewOrder = (order) => {
  detailData.value = { ...order }
  detailVisible.value = true
}

const payVisible = ref(false)
const currentOrder = ref({})
const payPassword = ref('')

const openPay = (order) => {
  currentOrder.value = { ...order }
  payPassword.value = ''
  payVisible.value = true
}

const submitPay = async () => {
  if (!/^\d{6}$/.test(payPassword.value)) {
    ElMessage.error('请输入6位支付密码')
    return
  }
  if (!userStore.hasPayPassword) {
    ElMessage.error('请先到个人中心设置支付密码')
    return
  }
  if (Number(userStore.balance || 0) < Number(currentOrder.value.totalPrice || 0)) {
    ElMessage.error('余额不足，请先充值')
    return
  }
  await payOrder({ orderId: currentOrder.value.id, payPassword: payPassword.value })
  await userStore.fetchUserInfo()
  payVisible.value = false
  ElMessage.success('支付成功')
  loadData()
}

const cancelOrder = (order) => {
  ElMessageBox.confirm('确定要取消订单 "' + order.orderNo + '" 吗？', '取消订单', { type: 'warning' }).then(async () => {
    await cancelOrderApi({ orderId: order.id })
    await userStore.fetchUserInfo()
    ElMessage.success('订单已取消，余额已同步处理')
    loadData()
  }).catch(() => {})
}

onMounted(() => loadData())
</script>

<style scoped>
.orders-page { padding-bottom: 16px; }

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}
.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #1d2b3a;
  margin: 0;
}

.status-tabs {
  margin-bottom: 20px;
}

/* ========== 订单卡片 ========== */
.order-list { display: flex; flex-direction: column; gap: 14px; }
.order-card {
  background: #fff;
  border-radius: 12px;
  border: 1px solid #ebeef5;
  overflow: hidden;
  transition: all 0.2s;
}
.order-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
}
.order-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px;
  background: #fafbfc;
  border-bottom: 1px solid #f0f0f0;
}
.order-no { font-size: 14px; color: #606266; font-weight: 500; }
.order-body { padding: 16px 20px; }
.order-product {
  display: flex;
  align-items: center;
  gap: 16px;
}
.product-thumb {
  width: 56px;
  height: 56px;
  border-radius: 10px;
  background: #f0f7ff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.product-detail { flex: 1; }
.product-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 4px;
}
.product-spec { font-size: 13px; color: #909399; margin: 0; }
.order-price { text-align: right; flex-shrink: 0; }
.price-label { display: block; font-size: 12px; color: #909399; }
.price-amount { font-size: 20px; font-weight: 700; color: #e6393d; }
.order-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 20px;
  border-top: 1px solid #f0f0f0;
}
.order-time { font-size: 13px; color: #b0b0b0; }
.order-actions { display: flex; gap: 8px; }

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
.pay-box {
  text-align: center;
}
.pay-box-amount {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
}
.pay-box-meta {
  margin-top: 8px;
  color: #909399;
  font-size: 13px;
}

@media (max-width: 640px) {
  .order-product { flex-direction: column; align-items: flex-start; }
  .order-price { text-align: left; }
}
</style>

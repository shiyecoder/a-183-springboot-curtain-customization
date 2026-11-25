<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="订单号">
          <el-input v-model="queryParams.orderNo" placeholder="请输入订单号" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="客户名称">
          <el-input v-model="queryParams.customerName" placeholder="请输入客户名称" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 140px">
            <el-option label="待支付" :value="0" />
            <el-option label="已支付待确认" :value="1" />
            <el-option label="已确认" :value="2" />
            <el-option label="生产中" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="5" />
            <el-option label="已拒绝" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" @click="handleAdd">新增订单</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="60" align="center" />
      <el-table-column prop="orderNo" label="订单号" min-width="180" />
      <el-table-column prop="username" label="客户" min-width="100" />
      <el-table-column prop="productName" label="产品名称" min-width="140" />
      <el-table-column prop="materialName" label="面料材质" min-width="100" />
      <el-table-column label="尺寸(cm)" min-width="120">
        <template #default="{ row }">{{ row.width }} × {{ row.height }}</template>
      </el-table-column>
      <el-table-column prop="quantity" label="数量" width="70" align="center" />
      <el-table-column label="总价" min-width="100" align="right">
        <template #default="{ row }">¥{{ row.totalPrice }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="支付" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.paymentStatus === 2 ? 'info' : row.paymentStatus === 1 ? 'success' : 'warning'" size="small">
            {{ paymentStatusText(row.paymentStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" min-width="160">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="260" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="info" link size="small" @click="handleView(row)">查看</el-button>
          <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="row.status === 1" type="success" link size="small" @click="handleChangeStatus(row, 2)">确认接单</el-button>
          <el-button v-if="row.status === 1" type="danger" link size="small" @click="handleChangeStatus(row, 6)">拒绝</el-button>
          <el-button v-if="row.status === 2" type="warning" link size="small" @click="handleChangeStatus(row, 3)">生产</el-button>
          <el-button v-if="row.status === 3" type="success" link size="small" @click="handleChangeStatus(row, 4)">完成</el-button>
          <el-button v-if="row.status === 0 || row.status === 1 || row.status === 2" type="info" link size="small" @click="handleChangeStatus(row, 5)">取消</el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadData" @current-change="loadData" />
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="620px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="选择产品" prop="productId">
          <el-select v-model="form.productId" placeholder="请选择产品" filterable style="width: 100%">
            <el-option v-for="p in productOptions" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="面料材质" prop="materialId">
          <el-select v-model="form.materialId" placeholder="请选择面料" filterable style="width: 100%">
            <el-option v-for="m in materialOptions" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="8"><el-form-item label="宽度(cm)" prop="width"><el-input-number v-model="form.width" :min="1" :precision="1" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="高度(cm)" prop="height"><el-input-number v-model="form.height" :min="1" :precision="1" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="数量" prop="quantity"><el-input-number v-model="form.quantity" :min="1" style="width: 100%" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="总价">
          <el-input-number v-model="form.totalPrice" :min="0" :precision="2" style="width: 200px" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contactName" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="收货地址">
          <el-input v-model="form.address" placeholder="请输入收货地址" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ detailData.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="客户">{{ detailData.username }}</el-descriptions-item>
        <el-descriptions-item label="产品名称">{{ detailData.productName }}</el-descriptions-item>
        <el-descriptions-item label="面料材质">{{ detailData.materialName }}</el-descriptions-item>
        <el-descriptions-item label="尺寸">{{ detailData.width }} × {{ detailData.height }} cm</el-descriptions-item>
        <el-descriptions-item label="数量">{{ detailData.quantity }}</el-descriptions-item>
        <el-descriptions-item label="总价">¥{{ detailData.totalPrice }}</el-descriptions-item>
        <el-descriptions-item label="支付状态">{{ paymentStatusText(detailData.paymentStatus) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusText(detailData.status) }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ detailData.contactName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detailData.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ detailData.address }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, getMyOrders, addOrder, updateOrder, deleteOrder, updateOrderStatus } from '@/api/order'
import { getAllProducts } from '@/api/product'
import { getAllMaterials } from '@/api/material'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const productOptions = ref([])
const materialOptions = ref([])
const queryParams = ref({ pageNum: 1, pageSize: 10, orderNo: '', customerName: '', status: '' })

const statusText = (s) => ['待支付', '已支付待确认', '已确认', '生产中', '已完成', '已取消', '已拒绝'][s] || '未知'
const statusTagType = (s) => ['warning', 'primary', 'success', '', 'success', 'info', 'danger'][s] || 'info'
const paymentStatusText = (s) => ['未支付', '已支付', '已退款'][s] || '未知'

const loadData = async () => {
  loading.value = true
  try {
    const apiFn = userStore.isAdmin ? getOrderList : getMyOrders
    const res = await apiFn(queryParams.value)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { queryParams.value.pageNum = 1; loadData() }
const resetQuery = () => { queryParams.value = { pageNum: 1, pageSize: 10, orderNo: '', customerName: '', status: '' }; loadData() }

const loadOptions = async () => {
  const [pRes, mRes] = await Promise.all([
    getAllProducts(),
    getAllMaterials()
  ])
  productOptions.value = pRes.data || []
  materialOptions.value = mRes.data || []
}

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = ref({})

const rules = {
  productId: [{ required: true, message: '请选择产品', trigger: 'change' }],
  width: [{ required: true, message: '请输入宽度', trigger: 'blur' }],
  height: [{ required: true, message: '请输入高度', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
}

const handleAdd = () => {
  dialogTitle.value = '新增订单'
  form.value = { productId: '', materialId: '', width: 100, height: 100, quantity: 1, totalPrice: 0, contactName: '', contactPhone: '', address: '', remark: '' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑订单'
  form.value = { ...row }
  dialogVisible.value = true
}

// 查看订单详情
const detailVisible = ref(false)
const detailData = ref({})
const handleView = (row) => {
  detailData.value = { ...row }
  detailVisible.value = true
}

const submitForm = async () => {
  await formRef.value.validate()
  if (form.value.id) {
    await updateOrder(form.value)
    ElMessage.success('修改成功')
  } else {
    await addOrder(form.value)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleChangeStatus = (row, status) => {
  const text = statusText(status)
  ElMessageBox.confirm('确定将订单 ' + row.orderNo + ' 标记为"' + text + '"吗？', '提示', { type: 'warning' }).then(async () => {
    await updateOrderStatus({ id: row.id, status })
    ElMessage.success('操作成功')
    loadData()
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除订单 "' + row.orderNo + '" 吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteOrder(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => { loadData(); loadOptions() })
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-bar { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 16px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>

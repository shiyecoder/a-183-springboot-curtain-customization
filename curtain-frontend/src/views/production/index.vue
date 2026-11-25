<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="任务编号">
          <el-input v-model="queryParams.taskNo" placeholder="请输入任务编号" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="任务状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 140px">
            <el-option label="待生产" :value="0" />
            <el-option label="生产中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已暂停" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="queryParams.assignedTo" placeholder="请输入负责人" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" @click="handleAdd">新增任务</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="60" align="center" />
      <el-table-column prop="taskNo" label="任务编号" min-width="180" />
      <el-table-column prop="orderNo" label="关联订单号" min-width="180" />
      <el-table-column prop="assignedTo" label="负责人" min-width="100" />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="prodStatusType(row.status)" size="small">{{ prodStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="质检状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="qualityType(row.qualityStatus)" size="small">{{ qualityText(row.qualityStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="开始时间" min-width="160">
        <template #default="{ row }">{{ $formatTime(row.startTime) }}</template>
      </el-table-column>
      <el-table-column label="结束时间" min-width="160">
        <template #default="{ row }">{{ $formatTime(row.endTime) }}</template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
      <el-table-column label="操作" width="140" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadData" @current-change="loadData" />
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="关联订单" prop="orderId">
          <el-select v-model="form.orderId" placeholder="请选择关联订单" filterable style="width: 100%">
            <el-option v-for="o in orderOptions" :key="o.id" :label="o.orderNo" :value="o.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="form.assignedTo" placeholder="请输入负责人姓名" />
        </el-form-item>
        <el-form-item label="任务状态">
          <el-select v-model="form.status" style="width: 200px">
            <el-option label="待生产" :value="0" />
            <el-option label="生产中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已暂停" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="质检状态">
          <el-select v-model="form.qualityStatus" style="width: 200px">
            <el-option label="未检" :value="0" />
            <el-option label="合格" :value="1" />
            <el-option label="不合格" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProductionList, addProduction, updateProduction, deleteProduction } from '@/api/production'
import { getOrderList } from '@/api/order'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const orderOptions = ref([])
const queryParams = ref({ pageNum: 1, pageSize: 10, taskNo: '', status: '', assignedTo: '' })

const prodStatusText = (s) => ['待生产', '生产中', '已完成', '已暂停'][s] || '未知'
const prodStatusType = (s) => ['info', '', 'success', 'warning'][s] || 'info'
const qualityText = (s) => ['未检', '合格', '不合格'][s] || '未知'
const qualityType = (s) => ['info', 'success', 'danger'][s] || 'info'

const loadData = async () => {
  loading.value = true
  try {
    const res = await getProductionList(queryParams.value)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { queryParams.value.pageNum = 1; loadData() }
const resetQuery = () => { queryParams.value = { pageNum: 1, pageSize: 10, taskNo: '', status: '', assignedTo: '' }; loadData() }

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = ref({})

const rules = {
  orderId: [{ required: true, message: '请选择关联订单', trigger: 'change' }]
}

const loadOrderOptions = async () => {
  try {
    const res = await getOrderList({ pageNum: 1, pageSize: 200 })
    orderOptions.value = res.data.list || []
  } catch (e) { /* ignore */ }
}

const handleAdd = () => {
  dialogTitle.value = '新增生产任务'
  form.value = { orderId: '', assignedTo: '', status: 0, qualityStatus: 0, startTime: '', endTime: '', remark: '' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑生产任务'
  form.value = { ...row }
  dialogVisible.value = true
}

const submitForm = async () => {
  await formRef.value.validate()
  if (form.value.id) {
    await updateProduction(form.value)
    ElMessage.success('修改成功')
  } else {
    await addProduction(form.value)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除任务 "' + row.taskNo + '" 吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteProduction(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => { loadData(); loadOrderOptions() })
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-bar { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 16px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>

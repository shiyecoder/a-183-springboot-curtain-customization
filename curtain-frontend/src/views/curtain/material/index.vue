<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="材质名称">
          <el-input v-model="queryParams.name" placeholder="请输入材质名称" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="质地">
          <el-input v-model="queryParams.texture" placeholder="请输入质地" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" @click="handleAdd">新增材质</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="60" align="center" />
      <el-table-column prop="name" label="材质名称" min-width="120" />
      <el-table-column prop="color" label="颜色" min-width="80" />
      <el-table-column prop="texture" label="质地" min-width="100" />
      <el-table-column label="单价(元/米)" min-width="110" align="right">
        <template #default="{ row }">¥{{ row.pricePerMeter }}</template>
      </el-table-column>
      <el-table-column prop="stockQuantity" label="库存量" min-width="80" align="center" />
      <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column label="状态" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" min-width="160">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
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
        <el-form-item label="材质名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入材质名称" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-input v-model="form.color" placeholder="如: 米白色、浅灰色" />
        </el-form-item>
        <el-form-item label="质地">
          <el-input v-model="form.texture" placeholder="如: 棉、丝绸、涤纶" />
        </el-form-item>
        <el-form-item label="单价(元/米)" prop="pricePerMeter">
          <el-input-number v-model="form.pricePerMeter" :min="0" :precision="2" :step="5" style="width: 200px" />
        </el-form-item>
        <el-form-item label="库存量">
          <el-input-number v-model="form.stockQuantity" :min="0" style="width: 200px" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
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
import { getMaterialList, addMaterial, updateMaterial, deleteMaterial } from '@/api/material'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = ref({ pageNum: 1, pageSize: 10, name: '', texture: '', status: '' })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMaterialList(queryParams.value)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { queryParams.value.pageNum = 1; loadData() }
const resetQuery = () => { queryParams.value = { pageNum: 1, pageSize: 10, name: '', texture: '', status: '' }; loadData() }

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = ref({})

const rules = {
  name: [{ required: true, message: '请输入材质名称', trigger: 'blur' }],
  pricePerMeter: [{ required: true, message: '请输入单价', trigger: 'blur' }]
}

const handleAdd = () => {
  dialogTitle.value = '新增材质'
  form.value = { name: '', color: '', texture: '', pricePerMeter: 0, stockQuantity: 0, description: '', status: 1 }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑材质'
  const { image, ...rest } = row
  form.value = { ...rest }
  dialogVisible.value = true
}

const submitForm = async () => {
  await formRef.value.validate()
  const payload = { ...form.value }
  delete payload.image
  if (form.value.id) {
    await updateMaterial(payload)
    ElMessage.success('修改成功')
  } else {
    await addMaterial(payload)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除材质 "' + row.name + '" 吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteMaterial(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-bar { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 16px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>

<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="产品名称">
          <el-input v-model="queryParams.name" placeholder="请输入产品名称" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryParams.categoryId" placeholder="全部" clearable style="width: 150px">
            <el-option v-for="c in categoryOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" @click="handleAdd">新增产品</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="60" align="center" />
      <el-table-column label="产品图片" width="90" align="center">
        <template #default="{ row }">
          <el-image v-if="row.image" :src="'/uploads/' + row.image" style="width: 50px; height: 50px" fit="cover" :preview-src-list="['/uploads/' + row.image]" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="产品名称" min-width="150" />
      <el-table-column prop="categoryName" label="所属分类" min-width="100" />
      <el-table-column prop="materialName" label="面料材质" min-width="100" />
      <el-table-column label="基础价格" min-width="100" align="right">
        <template #default="{ row }">¥{{ row.basePrice }}</template>
      </el-table-column>
      <el-table-column prop="style" label="风格" min-width="100" />
      <el-table-column label="尺寸范围(cm)" min-width="160">
        <template #default="{ row }">
          宽 {{ row.minWidth }}-{{ row.maxWidth }} / 高 {{ row.minHeight }}-{{ row.maxHeight }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '上架' : '下架' }}</el-tag>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="620px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="产品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入产品名称" />
        </el-form-item>
        <el-form-item label="所属分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categoryOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="面料材质" prop="materialId">
          <el-select v-model="form.materialId" placeholder="请选择面料" style="width: 100%">
            <el-option v-for="m in materialOptions" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="产品图片">
          <ImageUpload v-model="form.image" />
        </el-form-item>
        <el-form-item label="基础价格" prop="basePrice">
          <el-input-number v-model="form.basePrice" :min="0" :precision="2" :step="10" style="width: 200px" />
        </el-form-item>
        <el-form-item label="风格">
          <el-input v-model="form.style" placeholder="如: 罗马帘、卷帘、百叶帘" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="最小宽度(cm)"><el-input-number v-model="form.minWidth" :min="0" :precision="1" style="width: 100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最大宽度(cm)"><el-input-number v-model="form.maxWidth" :min="0" :precision="1" style="width: 100%" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="最小高度(cm)"><el-input-number v-model="form.minHeight" :min="0" :precision="1" style="width: 100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最大高度(cm)"><el-input-number v-model="form.maxHeight" :min="0" :precision="1" style="width: 100%" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="产品描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入产品描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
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
import { getProductList, addProduct, updateProduct, deleteProduct } from '@/api/product'
import { getAllCategories } from '@/api/category'
import { getAllMaterials } from '@/api/material'
import ImageUpload from '@/components/ImageUpload.vue'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const categoryOptions = ref([])
const materialOptions = ref([])
const queryParams = ref({ pageNum: 1, pageSize: 10, name: '', categoryId: '', status: '' })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getProductList(queryParams.value)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { queryParams.value.pageNum = 1; loadData() }
const resetQuery = () => { queryParams.value = { pageNum: 1, pageSize: 10, name: '', categoryId: '', status: '' }; loadData() }

const loadOptions = async () => {
  const [catRes, matRes] = await Promise.all([
    getAllCategories(),
    getAllMaterials()
  ])
  categoryOptions.value = catRes.data || []
  materialOptions.value = matRes.data || []
}

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = ref({})

const rules = {
  name: [{ required: true, message: '请输入产品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  basePrice: [{ required: true, message: '请输入基础价格', trigger: 'blur' }]
}

const handleAdd = () => {
  dialogTitle.value = '新增产品'
  form.value = { name: '', categoryId: '', materialId: '', image: '', basePrice: 0, style: '', description: '', minWidth: 50, maxWidth: 500, minHeight: 50, maxHeight: 400, status: 1 }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑产品'
  form.value = { ...row }
  dialogVisible.value = true
}

const submitForm = async () => {
  await formRef.value.validate()
  if (form.value.id) {
    await updateProduct(form.value)
    ElMessage.success('修改成功')
  } else {
    await addProduct(form.value)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除产品 "' + row.name + '" 吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteProduct(row.id)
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

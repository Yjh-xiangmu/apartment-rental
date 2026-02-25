<template>
  <div class="page-box">
    <div class="toolbar">
      <h3>地区信息管理</h3>
      <el-button type="primary" @click="dialogVisible = true">添加地区</el-button>
    </div>
    <el-table :data="list" border stripe style="margin-top: 15px">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="地区名称" />
      <el-table-column prop="code" label="行政代码" />
      <el-table-column label="操作" width="120">
        <template #default="{row}">
          <el-button type="danger" link size="small" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="添加地区" width="400px">
      <el-form :model="form">
        <el-form-item label="地区名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="行政代码"><el-input v-model="form.code" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAdd">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const dialogVisible = ref(false)
const form = reactive({ name: '', code: '' })

const fetchData = async () => {
  const res = await axios.get('/api/region/list')
  if (res.data.code === 200) list.value = res.data.data
}

const handleAdd = async () => {
  if(!form.name) return
  await axios.post('/api/region/add', form)
  ElMessage.success('添加成功')
  dialogVisible.value = false
  fetchData()
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除？').then(async () => {
    await axios.post(`/api/region/delete?id=${id}`)
    ElMessage.success('删除成功')
    fetchData()
  })
}

onMounted(fetchData)
</script>
<style scoped>.page-box { background: white; padding: 20px; border-radius: 8px; } .toolbar { display: flex; justify-content: space-between; align-items: center; }</style>
<template>
  <div class="page-box">
    <div class="toolbar">
      <h3>系统公告管理</h3>
      <el-button type="primary" @click="dialogVisible = true">
        <el-icon><Plus /></el-icon> 发布新公告
      </el-button>
    </div>

    <el-table :data="list" border stripe style="margin-top: 20px">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="公告标题" />
      <el-table-column prop="createTime" label="发布时间" width="200" />
      <el-table-column label="操作" width="120">
        <template #default="{row}">
          <el-button type="danger" size="small" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="发布新公告" width="500px">
      <el-form :model="form">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="5" placeholder="请输入公告详情..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePublish">立即发布</el-button>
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
const form = reactive({ title: '', content: '' })

const fetchData = async () => {
  const res = await axios.get('/api/notice/list')
  if (res.data.code === 200) list.value = res.data.data
}

const handlePublish = async () => {
  if (!form.title || !form.content) return ElMessage.warning('请填写完整')
  await axios.post('/api/notice/add', form)
  ElMessage.success('发布成功')
  dialogVisible.value = false
  form.title = ''
  form.content = ''
  fetchData()
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该公告？').then(async () => {
    await axios.post(`/api/notice/delete?id=${id}`)
    ElMessage.success('已删除')
    fetchData()
  })
}

onMounted(fetchData)
</script>

<style scoped>
.page-box { background: white; padding: 20px; border-radius: 8px; }
.toolbar { display: flex; justify-content: space-between; align-items: center; }
</style>
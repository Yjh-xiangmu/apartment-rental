<template>
  <div class="page-box">
    <div class="toolbar">
      <h3>用户与房东管理</h3>
      <el-radio-group v-model="filterRole" @change="fetchData" size="small">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="USER">租客</el-radio-button>
        <el-radio-button label="LANDLORD">房东</el-radio-button>
      </el-radio-group>
    </div>

    <el-table :data="tableData" border stripe style="margin-top: 15px;">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="realName" label="真实姓名" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="role" label="身份" width="100">
        <template #default="{row}">
          <el-tag :type="row.role === 'LANDLORD' ? 'warning' : 'success'">
            {{ row.role === 'LANDLORD' ? '房东' : '租客' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{row}">
          <el-tag :type="row.status === 1 ? 'danger' : 'info'">
            {{ row.status === 1 ? '已封禁' : '正常' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{row}">
          <el-button v-if="row.status === 0" type="danger" size="small" @click="handleStatus(row.id, 1)">封禁</el-button>
          <el-button v-else type="success" size="small" @click="handleStatus(row.id, 0)">解封</el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])
const filterRole = ref('')

const fetchData = async () => {
  const res = await axios.get('/api/user/list')
  if (res.data.code === 200) {
    let list = res.data.data
    // 1. 过滤掉管理员自己 (不显示ADMIN)
    list = list.filter(u => u.role !== 'ADMIN')

    // 2. 根据上方单选框过滤角色
    if (filterRole.value) {
      list = list.filter(u => u.role === filterRole.value)
    }
    tableData.value = list
  }
}

const handleStatus = async (id, status) => {
  await axios.post(`/api/user/status?id=${id}&status=${status}`)
  ElMessage.success('状态更新成功')
  fetchData()
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除此用户？').then(async () => {
    await axios.post(`/api/user/delete?id=${id}`)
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
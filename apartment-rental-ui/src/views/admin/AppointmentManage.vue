<template>
  <div class="page-box">
    <h3>全平台预约看房记录 (监管)</h3>
    <el-table :data="list" border stripe style="margin-top: 15px">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="userId" label="租客ID" width="80" />
      <el-table-column prop="landlordId" label="房东ID" width="80" />
      <el-table-column prop="houseId" label="房源ID" width="80" />
      <el-table-column prop="appointTime" label="预约时间" width="180" />
      <el-table-column prop="message" label="留言备注" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{row}">
          <el-tag :type="getStatusType(row.status)">
            {{ ['待确认', '已同意', '已拒绝'][row.status] || '未知' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" />
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const list = ref([])

const fetchData = async () => {
  // 调用刚才后端新加的接口
  const res = await axios.get('/api/appointment/admin/list')
  if (res.data.code === 200) list.value = res.data.data
}

const getStatusType = (s) => (s===0?'warning':s===1?'success':'danger')

onMounted(fetchData)
</script>
<style scoped>.page-box { background: white; padding: 20px; border-radius: 8px; }</style>
<template>
  <div class="page-box">
    <h3>房屋收藏数据分析</h3>
    <el-alert title="此处展示用户的收藏行为，可用于分析热门房源" type="info" show-icon style="margin-bottom: 20px" />

    <el-table :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="userId" label="用户ID" width="100" />
      <el-table-column prop="houseId" label="房源ID" width="100" />
      <el-table-column prop="createTime" label="收藏时间" />
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const list = ref([])

const fetchData = async () => {
  const res = await axios.get('/api/favorite/admin/list')
  if (res.data.code === 200) list.value = res.data.data
}

onMounted(fetchData)
</script>
<style scoped>.page-box { background: white; padding: 20px; border-radius: 8px; }</style>
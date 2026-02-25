<template>
  <div class="notice-page">
    <div class="banner">
      <h1>系统公告</h1>
      <p>了解平台最新动态与通知</p>
    </div>

    <div class="container">
      <el-timeline>
        <el-timeline-item
            v-for="(item, index) in list"
            :key="index"
            :timestamp="item.createTime"
            placement="top"
            type="primary"
            size="large"
        >
          <el-card class="notice-card">
            <h3>{{ item.title }}</h3>
            <p class="content">{{ item.content }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-if="list.length === 0" description="暂无公告" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const list = ref([])

onMounted(async () => {
  const res = await axios.get('/api/notice/list')
  if (res.data.code === 200) {
    list.value = res.data.data
  }
})
</script>

<style scoped>
.banner { background: #9caf88; color: white; padding: 40px 0; text-align: center; margin-bottom: 40px; }
.banner h1 { margin: 0; font-size: 32px; }
.banner p { opacity: 0.9; margin-top: 10px; }
.container { max-width: 800px; margin: 0 auto; padding: 0 20px 40px; }
.notice-card h3 { margin-top: 0; color: #333; }
.content { color: #666; line-height: 1.6; white-space: pre-wrap; }
</style>
<template>
  <div class="dashboard-page">
    <el-row :gutter="20">
      <el-col :span="6" v-for="(item, i) in stats" :key="i">
        <div class="stat-card" :class="item.color">
          <div class="icon-wrapper"><el-icon><component :is="item.icon" /></el-icon></div>
          <div class="text-area">
            <div class="label">{{ item.label }}</div>
            <div class="num">{{ item.value }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="16">
        <div class="chart-panel">
          <h3><el-icon><TrendCharts /></el-icon> 平台流量趋势 (近7天)</h3>
          <div class="css-chart">
            <div class="bar-group" v-for="n in 7" :key="n">
              <div class="bar" :style="{ height: Math.random() * 80 + 20 + '%' }"></div>
              <span class="date">{{ n }}号</span>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-panel">
          <h3>房源分布</h3>
          <div class="progress-list">
            <div class="p-item">
              <span>整租</span>
              <el-progress :percentage="70" color="#67C23A" />
            </div>
            <div class="p-item">
              <span>合租</span>
              <el-progress :percentage="30" color="#E6A23C" />
            </div>
            <div class="p-item">
              <span>已出租率</span>
              <el-progress :percentage="45" />
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const stats = ref([
  { label: '总用户数', value: 0, icon: 'User', color: 'blue' },
  { label: '房源总数', value: 0, icon: 'House', color: 'green' },
  { label: '成交订单', value: 0, icon: 'Tickets', color: 'orange' },
  { label: '系统公告', value: 0, icon: 'Bell', color: 'purple' }
])

onMounted(async () => {
  // 并行请求数据
  const [users, houses, orders, notices] = await Promise.all([
    axios.get('/api/user/list'),
    axios.get('/api/house/admin/list'),
    axios.get('/api/orders/admin/list'),
    axios.get('/api/notice/list')
  ])

  if(users.data.code === 200) stats.value[0].value = users.data.data.length
  if(houses.data.code === 200) stats.value[1].value = houses.data.data.length
  if(orders.data.code === 200) stats.value[2].value = orders.data.data.length
  if(notices.data.code === 200) stats.value[3].value = notices.data.data.length
})
</script>

<style scoped>
.stat-card { background: white; padding: 20px; border-radius: 8px; display: flex; align-items: center; box-shadow: 0 2px 10px rgba(0,0,0,0.05); }
.icon-wrapper { width: 50px; height: 50px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 24px; margin-right: 15px; color: white; }
.blue .icon-wrapper { background: #409EFF; } .green .icon-wrapper { background: #67C23A; }
.orange .icon-wrapper { background: #E6A23C; } .purple .icon-wrapper { background: #909399; }
.num { font-size: 24px; font-weight: bold; color: #333; }
.label { font-size: 12px; color: #888; }

.chart-panel { background: white; padding: 20px; border-radius: 8px; height: 300px; }
.css-chart { display: flex; align-items: flex-end; justify-content: space-around; height: 200px; padding-top: 20px; }
.bar-group { display: flex; flex-direction: column; align-items: center; width: 10%; height: 100%; justify-content: flex-end; }
.bar { width: 100%; background: #409EFF; border-radius: 4px 4px 0 0; transition: height 0.5s; opacity: 0.8; }
.bar:hover { opacity: 1; }
.progress-list { padding-top: 20px; display: flex; flex-direction: column; gap: 20px; }
</style>
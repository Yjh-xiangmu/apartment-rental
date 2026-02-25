<template>
  <div class="hall-container">
    <div class="filter-bar soft-shadow">
      <div class="filter-row">
        <span class="label">关键词：</span>
        <el-input
            v-model="queryParams.keyword"
            placeholder="搜索小区 / 地名..."
            class="filter-input"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" class="sage-btn" @click="handleSearch">搜索</el-button>
      </div>

      <div class="filter-tags">
        <span class="label">热门标签：</span>
        <span class="tag-item">近地铁</span>
        <span class="tag-item">精装修</span>
        <span class="tag-item">独立卫浴</span>
        <span class="tag-item">押一付一</span>
      </div>
    </div>

    <div class="house-list-section" v-loading="loading">
      <el-empty v-if="houseList.length === 0 && !loading" description="暂无符合条件的房源" />

      <el-row :gutter="20">
        <el-col :span="6" v-for="house in houseList" :key="house.id" style="margin-bottom: 20px;">
          <div class="sage-card soft-shadow" @click="toDetail(house.id)">
            <div class="image-wrapper">
              <img :src="house.coverImage || 'https://via.placeholder.com/300x200'" class="card-img" />
              <div class="price-tag">¥ {{ house.rentPrice }}/月</div>
            </div>
            <div class="card-body">
              <div class="card-title">{{ house.title }}</div>
              <div class="card-desc">
                <el-icon><Location /></el-icon> {{ house.address }}
              </div>
              <div class="card-meta">
                <span>{{ house.houseType }}</span>
                <span class="divider">|</span>
                <span>随时看房</span>
              </div>
              <div class="card-tags">
                <span class="mini-tag" v-for="tag in (house.tags ? house.tags.split(',') : [])" :key="tag">{{ tag }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <div class="pagination-box" v-if="total > 0">
        <el-pagination
            background
            layout="prev, pager, next"
            :total="total"
            :page-size="queryParams.size"
            @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const houseList = ref([])
const total = ref(0)

const queryParams = reactive({
  page: 1,
  size: 8,
  keyword: route.query.keyword || '' // 如果从首页跳过来，自动带上关键词
})

// 监听路由参数变化（解决从首页搜不同词跳过来的问题）
watch(() => route.query.keyword, (newVal) => {
  queryParams.keyword = newVal || ''
  handleSearch()
})

onMounted(() => {
  fetchHouses()
})

const fetchHouses = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/house/list', { params: queryParams })
    if (res.data.code === 200) {
      houseList.value = res.data.data.records
      total.value = res.data.data.total
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.page = 1
  fetchHouses()
}

const handlePageChange = (val) => {
  queryParams.page = val
  fetchHouses()
  // 也就是滚回到顶部
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const toDetail = (id) => {
  router.push(`/house/${id}`)
}
</script>

<style scoped>
.hall-container {
  max-width: 1200px;
  margin: 30px auto;
  padding: 0 20px;
  min-height: 600px;
}

/* 筛选栏样式 */
.filter-bar {
  background: white;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 30px;
  border: 1px solid rgba(156, 175, 136, 0.2);
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.label {
  font-weight: bold;
  color: var(--sage-dark);
  font-size: 14px;
}

.filter-input {
  width: 300px;
}
/* 覆盖输入框样式，让它变绿 */
.filter-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--sage-main) inset !important;
}

.sage-btn {
  background-color: var(--sage-main);
  border-color: var(--sage-main);
}
.sage-btn:hover {
  background-color: var(--sage-dark);
  border-color: var(--sage-dark);
}

.filter-tags {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
}
.tag-item {
  color: #666;
  cursor: pointer;
  padding: 4px 10px;
  border-radius: 12px;
  background: #f5f7fa;
  transition: all 0.2s;
}
.tag-item:hover {
  color: white;
  background: var(--sage-main);
}

/* 房源卡片 (复用之前的样式) */
.sage-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  border: 1px solid rgba(0,0,0,0.03);
  height: 100%;
  transition: all 0.3s;
}
.sage-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(156, 175, 136, 0.2);
}

.image-wrapper { position: relative; height: 180px; overflow: hidden; }
.card-img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.5s; }
.sage-card:hover .card-img { transform: scale(1.05); }

.price-tag {
  position: absolute; bottom: 10px; left: 10px;
  background: rgba(255, 255, 255, 0.95);
  padding: 4px 12px;
  border-radius: 20px;
  color: var(--sage-dark);
  font-weight: bold;
  font-size: 14px;
}

.card-body { padding: 16px; }
.card-title { font-size: 16px; font-weight: bold; color: #333; margin-bottom: 8px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.card-desc { font-size: 13px; color: #888; margin-bottom: 8px; display: flex; align-items: center; gap: 4px; }

.card-meta {
  font-size: 12px;
  color: #999;
  margin-bottom: 12px;
}
.divider { margin: 0 5px; color: #eee; }

.card-tags { display: flex; gap: 6px; flex-wrap: wrap; }
.mini-tag {
  font-size: 10px;
  color: var(--sage-main);
  background: var(--sage-light);
  padding: 3px 8px;
  border-radius: 6px;
}

.pagination-box {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}
/* 修改分页器颜色 */
:deep(.el-pagination.is-background .el-pager li:not(.is-disabled).is-active) {
  background-color: var(--sage-main);
}
</style>
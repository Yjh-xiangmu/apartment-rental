<template>
  <div class="home-page">
    <div class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">理想生活，<br>从这里开始。</h1>
        <p class="hero-subtitle">在此刻，遇见属于你的静谧角落。</p>

        <div class="search-container soft-shadow">
          <el-input
              v-model="keyword"
              placeholder="搜索你心仪的小区、地名..."
              class="custom-input"
              @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon class="search-icon"><Search /></el-icon>
            </template>
          </el-input>
          <button class="search-btn" @click="handleSearch">搜 索</button>
        </div>
      </div>
      <div class="hero-decoration">
        <el-icon><Coffee /></el-icon>
      </div>
    </div>

    <div class="content-wrapper">
      <div class="section-header">
        <div class="header-left">
          <div class="icon-box"><el-icon><StarFilled /></el-icon></div>
          <h2>精选房源</h2>
        </div>
        <span class="view-more" @click="$router.push('/hall')">查看全部 <el-icon><ArrowRight /></el-icon></span>
      </div>

      <el-skeleton :loading="loading" animated :count="4" v-if="loading">
        <template #template>
          <el-col :span="6"><el-skeleton-item variant="image" style="width: 100%; height: 200px; border-radius: 16px;" /></el-col>
        </template>
      </el-skeleton>

      <el-row :gutter="24" v-else>
        <el-col :span="6" v-for="house in recommendList" :key="house.id">
          <div class="sage-card soft-shadow" @click="toDetail(house.id)">
            <div class="image-wrapper">
              <img :src="house.coverImage || 'https://via.placeholder.com/300x200'" class="card-img" />
              <div class="price-tag">¥ {{ house.rentPrice }}/月</div>
            </div>
            <div class="card-body">
              <div class="card-title">{{ house.title }}</div>
              <div class="card-desc">{{ house.houseType }} | {{ house.address }}</div>
              <div class="card-tags">
                <span class="mini-tag" v-for="tag in (house.tags ? house.tags.split(',') : [])" :key="tag">{{ tag }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()
const keyword = ref('')
const loading = ref(true)
const recommendList = ref([])

onMounted(async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/house/recommend')
    if (res.data.code === 200) recommendList.value = res.data.data
  } catch (error) {
    ElMessage.error("加载推荐数据失败")
  } finally {
    loading.value = false
  }
})

const handleSearch = () => router.push({ path: '/hall', query: { keyword: keyword.value } })
const toDetail = (id) => router.push(`/house/${id}`)
</script>

<style scoped>
/* 样式与之前一致，直接复制即可，重点是上面的 Template 文字改了 */
.hero-section {
  background: linear-gradient(120deg, #f4f7f4 0%, #fffdf5 100%);
  padding: 80px 0;
  position: relative;
  overflow: hidden;
  display: flex;
  justify-content: center;
}

.hero-content {
  text-align: center;
  position: relative;
  z-index: 2;
}

.hero-title {
  font-size: 48px;
  font-weight: bold;
  color: var(--sage-dark);
  margin-bottom: 15px;
  letter-spacing: -1px;
}

.hero-subtitle {
  font-size: 16px;
  color: #888;
  margin-bottom: 40px;
  font-style: italic;
  font-family: "PingFang SC", "Microsoft YaHei", serif; /* 字体改回中文字体 */
}

.hero-decoration {
  position: absolute;
  right: 15%;
  top: 50%;
  transform: translateY(-50%);
  font-size: 180px;
  color: var(--sage-main);
  opacity: 0.1;
  pointer-events: none;
}

/* 搜索框 */
.search-container {
  display: flex;
  background: white;
  padding: 6px;
  border-radius: 50px;
  width: 500px;
  margin: 0 auto;
  border: 1px solid rgba(156, 175, 136, 0.3);
}

.custom-input :deep(.el-input__wrapper) {
  box-shadow: none !important;
  background: transparent;
}
.search-icon { font-size: 18px; color: #aaa; margin-left: 5px; }

.search-btn {
  background-color: var(--sage-main);
  color: white;
  border: none;
  border-radius: 40px;
  padding: 0 32px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s;
}
.search-btn:hover { background-color: var(--sage-dark); transform: scale(1.02); }

/* 卡片 */
.content-wrapper { max-width: 1200px; margin: 40px auto; padding: 0 24px; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.header-left { display: flex; align-items: center; gap: 12px; }
.icon-box {
  width: 32px; height: 32px;
  background: var(--sage-main);
  border-radius: 10px;
  display: flex; align-items: center; justify-content: center;
  color: white;
}
.section-header h2 { font-size: 22px; color: var(--sage-dark); margin: 0; }
.view-more { color: #aaa; cursor: pointer; font-size: 14px; display: flex; align-items: center; gap: 4px; transition: color 0.3s; }
.view-more:hover { color: var(--sage-main); }

.sage-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  border: 1px solid rgba(0,0,0,0.03);
  height: 100%;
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
  box-shadow: 0 4px 10px rgba(0,0,0,0.05);
}

.card-body { padding: 16px; }
.card-title { font-size: 16px; font-weight: bold; color: #333; margin-bottom: 8px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.card-desc { font-size: 13px; color: #888; margin-bottom: 12px; }
.card-tags { display: flex; gap: 6px; flex-wrap: wrap; }
.mini-tag {
  font-size: 10px;
  color: var(--sage-main);
  background: var(--sage-light);
  padding: 3px 8px;
  border-radius: 6px;
}
</style>
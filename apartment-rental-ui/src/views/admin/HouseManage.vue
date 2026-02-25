<template>
  <div class="page-box">
    <div class="toolbar">
      <h3>房屋信息管理</h3>
      <div class="tips">
        待审核: <span style="color: #e6a23c; font-weight: bold">{{ list.filter(i=>i.status===0).length }}</span> |
        共 {{ total }} 条房源
      </div>
    </div>

    <el-table :data="list" border stripe style="margin-top: 15px">
      <el-table-column prop="id" label="ID" width="60" align="center" />

      <el-table-column label="封面" width="100" align="center">
        <template #default="{row}">
          <el-image
              :src="getImageUrl(row.coverImage)"
              :preview-src-list="[getImageUrl(row.coverImage)]"
              style="width: 80px; height: 60px; border-radius: 4px;"
              fit="cover"
              preview-teleported
          />
        </template>
      </el-table-column>

      <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />

      <el-table-column label="资质证明" width="100" align="center">
        <template #default="{row}">
          <el-image
              v-if="row.certificateImage"
              :src="getImageUrl(row.certificateImage)"
              :preview-src-list="[getImageUrl(row.certificateImage)]"
              style="width: 40px; height: 40px; border: 1px solid #eee; border-radius: 4px;"
              fit="cover"
              preview-teleported
          />
          <span v-else style="color:#999; font-size: 12px">未上传</span>
        </template>
      </el-table-column>

      <el-table-column prop="rentPrice" label="租金" width="120">
        <template #default="{row}">
          <span style="color: #f56c6c; font-weight: bold;">¥{{ row.rentPrice }}</span> /月
        </template>
      </el-table-column>

      <el-table-column prop="houseType" label="户型" width="100" />
      <el-table-column prop="address" label="地址" show-overflow-tooltip />

      <el-table-column label="状态" width="100" align="center">
        <template #default="{row}">
          <el-tag v-if="row.status===0" type="warning" effect="dark">待审核</el-tag>
          <el-tag v-else-if="row.status===1" type="success">已上架</el-tag>
          <el-tag v-else-if="row.status===2" type="danger">已拒绝</el-tag>
          <el-tag v-else type="info">已出租</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="首页推荐" width="100" align="center">
        <template #default="{row}">
          <el-switch
              :model-value="row.isRecommend"
              :active-value="1"
              :inactive-value="0"
              size="small"
              @change="handleRecommend(row.id, $event)"
              :disabled="row.status !== 1"
          />
        </template>
      </el-table-column>

      <el-table-column label="操作" width="180" align="center" fixed="right">
        <template #default="{row}">
          <div v-if="row.status === 0">
            <el-button type="success" size="small" @click="handleAudit(row.id, 1)">通过</el-button>
            <el-button type="danger" size="small" @click="handleAudit(row.id, 2)">拒绝</el-button>
          </div>
          <div v-else>
            <el-button type="primary" link size="small" @click="openPreview(row)">
              <el-icon><View /></el-icon> 详情
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row.id)">
              <el-icon><Delete /></el-icon> 下架
            </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <el-drawer
        v-model="drawerVisible"
        title="房源详情预览"
        size="600px"
        destroy-on-close
    >
      <div class="preview-content" v-if="currentHouse">
        <div class="carousel-box">
          <el-carousel trigger="click" height="300px" indicator-position="outside">
            <el-carousel-item v-for="(img, index) in previewImages" :key="index">
              <img :src="getImageUrl(img)" class="carousel-img" />
            </el-carousel-item>
          </el-carousel>
        </div>

        <div class="info-section">
          <h2 class="house-title">{{ currentHouse.title }}</h2>
          <div class="price-tag">¥ {{ currentHouse.rentPrice }} <span class="unit">/月</span></div>

          <el-descriptions :column="2" border size="small" style="margin-top: 15px">
            <el-descriptions-item label="户型">{{ currentHouse.houseType }}</el-descriptions-item>
            <el-descriptions-item label="发布状态">
              <el-tag :type="currentHouse.status===1?'success':(currentHouse.status===0?'warning':'info')">
                {{ currentHouse.status===1 ? '上架中' : (currentHouse.status===0?'待审核':'已下架') }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="详细地址" :span="2">{{ currentHouse.address }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="section">
          <h4><el-icon><Collection /></el-icon> 房源标签</h4>
          <div class="tags-wrapper">
            <el-tag
                v-for="tag in (currentHouse.tags ? currentHouse.tags.split(',') : [])"
                :key="tag"
                effect="plain"
                round
            >
              {{ tag }}
            </el-tag>
          </div>
        </div>

        <div class="section">
          <h4><el-icon><Document /></el-icon> 房源描述</h4>
          <div class="desc-text">{{ currentHouse.description || '房东很懒，暂无描述' }}</div>
        </div>

        <div class="section" v-if="currentHouse.certificateImage">
          <h4><el-icon><Postcard /></el-icon> 房产/经营资质</h4>
          <el-image
              :src="getImageUrl(currentHouse.certificateImage)"
              style="max-width: 100%; border-radius: 4px; border: 1px solid #eee;"
              :preview-src-list="[getImageUrl(currentHouse.certificateImage)]"
          />
        </div>

        <div class="section">
          <h4><el-icon><User /></el-icon> 房东ID</h4>
          <p>用户ID: {{ currentHouse.landlordId }}</p>
        </div>
      </div>

      <template #footer>
        <div style="flex: auto">
          <el-button @click="drawerVisible = false">关闭</el-button>
          <el-button type="danger" @click="handleDelete(currentHouse.id)">强制下架此房源</el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const total = ref(0)
const drawerVisible = ref(false)
const currentHouse = ref(null)

// 🔴 核心辅助函数：处理图片路径
// 如果是 http 开头(比如图床)则不动，如果是 /images/ 开头则拼上后端地址
const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return 'http://localhost:8081' + url
}

// 计算预览图片列表
const previewImages = computed(() => {
  if (!currentHouse.value) return []
  if (currentHouse.value.imageUrls && currentHouse.value.imageUrls.length > 0) {
    return currentHouse.value.imageUrls.split(',')
  }
  return [currentHouse.value.coverImage]
})

const fetchHouses = async () => {
  try {
    const res = await axios.get('/api/house/admin/list', { params: { page: 1, size: 100 } })
    if (res.data.code === 200) {
      list.value = res.data.data.records
      total.value = res.data.data.total
    }
  } catch(e) {
    console.error(e)
  }
}

// 🔴 审核操作
const handleAudit = async (id, status) => {
  await axios.post(`/api/house/admin/audit?id=${id}&status=${status}`)
  ElMessage.success(status === 1 ? '已通过' : '已拒绝')
  fetchHouses() // 刷新列表
}

const openPreview = (row) => {
  currentHouse.value = row
  drawerVisible.value = true
}

const handleRecommend = async (id, val) => {
  await axios.post(`/api/house/admin/recommend?id=${id}&isRecommend=${val}`)
  ElMessage.success(val ? '已设为推荐' : '已取消推荐')
  const item = list.value.find(h => h.id === id)
  if (item) item.isRecommend = val
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定要强制下架该房源吗？', '严重警告', {
    type: 'warning',
    confirmButtonText: '确定下架',
    confirmButtonClass: 'el-button--danger'
  })
      .then(async () => {
        await axios.post(`/api/house/delete?id=${id}`)
        ElMessage.success('已下架')
        drawerVisible.value = false
        fetchHouses()
      }).catch(() => {})
}

onMounted(fetchHouses)
</script>

<style scoped>
.page-box { background: white; padding: 20px; border-radius: 8px; }
.toolbar { display: flex; justify-content: space-between; align-items: center; }
.tips { color: #999; font-size: 13px; }

/* 预览抽屉样式 - 保持原样 */
.preview-content { padding: 0 10px; }
.carousel-box { border-radius: 8px; overflow: hidden; box-shadow: 0 4px 12px rgba(0,0,0,0.1); margin-bottom: 20px; }
.carousel-img { width: 100%; height: 100%; object-fit: cover; }
.house-title { margin: 0 0 10px 0; font-size: 20px; color: #303133; }
.price-tag { font-size: 24px; color: #f56c6c; font-weight: bold; margin-bottom: 15px; }
.price-tag .unit { font-size: 14px; color: #999; font-weight: normal; }
.section { margin-top: 25px; border-top: 1px dashed #eee; padding-top: 15px; }
.section h4 { margin: 0 0 10px 0; display: flex; align-items: center; gap: 5px; color: #606266; }
.tags-wrapper { display: flex; flex-wrap: wrap; gap: 8px; }
.desc-text { color: #666; line-height: 1.6; font-size: 14px; background: #f9f9f9; padding: 10px; border-radius: 4px; }
</style>
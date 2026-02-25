<template>
  <div class="detail-container">
    <div class="breadcrumb-area">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/hall' }">租房大厅</el-breadcrumb-item>
        <el-breadcrumb-item>房源详情</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="main-content" v-if="house.id">
      <div class="top-section">
        <div class="gallery-box soft-shadow">
          <el-carousel height="400px" indicator-position="outside">
            <el-carousel-item v-for="(img, index) in imageList" :key="index">
              <img :src="img" class="carousel-image" />
            </el-carousel-item>
          </el-carousel>
        </div>

        <div class="info-card soft-shadow">
          <h1 class="house-title">{{ house.title }}</h1>
          <div class="tags-row">
            <el-tag v-for="tag in tags" :key="tag" class="feature-tag" effect="plain">{{ tag }}</el-tag>
          </div>

          <div class="price-section">
            <div class="price">
              <span class="symbol">¥</span>
              <span class="amount">{{ house.rentPrice }}</span>
              <span class="unit">/月</span>
            </div>
            <div class="view-count">
              <el-icon><View /></el-icon> <span>{{ Math.floor(Math.random() * 1000) + 100 }}人浏览过</span>
            </div>
          </div>

          <div class="meta-grid">
            <div class="meta-item">
              <div class="label">户型</div>
              <div class="value">{{ house.houseType }}</div>
            </div>
            <div class="meta-item">
              <div class="label">发布时间</div>
              <div class="value">{{ formatTime(house.createTime) }}</div>
            </div>
            <div class="meta-item">
              <div class="label">详细地址</div>
              <div class="value address" :title="house.address">
                <el-icon><Location /></el-icon> {{ house.address }}
              </div>
            </div>
          </div>

          <div class="action-box">
            <el-button
                type="danger"
                size="large"
                class="rent-btn"
                @click="handleRent"
            >
              立即租房
            </el-button>

            <el-button
                type="warning"
                size="large"
                icon="ChatDotRound"
                @click="handleContact"
            >
              联系
            </el-button>

            <el-button
                type="primary"
                size="large"
                class="book-btn"
                @click="dialogVisible = true"
            >
              预约
            </el-button>

            <div class="fav-btn" @click="toggleFav">
              <el-icon :size="24" :color="isFav ? '#e76f51' : '#999'">
                <component :is="isFav ? 'StarFilled' : 'Star'" />
              </el-icon>
              <div class="fav-text">{{ isFav ? '已收藏' : '收藏' }}</div>
            </div>
          </div>
        </div>
      </div>

      <div class="desc-section soft-shadow">
        <h2 class="section-title">房源介绍</h2>
        <div class="desc-content">
          {{ house.description || '房东很懒，暂时没有详细描述...' }}
        </div>

        <h2 class="section-title" style="margin-top: 40px;">配套设施</h2>
        <div class="facilities">
          <div class="facility-item"><el-icon><Refrigerator /></el-icon> 冰箱</div>
          <div class="facility-item"><el-icon><Washer /></el-icon> 洗衣机</div>
          <div class="facility-item"><el-icon><Sunny /></el-icon> 热水器</div>
          <div class="facility-item"><el-icon><IceCream /></el-icon> 空调</div>
          <div class="facility-item"><el-icon><Wifi /></el-icon> 宽带</div>
        </div>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="预约看房" width="500px" align-center>
      <el-form :model="appointForm" label-width="80px">
        <el-form-item label="预约时间">
          <el-date-picker
              v-model="appointForm.appointTime"
              type="datetime"
              placeholder="选择合适的看房时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="留言备注">
          <el-input
              v-model="appointForm.message"
              type="textarea"
              rows="3"
              placeholder="例如：我有养宠物，是否方便？"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitAppointment" class="sage-btn">提交申请</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const houseId = route.params.id

const house = ref({})
const isFav = ref(false)
const dialogVisible = ref(false)
const appointForm = ref({
  appointTime: '',
  message: ''
})

const imageList = computed(() => {
  if (house.value.imageUrls && house.value.imageUrls.length > 0) {
    return house.value.imageUrls.split(',')
  }
  return house.value.coverImage ? [house.value.coverImage] : []
})

const tags = computed(() => {
  return house.value.tags ? house.value.tags.split(',') : []
})

onMounted(() => {
  fetchDetail()
  checkFavStatus()
})

const fetchDetail = async () => {
  try {
    const res = await axios.get(`/api/house/detail/${houseId}`)
    if (res.data.code === 200) {
      house.value = res.data.data
    }
  } catch (error) {
    ElMessage.error('获取房源详情失败')
  }
}

// 🟢 修复1：补全检查收藏状态的逻辑，进入页面时正确显示是否已收藏
const checkFavStatus = async () => {
  const userStr = localStorage.getItem('user')
  if (!userStr) return
  const user = JSON.parse(userStr)

  try {
    const res = await axios.get(`/api/favorite/check?userId=${user.id}&houseId=${houseId}`)
    if (res.data.code === 200) {
      isFav.value = res.data.data // true 或 false
    }
  } catch (e) {
    console.error(e)
  }
}

// 1. 立即租房逻辑
const handleRent = () => {
  const userStr = localStorage.getItem('user')
  if (!userStr) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  const user = JSON.parse(userStr)

  if (user.id === house.value.landlordId) {
    ElMessage.warning('不能租自己的房子')
    return
  }

  ElMessageBox.confirm(
      `确认要申请租赁 "${house.value.title}" 吗？\n租金：¥${house.value.rentPrice}/月`,
      '租赁确认',
      {
        confirmButtonText: '确认申请',
        cancelButtonText: '再想想',
        type: 'warning',
      }
  ).then(async () => {
    // 调用创建订单接口
    const res = await axios.post('/api/orders/add', {
      userId: user.id,
      houseId: house.value.id,
      landlordId: house.value.landlordId,
      amount: house.value.rentPrice,
      status: 0 // 待签署
    })

    if (res.data.code === 200) {
      ElMessage.success('租赁申请已提交，请等待房东签署合同！')
      router.push('/profile') // 跳到个人中心看订单
    } else {
      ElMessage.error(res.data.message || '申请失败')
    }
  }).catch(() => {})
}

// 2. 联系房东
const handleContact = () => {
  const userStr = localStorage.getItem('user')
  if (!userStr) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  const user = JSON.parse(userStr)
  if (user.id === house.value.landlordId) {
    ElMessage.warning('这是您自己的房源')
    return
  }
  router.push(`/chat?targetId=${house.value.landlordId}`)
}

// 3. 收藏/取消
// 🟢 修复2：修改添加收藏的传参方式，使其匹配后端的 @RequestParam
const toggleFav = async () => {
  const userStr = localStorage.getItem('user')
  if (!userStr) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  const user = JSON.parse(userStr)

  try {
    if (isFav.value) {
      // 取消收藏 (原代码正确，无需修改)
      await axios.post(`/api/favorite/cancel?userId=${user.id}&houseId=${houseId}`)
      isFav.value = false
      ElMessage.success('已取消收藏')
    } else {
      // 添加收藏 (原代码发送JSON导致400，改为URL参数方式)
      await axios.post(`/api/favorite/add?userId=${user.id}&houseId=${houseId}`)
      isFav.value = true
      ElMessage.success('收藏成功')
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

// 4. 提交预约
const submitAppointment = async () => {
  const userStr = localStorage.getItem('user')
  if (!userStr) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  const user = JSON.parse(userStr)

  if (!appointForm.value.appointTime) {
    ElMessage.warning('请选择预约时间')
    return
  }

  await axios.post('/api/appointment/add', {
    userId: user.id,
    houseId: houseId,
    appointTime: appointForm.value.appointTime,
    message: appointForm.value.message
  })

  ElMessage.success('预约申请已提交')
  dialogVisible.value = false
  appointForm.value.message = ''
}

const formatTime = (time) => {
  return time ? time.substring(0, 10) : '近期'
}
</script>

<style scoped>
.detail-container { max-width: 1200px; margin: 0 auto; padding: 20px; min-height: 80vh; }
.breadcrumb-area { margin-bottom: 20px; padding-left: 10px; }
.main-content { display: flex; flex-direction: column; gap: 30px; }
.top-section { display: flex; gap: 30px; }
.gallery-box { flex: 3; background: white; border-radius: 16px; overflow: hidden; padding: 10px; }
.carousel-image { width: 100%; height: 100%; object-fit: cover; border-radius: 8px; }
.info-card { flex: 2; background: white; padding: 30px; border-radius: 16px; display: flex; flex-direction: column; }
.house-title { font-size: 24px; color: #333; margin: 0 0 15px 0; line-height: 1.4; }
.tags-row { display: flex; gap: 8px; margin-bottom: 20px; }
.price-section { display: flex; justify-content: space-between; align-items: flex-end; border-bottom: 1px dashed #eee; padding-bottom: 20px; margin-bottom: 20px; }
.price .symbol { font-size: 20px; color: #e76f51; font-weight: bold; }
.price .amount { font-size: 36px; color: #e76f51; font-weight: bold; margin: 0 5px; }
.price .unit { font-size: 14px; color: #999; }
.view-count { font-size: 13px; color: #999; display: flex; align-items: center; gap: 5px; }
.meta-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-bottom: 30px; }
.meta-item .label { font-size: 13px; color: #999; margin-bottom: 5px; }
.meta-item .value { font-size: 16px; color: #333; font-weight: 500; }
.meta-item .address { display: flex; align-items: center; gap: 5px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

/* 按钮组样式 */
.action-box { margin-top: auto; display: flex; align-items: center; gap: 10px; }
.rent-btn { font-weight: bold; padding: 0 25px; box-shadow: 0 4px 10px rgba(231, 111, 81, 0.3); }
.book-btn { background-color: #9caf88; border-color: #9caf88; font-weight: bold; }
.book-btn:hover { background-color: #8a9e75; border-color: #8a9e75; }
.fav-btn { display: flex; flex-direction: column; align-items: center; justify-content: center; cursor: pointer; font-size: 12px; padding: 0 5px; min-width: 50px;}
.fav-text { margin-top: 2px; transform: scale(0.9); }

.desc-section { background: white; padding: 40px; border-radius: 16px; }
.section-title { font-size: 20px; color: #4a5c3a; border-left: 4px solid #9caf88; padding-left: 10px; margin-bottom: 20px; }
.desc-content { line-height: 1.8; color: #666; font-size: 15px; text-align: justify; }
.facilities { display: flex; gap: 30px; color: #666; }
.facility-item { display: flex; flex-direction: column; align-items: center; gap: 8px; font-size: 14px; }
.facility-item .el-icon { font-size: 24px; color: #9caf88; background: #f4f7f4; padding: 10px; border-radius: 50%; }
.soft-shadow { box-shadow: 0 10px 30px rgba(0,0,0,0.03); border: 1px solid rgba(0,0,0,0.02); }
</style>
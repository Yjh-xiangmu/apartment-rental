<template>
  <div class="profile-container">
    <div class="profile-layout">
      <div class="sidebar soft-shadow">
        <div class="user-card">
          <el-avatar :size="80" :src="user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
          <div class="username">{{ user.realName || user.username }}</div>
          <div class="role-tag">{{ formatRole(user.role) }}</div>
        </div>

        <el-menu :default-active="activeMenu" class="side-menu" @select="handleSelect">

          <template v-if="user.role === 'LANDLORD'">
            <el-menu-item index="dashboard">
              <el-icon><Odometer /></el-icon> 工作台 (公告)
            </el-menu-item>
            <el-menu-item index="info">
              <el-icon><User /></el-icon> 个人资料
            </el-menu-item>
            <div class="menu-divider">业务管理</div>
            <el-menu-item index="landlord_house">
              <el-icon><House /></el-icon> 房源管理
            </el-menu-item>
            <el-menu-item index="landlord_appoint">
              <el-icon><Bell /></el-icon> 预约处理
            </el-menu-item>
            <el-menu-item index="landlord_order">
              <el-icon><Tickets /></el-icon> 订单管理
            </el-menu-item>
          </template>

          <template v-if="user.role === 'USER'">
            <el-menu-item index="info">
              <el-icon><User /></el-icon> 个人资料
            </el-menu-item>
            <el-menu-item index="my_appoint">
              <el-icon><Clock /></el-icon> 我的预约
            </el-menu-item>
            <el-menu-item index="my_order">
              <el-icon><Document /></el-icon> 我的租房
            </el-menu-item>
            <el-menu-item index="fav">
              <el-icon><Star /></el-icon> 我的收藏
            </el-menu-item>
          </template>

        </el-menu>
      </div>

      <div class="content-panel soft-shadow">

        <div v-if="activeMenu === 'info'">
          <h2 class="panel-title">个人信息</h2>
          <el-descriptions :column="1" border size="large">
            <el-descriptions-item label="用户名">{{ user.username }}</el-descriptions-item>
            <el-descriptions-item label="真实姓名">{{ user.realName || '未设置' }}</el-descriptions-item>
            <el-descriptions-item label="当前身份">{{ formatRole(user.role) }}</el-descriptions-item>
            <el-descriptions-item label="手机号码">{{ user.phone || '未绑定' }}</el-descriptions-item>
            <el-descriptions-item label="注册时间">{{ formatTime(user.createTime) }}</el-descriptions-item>
          </el-descriptions>
          <div style="margin-top: 20px;">
            <el-button type="primary" class="sage-btn">编辑资料</el-button>
          </div>
        </div>

        <template v-if="user.role === 'LANDLORD'">

          <div v-if="activeMenu === 'dashboard'">
            <h2 class="panel-title">工作台 & 公告</h2>

            <div class="welcome-banner">
              <h3>👋 欢迎回来，{{ user.realName }} 房东！</h3>
              <p>这里是您的管理中心，请及时处理下方的预约申请和订单。</p>
            </div>

            <div class="notice-section">
              <h3 class="sub-title"><el-icon><BellFilled /></el-icon> 系统公告</h3>
              <el-empty v-if="noticeList.length === 0" description="暂无系统公告" />
              <div v-else class="notice-list">
                <div v-for="notice in noticeList" :key="notice.id" class="notice-item">
                  <div class="notice-head">
                    <el-tag size="small" effect="dark" type="warning">系统</el-tag>
                    <span class="notice-title">{{ notice.title }}</span>
                    <span class="notice-time">{{ formatTime(notice.createTime) }}</span>
                  </div>
                  <div class="notice-content">{{ notice.content }}</div>
                </div>
              </div>
            </div>
          </div>

          <div v-if="activeMenu === 'landlord_house'">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
              <h2 class="panel-title" style="margin-bottom: 0; border: none;">我的房源</h2>
              <el-button type="primary" class="sage-btn" @click="$router.push('/publish')">
                <el-icon><Plus /></el-icon> 发布新房源
              </el-button>
            </div>
            <el-empty v-if="houseList.length === 0" description="暂无房源，快去发布吧" />
            <div v-else class="list-container">
              <div class="item-card" v-for="item in houseList" :key="item.id">
                <img :src="item.coverImage" class="thumb" />
                <div class="info">
                  <div class="title" @click="$router.push(`/house/${item.id}`)">{{ item.title }}</div>
                  <div class="detail">{{ item.address }} | {{ item.houseType }}</div>
                  <div class="detail price-text">¥{{ item.rentPrice }}/月</div>
                  <div class="detail">
                    <el-tag size="small" :type="item.status===1?'success':'info'">{{ item.status===1?'上架中':'已下架' }}</el-tag>
                    <el-tag size="small" v-if="item.isRecommend===1" type="danger" style="margin-left: 5px">平台推荐</el-tag>
                  </div>
                </div>
                <div class="action-col">
                  <el-button type="primary" link size="small" @click="$router.push(`/publish?id=${item.id}`)">编辑</el-button>
                  <el-button type="danger" link size="small" @click="handleDeleteHouse(item.id)">下架</el-button>
                </div>
              </div>
            </div>
          </div>

          <div v-if="activeMenu === 'landlord_appoint'">
            <h2 class="panel-title">看房请求处理</h2>
            <el-empty v-if="appointList.length === 0" description="暂无待处理请求" />
            <div v-else class="list-container">
              <div class="item-card" v-for="item in appointList" :key="item.id">
                <img :src="item.houseCover" class="thumb" />
                <div class="info">
                  <div class="title">{{ item.houseTitle }}</div>
                  <div class="detail highlight">租客：{{ item.userName }}</div>
                  <div class="detail">预约时间：{{ item.appointTime }}</div>
                  <div class="detail">留言：{{ item.message }}</div>
                </div>
                <div class="action-col">
                  <div v-if="item.status === 0">
                    <el-button type="success" size="small" @click="handleAuditAppoint(item.id, 1)">同意</el-button>
                    <el-button type="danger" size="small" @click="handleAuditAppoint(item.id, 2)">拒绝</el-button>
                  </div>
                  <el-tag v-else :type="getAppointStatusType(item.status)">{{ getAppointStatusText(item.status) }}</el-tag>
                </div>
              </div>
            </div>
          </div>

          <div v-if="activeMenu === 'landlord_order'">
            <h2 class="panel-title">租房订单管理</h2>
            <el-empty v-if="orderList.length === 0" description="暂无订单" />
            <div v-else class="list-container">
              <div class="item-card" v-for="item in orderList" :key="item.id">
                <img :src="item.houseCover" class="thumb" />
                <div class="info">
                  <div class="title">{{ item.houseTitle }}</div>
                  <div class="detail highlight">租客：{{ item.userName }}</div>
                  <div class="detail">订单号：{{ item.orderNo }}</div>
                  <div class="detail">金额：<span class="price-text">¥{{ item.amount }}</span></div>
                </div>
                <div class="action-col">
                  <div v-if="item.status === 0">
                    <el-button type="primary" class="sage-btn" size="small" @click="handleSignContract(item.id)">签署合同</el-button>
                    <div class="tip-text">待确认</div>
                  </div>
                  <div v-else style="text-align: right;">
                    <el-tag type="success">租赁中</el-tag>
                    <br>
                    <el-button type="primary" link size="small" @click="viewContract(item.contractUrl)">查看合同</el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </template>

        <template v-if="user.role === 'USER'">

          <div v-if="activeMenu === 'my_appoint'">
            <h2 class="panel-title">我的预约申请</h2>
            <el-empty v-if="appointList.length === 0" description="暂无记录" />
            <div v-else class="list-container">
              <div class="item-card" v-for="item in appointList" :key="item.id">
                <img :src="item.houseCover" class="thumb" />
                <div class="info">
                  <div class="title" @click="$router.push(`/house/${item.houseId}`)">{{ item.houseTitle }}</div>
                  <div class="detail">房东：{{ item.landlordName }}</div>
                  <div class="detail">时间：{{ item.appointTime }}</div>
                  <div class="detail">状态：<el-tag size="small" :type="getAppointStatusType(item.status)">{{ getAppointStatusText(item.status) }}</el-tag></div>
                </div>
              </div>
            </div>
          </div>

          <div v-if="activeMenu === 'my_order'">
            <h2 class="panel-title">我的租房订单</h2>
            <el-empty v-if="orderList.length === 0" description="暂无订单" />
            <div v-else class="list-container">
              <div class="item-card" v-for="item in orderList" :key="item.id">
                <img :src="item.houseCover" class="thumb" />
                <div class="info">
                  <div class="title">{{ item.houseTitle }}</div>
                  <div class="detail">订单号：{{ item.orderNo }}</div>
                  <div class="detail">租金：<span class="price-text">¥{{ item.amount }}</span></div>
                  <div class="detail">房东：{{ item.landlordName }}</div>
                </div>
                <div class="status">
                  <el-tag :type="getOrderStatusType(item.status)">{{ getOrderStatusText(item.status) }}</el-tag>
                  <el-button v-if="item.status === 1" type="primary" link size="small" @click="viewContract(item.contractUrl)">查看合同</el-button>
                </div>
              </div>
            </div>
          </div>

          <div v-if="activeMenu === 'fav'">
            <h2 class="panel-title">我的心愿单</h2>
            <el-empty v-if="favList.length === 0" description="暂无收藏" />
            <div v-else class="list-container">
              <div class="item-card" v-for="item in favList" :key="item.id">
                <img :src="item.houseCover" class="thumb" />
                <div class="info">
                  <div class="title" @click="$router.push(`/house/${item.houseId}`)">{{ item.houseTitle }}</div>
                  <div class="detail">价格：<span class="price-text">¥{{ item.rentPrice }}/月</span></div>
                  <div class="detail">{{ item.houseType }} | {{ item.address }}</div>
                </div>
                <div class="action-col">
                  <el-button type="danger" link size="small" @click="handleCancelFav(item.houseId)">取消收藏</el-button>
                </div>
              </div>
            </div>
          </div>
        </template>

      </div>
    </div>

    <el-dialog v-model="contractVisible" title="电子租赁合同" width="800px">
      <div class="contract-paper" v-html="contractContent"></div>
      <template #footer>
        <el-button @click="contractVisible = false">关闭</el-button>
        <el-button type="primary" class="sage-btn" @click="printContract">打印 / 保存PDF</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const user = ref({})
const activeMenu = ref('info')

// 数据列表
const noticeList = ref([]) // 房东看公告用
const appointList = ref([])
const orderList = ref([])
const favList = ref([])
const houseList = ref([])

// 合同
const contractVisible = ref(false)
const contractContent = ref('')

onMounted(() => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    user.value = JSON.parse(userStr)
    initPage()
  }
})

const initPage = () => {
  if (user.value.role === 'LANDLORD') {
    activeMenu.value = 'dashboard' // 房东默认进工作台看公告
    fetchNotices() // 获取公告
  } else {
    activeMenu.value = 'info' // 租客默认看个人资料
  }
}

const handleSelect = (index) => {
  activeMenu.value = index
  // 房东数据加载
  if (user.value.role === 'LANDLORD') {
    if (index === 'dashboard') fetchNotices()
    if (index === 'landlord_house') fetchMyHouses()
    if (index === 'landlord_appoint') fetchLandlordAppointments()
    if (index === 'landlord_order') fetchLandlordOrders()
  }
  // 租客数据加载
  if (user.value.role === 'USER') {
    if (index === 'my_appoint') fetchMyAppointments()
    if (index === 'my_order') fetchMyOrders()
    if (index === 'fav') fetchMyFavorites()
  }
}

// === API Calls ===
const fetchNotices = async () => { const res = await axios.get('/api/notice/list'); if(res.data.code===200) noticeList.value = res.data.data }
const fetchMyHouses = async () => { const res = await axios.get(`/api/house/my?landlordId=${user.value.id}`); if(res.data.code===200) houseList.value = res.data.data }
const fetchLandlordAppointments = async () => { const res = await axios.get(`/api/appointment/landlord?landlordId=${user.value.id}`); if(res.data.code===200) appointList.value = res.data.data }
const fetchLandlordOrders = async () => { const res = await axios.get(`/api/orders/landlord?landlordId=${user.value.id}`); if(res.data.code===200) orderList.value = res.data.data }

const fetchMyAppointments = async () => { const res = await axios.get(`/api/appointment/my?userId=${user.value.id}`); if(res.data.code===200) appointList.value = res.data.data }
const fetchMyOrders = async () => { const res = await axios.get(`/api/orders/my?userId=${user.value.id}`); if(res.data.code===200) orderList.value = res.data.data }
const fetchMyFavorites = async () => { const res = await axios.get(`/api/favorite/my?userId=${user.value.id}`); if(res.data.code===200) favList.value = res.data.data }

// === Actions ===
const handleAuditAppoint = async (id, status) => { await axios.post(`/api/appointment/audit?id=${id}&status=${status}`); fetchLandlordAppointments(); ElMessage.success('操作成功') }
const handleSignContract = (id) => { ElMessageBox.confirm('确认签署？').then(async () => { await axios.post(`/api/orders/confirm?id=${id}&contractUrl=AUTO_GEN`); fetchLandlordOrders(); ElMessage.success('签署成功') }) }
const handleDeleteHouse = async (id) => { ElMessageBox.confirm('确定下架？').then(async () => { await axios.post(`/api/house/delete?id=${id}`); fetchMyHouses(); ElMessage.success('已下架') }) }
const handleCancelFav = async (houseId) => { await axios.post(`/api/favorite/cancel?userId=${user.value.id}&houseId=${houseId}`); fetchMyFavorites(); ElMessage.success('已取消') }

const viewContract = (c) => { contractContent.value = c; contractVisible.value = true }
const printContract = () => { window.print() }

// Helpers
const formatRole = (r) => ({ 'USER': '租客', 'LANDLORD': '房东', 'ADMIN': '管理员' }[r] || r)
const formatTime = (t) => t ? t.substring(0, 10) : '近期'
const getAppointStatusType = (s) => (s===0?'warning':s===1?'success':s===2?'danger':'info')
const getAppointStatusText = (s) => ({0:'待确认',1:'已同意',2:'已拒绝'}[s] || '未知')
const getOrderStatusType = (s) => (s===0?'warning':s===1?'success':s===2?'info':'danger')
const getOrderStatusText = (s) => ({0:'待签署',1:'生效中',2:'已完成',3:'已取消'}[s])

</script>

<style scoped>
/* 莫兰迪风格 */
.profile-container { max-width: 1200px; margin: 30px auto; padding: 0 20px; }
.profile-layout { display: flex; gap: 20px; min-height: 600px; }

/* 侧边栏 */
.sidebar { width: 250px; background: white; border-radius: 16px; padding: 20px 0; height: fit-content; }
.user-card { text-align: center; padding: 20px; border-bottom: 1px solid #f0f0f0; margin-bottom: 10px; }
.username { margin-top: 10px; font-weight: bold; color: #4a5c3a; }
.role-tag { font-size: 12px; background: #e3ebe3; color: #4a5c3a; padding: 2px 8px; border-radius: 10px; display: inline-block; margin-top: 5px; }
.side-menu { border-right: none; }
.menu-divider { font-size: 12px; color: #999; padding: 10px 20px 5px; margin-top: 5px; }
:deep(.el-menu-item.is-active) { color: #4a5c3a; background-color: #f4f7f4; font-weight: bold; border-right: 3px solid #9caf88; }

/* 内容区 */
.content-panel { flex: 1; background: white; border-radius: 16px; padding: 30px; }
.panel-title { font-size: 20px; color: #4a5c3a; margin-bottom: 20px; padding-bottom: 10px; border-bottom: 2px solid #e3ebe3; }
.sub-title { font-size: 16px; color: #666; margin: 20px 0 10px; display: flex; align-items: center; gap: 5px; }

/* 房东欢迎栏 */
.welcome-banner { background: #fdfbf7; padding: 20px; border-radius: 8px; border: 1px solid #f0eee9; margin-bottom: 20px; }
.welcome-banner h3 { margin: 0 0 5px 0; color: #4a5c3a; }
.welcome-banner p { margin: 0; color: #888; font-size: 14px; }

/* 公告列表 */
.notice-list { display: flex; flex-direction: column; gap: 10px; }
.notice-item { border-bottom: 1px dashed #eee; padding-bottom: 10px; }
.notice-head { display: flex; align-items: center; gap: 8px; margin-bottom: 5px; }
.notice-title { font-weight: bold; font-size: 14px; color: #333; }
.notice-time { font-size: 12px; color: #999; margin-left: auto; }
.notice-content { font-size: 13px; color: #666; line-height: 1.5; padding-left: 45px; }

/* 列表卡片通用 */
.list-container { display: flex; flex-direction: column; gap: 15px; }
.item-card { display: flex; gap: 15px; padding: 15px; border: 1px solid #eee; border-radius: 12px; transition: all 0.3s; align-items: center; }
.item-card:hover { border-color: #9caf88; box-shadow: 0 4px 12px rgba(0,0,0,0.05); }
.thumb { width: 100px; height: 80px; object-fit: cover; border-radius: 8px; }
.info { flex: 1; }
.title { font-weight: bold; font-size: 16px; color: #333; margin-bottom: 5px; cursor: pointer; }
.detail { font-size: 13px; color: #666; margin-bottom: 3px; }
.highlight { color: #e76f51; font-weight: bold; }
.price-text { color: #e76f51; font-weight: bold; font-size: 15px; }
.action-col { display: flex; flex-direction: column; align-items: flex-end; gap: 5px; min-width: 120px;}
.sage-btn { background-color: #9caf88; border-color: #9caf88; }
.tip-text { font-size: 12px; color: #aaa; margin-top: 2px; }

.contract-paper { background: #fdfbf7; padding: 40px; border: 1px solid #eee; max-height: 60vh; overflow-y: auto; font-family: "SimSun", serif; line-height: 1.8; }
</style>
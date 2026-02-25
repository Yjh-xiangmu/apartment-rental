<template>
  <div class="admin-container">
    <div class="sidebar">
      <div class="logo-area">
        <el-icon size="24" style="margin-right: 10px"><Monitor /></el-icon>
        <span>系统管理后台</span>
      </div>

      <el-menu
          :default-active="$route.path"
          background-color="#2b3649"
          text-color="#bfcbd9"
          active-text-color="#ffffff"
          router
          class="admin-menu"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><Odometer /></el-icon> <span>数据看板</span>
        </el-menu-item>

        <div class="menu-title">核心管理</div>
        <el-menu-item index="/admin/users">
          <el-icon><UserFilled /></el-icon> <span>用户与房东</span>
        </el-menu-item>
        <el-menu-item index="/admin/houses">
          <el-icon><House /></el-icon> <span>房屋信息管理</span>
        </el-menu-item>

        <div class="menu-title">业务监管</div>
        <el-menu-item index="/admin/orders">
          <el-icon><Tickets /></el-icon> <span>租房订单管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/appointments">
          <el-icon><Clock /></el-icon> <span>预约看房管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/notice">
          <el-icon><Bell /></el-icon> <span>系统公告管理</span>
        </el-menu-item>
      </el-menu>
    </div>

    <div class="main-content">
      <div class="header">
        <div class="breadcrumb">
          <el-icon><Menu /></el-icon> 当前位置：{{ currentRouteName }}
        </div>
        <div class="user-info">
          <el-avatar :size="30" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
          <span style="margin: 0 10px">管理员</span>
          <el-button type="danger" link size="small" @click="logout">退出</el-button>
        </div>
      </div>
      <div class="view-port">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

const currentRouteName = computed(() => {
  const map = {
    '/admin/dashboard': '数据看板',
    '/admin/users': '用户与房东',
    '/admin/houses': '房屋信息管理',
    '/admin/orders': '租房订单管理',
    '/admin/appointments': '预约看房管理',
    '/admin/notice': '系统公告管理'
  }
  return map[route.path] || '管理后台'
})

const logout = () => {
  localStorage.removeItem('user')
  router.push('/login')
  ElMessage.success('已退出登录')
}
</script>

<style scoped>
.admin-container { display: flex; height: 100vh; background: #f0f2f5; }
.sidebar { width: 220px; background: #2b3649; color: white; display: flex; flex-direction: column; box-shadow: 2px 0 6px rgba(0,21,41,.35); z-index: 10; }
.logo-area { height: 60px; display: flex; align-items: center; justify-content: center; font-size: 18px; font-weight: bold; background: #222b3a; border-bottom: 1px solid #3d495d; }
.admin-menu { border-right: none; flex: 1; }
.menu-title { font-size: 12px; color: #6e7c8e; padding: 10px 20px 5px; margin-top: 5px; }
.main-content { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.header { height: 60px; background: white; padding: 0 20px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 1px 4px rgba(0,21,41,.08); }
.breadcrumb { font-size: 14px; color: #666; display: flex; align-items: center; gap: 5px; }
.user-info { display: flex; align-items: center; font-size: 14px; color: #333; }
.view-port { flex: 1; padding: 20px; overflow-y: auto; background: #f0f2f5; }
</style>
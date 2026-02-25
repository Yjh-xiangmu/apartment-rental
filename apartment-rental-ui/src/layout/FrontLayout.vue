<template>
  <div class="front-layout">
    <div class="header soft-shadow">
      <div class="header-inner">
        <div class="logo" @click="handleLogoClick">
          <el-icon size="32" color="#9caf88"><House /></el-icon>
          <span class="logo-text">{{ logoText }}</span>
        </div>

        <el-menu
            mode="horizontal"
            router
            :default-active="activePath"
            class="nav-menu"
        >
          <template v-if="!isLandlord">
            <el-menu-item index="/home">首页</el-menu-item>
            <el-menu-item index="/hall">租房大厅</el-menu-item>
          </template>

          <el-menu-item index="/notice">系统公告</el-menu-item>

          <el-menu-item index="/chat" v-if="user.id">
            <template #title>
              <span>我的消息</span>
            </template>
          </el-menu-item>
        </el-menu>

        <div class="right-box">
          <template v-if="user.id">
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="user-info">
                <el-avatar :size="32" :src="user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
                <span class="username">{{ user.realName || user.username }}</span>
                <el-icon><CaretBottom /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    {{ isLandlord ? '工作台' : '个人中心' }}
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>

          <template v-else>
            <el-button type="primary" class="login-btn" @click="$router.push('/login')">登录 / 注册</el-button>
          </template>
        </div>
      </div>
    </div>

    <div class="main-body">
      <router-view />
    </div>

    <div class="footer">
      <p>© 2026 温馨公寓租房系统 - 毕业设计作品</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

// 初始化时直接读取 localStorage，避免页面刷新时的闪烁
const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))

// 判断是否为房东
const isLandlord = computed(() => user.value.role === 'LANDLORD')

// 动态 Logo 文本
const logoText = computed(() => {
  if (isLandlord.value) return '温馨公寓 | 房东端'
  if (user.value.role === 'ADMIN') return '温馨公寓 | 管理员' // 防御性逻辑
  return '温馨公寓 | 租客端'
})

// 动态 Logo 点击跳转
const handleLogoClick = () => {
  if (isLandlord.value) {
    router.push('/profile') // 房东回工作台
  } else {
    router.push('/home') // 租客/游客去首页
  }
}

// 计算当前激活的菜单项
const activePath = computed(() => {
  if (route.path.startsWith('/house')) return '/hall'
  return route.path
})

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    localStorage.removeItem('user')
    user.value = {}
    router.push('/login')
    ElMessage.success('已退出登录')
  } else if (cmd === 'profile') {
    if (user.value.role === 'ADMIN') {
      router.push('/admin/dashboard')
    } else {
      router.push('/profile')
    }
  }
}
</script>

<style scoped>
.front-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #fdfbf7;
}

.header {
  background: white;
  height: 64px;
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.soft-shadow {
  box-shadow: 0 4px 20px rgba(0,0,0,0.03);
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  user-select: none;
}

.logo-text {
  font-size: 18px;
  font-weight: bold;
  color: #4a5c3a;
}

.nav-menu {
  border-bottom: none;
  background: transparent;
  min-width: 300px;
}

:deep(.el-menu--horizontal .el-menu-item) {
  color: #666;
  font-size: 15px;
}

:deep(.el-menu--horizontal .el-menu-item.is-active) {
  color: #9caf88 !important;
  border-bottom: 2px solid #9caf88 !important;
  background: transparent !important;
}

.right-box {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #333;
}

.username {
  font-weight: 500;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.login-btn {
  background-color: #9caf88;
  border-color: #9caf88;
  color: white;
  font-weight: bold;
}
.login-btn:hover {
  background-color: #8a9e75;
  border-color: #8a9e75;
}

.main-body {
  flex: 1;
}

.footer {
  background: #333;
  color: #999;
  text-align: center;
  padding: 20px 0;
  font-size: 13px;
  margin-top: 40px;
}
</style>
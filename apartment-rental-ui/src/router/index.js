import { createRouter, createWebHashHistory } from 'vue-router'

import Login from '../views/Login.vue'
import FrontLayout from '../layout/FrontLayout.vue'
import Home from '../views/Home.vue'
import Hall from '../views/Hall.vue'
import HouseDetail from '../views/HouseDetail.vue'
import HousePublish from '../views/HousePublish.vue'
import UserProfile from '../views/UserProfile.vue'
import NoticeList from '../views/NoticeList.vue'
import Chat from '../views/Chat.vue'
// 管理员组件
import AdminLayout from '../views/admin/AdminLayout.vue'
import AdminDashboard from '../views/admin/Dashboard.vue'
import AdminUserManage from '../views/admin/UserManage.vue'
import AdminHouseManage from '../views/admin/HouseManage.vue'
import AdminOrderManage from '../views/admin/OrderManage.vue'
import AdminNoticeManage from '../views/admin/NoticeManage.vue'
import AdminAppointmentManage from '../views/admin/AppointmentManage.vue'

const routes = [
  { path: '/login', name: 'Login', component: Login },

  // === 管理员后台 ===
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', component: AdminDashboard },
      { path: 'users', component: AdminUserManage },
      { path: 'houses', component: AdminHouseManage },
      { path: 'orders', component: AdminOrderManage },
      { path: 'notice', component: AdminNoticeManage },
      { path: 'appointments', component: AdminAppointmentManage }
    ]
  },

  // === 前台 ===
  {
    path: '/',
    component: FrontLayout,
    redirect: '/home',
    children: [
      { path: 'home', component: Home },
      { path: 'hall', component: Hall },
      { path: 'house/:id', component: HouseDetail },
      { path: 'publish', component: HousePublish },
      { path: 'profile', component: UserProfile },
      { path: 'notice', component: NoticeList },
      { path: 'chat', component: Chat }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

export default router
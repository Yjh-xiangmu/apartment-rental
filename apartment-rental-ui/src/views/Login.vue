<template>
  <div class="login-container">
    <div class="login-box">
      <div class="left-side">
        <div class="title-box">
          <div class="logo">
            <el-icon><House /></el-icon>
          </div>
          <h1>温馨公寓</h1>
          <p>让租房变得简单、透明、温暖</p>
        </div>
      </div>

      <div class="right-side">
        <h2 class="form-title">{{ isRegister ? '创建新账号' : '欢迎回来' }}</h2>

        <el-form :model="form" class="login-form" size="large">
          <el-form-item>
            <el-input v-model="form.username" placeholder="请输入用户名">
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>

          <el-form-item>
            <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password>
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>

          <template v-if="isRegister">
            <el-form-item>
              <el-input v-model="form.realName" placeholder="您的真实姓名">
                <template #prefix><el-icon><Postcard /></el-icon></template>
              </el-input>
            </el-form-item>

            <el-form-item>
              <el-input v-model="form.phone" placeholder="您的手机号码">
                <template #prefix><el-icon><Iphone /></el-icon></template>
              </el-input>
            </el-form-item>

            <el-form-item>
              <el-radio-group v-model="form.role" class="role-radio">
                <el-radio label="USER" border>我是租客</el-radio>
                <el-radio label="LANDLORD" border>我是房东</el-radio>
              </el-radio-group>
            </el-form-item>
          </template>

          <el-button type="primary" class="submit-btn" :loading="loading" @click="submitForm">
            {{ isRegister ? '立即注册' : '登 录' }}
          </el-button>

          <div class="toggle-box">
            <span @click="toggleMode">
              {{ isRegister ? '已有账号？去登录' : '没有账号？去注册' }}
            </span>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()
const isRegister = ref(false)
const loading = ref(false)

// 表单数据
const form = reactive({
  username: '',
  password: '',
  realName: '',
  phone: '', // 手机号字段
  role: 'USER' // 默认角色
})

// 切换 登录/注册
const toggleMode = () => {
  isRegister.value = !isRegister.value
  // 切换时重置角色为默认，避免逻辑混乱
  if (isRegister.value) {
    form.role = 'USER'
  }
}

// 提交表单
const submitForm = async () => {
  // 1. 基础校验
  if (!form.username || !form.password) {
    return ElMessage.warning('请输入用户名和密码')
  }

  // 2. 注册时的额外校验
  if (isRegister.value) {
    if (!form.realName) return ElMessage.warning('请输入真实姓名')
    if (!form.phone) return ElMessage.warning('请输入手机号')
  }

  loading.value = true
  const url = isRegister.value ? '/api/user/register' : '/api/user/login'

  try {
    const res = await axios.post(url, form)

    if (res.data.code === 200) {
      // === A. 注册成功 ===
      if (isRegister.value) {
        ElMessage.success('注册成功，请直接登录')
        isRegister.value = false // 自动切回登录界面
        form.password = '' // 清空密码确保安全
      }
      // === B. 登录成功 ===
      else {
        ElMessage.success('登录成功')
        const user = res.data.data

        // 存储用户信息
        localStorage.setItem('user', JSON.stringify(user))

        // 🔴 核心路由跳转逻辑 (根据角色分流)
        if (user.role === 'ADMIN') {
          // 管理员 -> 独立后台
          router.push('/admin/dashboard')
        } else if (user.role === 'LANDLORD') {
          // 房东 -> 个人中心/工作台
          router.push('/profile')
        } else {
          // 租客 -> 首页
          router.push('/home')
        }
      }
    } else {
      ElMessage.error(res.data.message)
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('连接服务器失败，请检查后端是否启动')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  /* 背景渐变：淡雅的蓝紫色调，配合前景的绿色 */
  background-image: linear-gradient(120deg, #fdfbfb 0%, #ebedee 100%);
}

.login-box {
  width: 900px;
  height: 550px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 15px 35px rgba(0,0,0,0.1);
  display: flex;
  overflow: hidden;
}

/* 左侧装饰 */
.left-side {
  flex: 1;
  background-color: #9caf88; /* 鼠尾草绿 */
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-direction: column;
}

.logo { font-size: 60px; margin-bottom: 15px; }
.title-box h1 { font-size: 32px; margin: 0 0 10px 0; letter-spacing: 2px; }
.title-box p { font-size: 16px; opacity: 0.9; font-weight: 300; }

/* 右侧表单 */
.right-side {
  flex: 1;
  padding: 40px 50px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.form-title {
  text-align: center;
  color: #4a5c3a; /* 深绿色标题 */
  margin-bottom: 30px;
  font-size: 26px;
  font-weight: bold;
}

.login-form {
  width: 100%;
}

/* 角色单选框样式优化 */
.role-radio {
  width: 100%;
  display: flex;
  justify-content: space-between;
}
.role-radio .el-radio {
  width: 48%;
  margin-right: 0;
  display: flex;
  justify-content: center;
}
/* 选中时的颜色覆盖 */
:deep(.el-radio.is-bordered.is-checked) {
  border-color: #9caf88;
}
:deep(.el-radio__input.is-checked .el-radio__inner) {
  border-color: #9caf88;
  background: #9caf88;
}
:deep(.el-radio__input.is-checked + .el-radio__label) {
  color: #9caf88;
}

/* 提交按钮 */
.submit-btn {
  width: 100%;
  border-radius: 50px;
  font-weight: bold;
  background-color: #9caf88;
  border-color: #9caf88;
  margin-top: 10px;
  transition: all 0.3s;
}
.submit-btn:hover {
  background-color: #4a5c3a;
  border-color: #4a5c3a;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(74, 92, 58, 0.2);
}

/* 切换链接 */
.toggle-box {
  text-align: center;
  margin-top: 25px;
  font-size: 14px;
  color: #888;
}
.toggle-box span {
  cursor: pointer;
  transition: color 0.2s;
}
.toggle-box span:hover {
  color: #9caf88;
  text-decoration: underline;
  font-weight: bold;
}
</style>
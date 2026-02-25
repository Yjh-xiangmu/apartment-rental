import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus' // 引入 Element Plus
import 'element-plus/dist/index.css'   // 引入样式文件
import * as ElementPlusIconsVue from '@element-plus/icons-vue' // 引入所有图标
import './styles/global.css'
const app = createApp(App)

// 自动注册所有图标（这样你在页面里直接用 <User /> 这种标签就行了）
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

app.use(router)
app.use(ElementPlus) // 安装插件
app.mount('#app')
import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import { ElMessage } from 'element-plus'

const app = createApp(App)

// 配置axios
import axios from 'axios'
const axiosInstance = axios.create({
  baseURL: 'http://localhost:3000/api', // 根据实际API地址修改
  timeout: 5000
})

// 全局挂载
app.config.globalProperties.$axios = axiosInstance
app.config.globalProperties.$message = ElMessage

app.use(router)
app.use(ElementPlus)

app.mount('#app')
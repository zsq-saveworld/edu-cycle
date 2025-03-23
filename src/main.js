import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import { ElMessage } from 'element-plus'

// 创建Vue实例
const app = createApp(App)

// 配置axios实例
import axios from 'axios'
const axiosInstance = axios.create({
  baseURL: 'http://localhost:8081/api',  // 确保与后端端口一致
  timeout: 15000,  // 超时时间调整为15秒
  headers: {
    'Content-Type': 'application/json'  // 明确指定默认请求头
  }
})

// 请求拦截器 (处理请求发送前逻辑)
axiosInstance.interceptors.request.use(
  config => {
    // 打印请求日志
    console.log('[AXIOS] 发送请求:', 
      `\nURL: ${config.baseURL}${config.url}`,
      `\nMethod: ${config.method.toUpperCase()}`,
      `\nData:`, config.data)
    
    // 添加JWT Token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    
    return config
  },
  error => {
    console.error('[AXIOS] 请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器 (统一处理响应)
axiosInstance.interceptors.response.use(
  response => {
    console.log('[AXIOS] 响应成功:', {
      url: response.config.url,
      data: response.data
    })
    return response
  },
  error => {
    // 处理不同错误类型
    const errorLog = {
      url: error.config?.url,
      code: error.code || 'N/A',
      status: error.response?.status,
      message: error.message
    }
    console.error('[AXIOS] 响应错误:', errorLog)

    // 统一错误提示
    const errorMessage = error.response?.data?.message || 
      error.message || 
      '网络请求失败，请检查连接'
      
    ElMessage({
      message: errorMessage,
      type: 'error',
      duration: 5000
    })

    // 特殊处理401未授权
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      router.push('/login')
    }

    return Promise.reject(error)
  }
)

// 挂载到Vue实例
app.config.globalProperties.$axios = axiosInstance
app.config.globalProperties.$message = ElMessage

// 加载插件
app.use(router)
app.use(ElementPlus)

// 挂载DOM
app.mount('#app')

// 导出axios实例供其他模块使用（可选）
export default axiosInstance
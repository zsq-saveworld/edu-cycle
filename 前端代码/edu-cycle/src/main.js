import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import { ElMessage, ElLoading } from 'element-plus'
import config from '@/config'  // 导入配置文件

// 添加全局样式解决页面抖动问题
import '@/styles/global.css'  // +++ 新增全局样式导入 +++

const app = createApp(App)

// 配置axios实例
import axios from 'axios'
const axiosInstance = axios.create({
  baseURL: `${config.BASE_URL}${config.API_PREFIX}`,  // 使用配置中的地址
  timeout: 15000,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
    'X-Requested-With': 'XMLHttpRequest'
  }
})

// 全局加载状态控制
let loadingInstance
const showLoading = () => {
  loadingInstance = ElLoading.service({
    lock: true,
    text: '加载中...',
    background: 'rgba(0, 0, 0, 0.7)'
  })
}
const hideLoading = () => loadingInstance?.close()

// 请求拦截器
axiosInstance.interceptors.request.use(config => {
  showLoading()
  
  if (import.meta.env.DEV) {
    console.debug('[AXIOS] 请求发送 =>', {
      method: config.method?.toUpperCase(),
      url: config.url,
      params: config.params,
      data: config.data
    })
  }

  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  
  return config
}, error => {
  hideLoading()
  ElMessage.error('请求配置错误')
  return Promise.reject(error)
})

// 响应拦截器
axiosInstance.interceptors.response.use(
  response => {
    hideLoading()
    
    if (import.meta.env.DEV) {
      console.info('[AXIOS] 响应成功 <=', {
        status: response.status,
        url: response.config.url,
        data: response.data
      })
    }
    
    return response
  },
  error => {
    hideLoading()
    
    const errorContext = {
      code: error.code,
      status: error.response?.status,
      message: error.message,
      url: error.config?.url,
      method: error.config?.method?.toUpperCase()
    }

    let userMessage = '请求处理失败'
    if (error.code === 'ECONNABORTED') {
      userMessage = '请求超时，请检查网络'
    } else if (!error.response) {
      userMessage = '网络连接异常，请检查网络状态'
    } else {
      userMessage = error.response.data?.message || 
                   error.response.statusText || 
                   '服务器返回未知错误'
    }

    switch (error.response?.status) {
      case 400:
        userMessage = error.response.data.message
        break
      case 401:
        localStorage.removeItem('token')
        router.push('/login')
        break
      case 403:
        userMessage = '权限不足，请联系管理员'
        break
      case 500:
        console.error('服务器内部错误:', error.response.data)
        break
    }

    if (error.response?.status !== 400) {
      ElMessage({
        message: userMessage,
        type: 'error',
        duration: 5000,
        showClose: true
      })
    }

    return Promise.reject(error)
  }
)

// 全局挂载
app.config.globalProperties.$axios = axiosInstance
app.config.globalProperties.$message = ElMessage

// 插件加载
app.use(router)
app.use(ElementPlus)

// 挂载应用
app.mount('#app')

export default axiosInstance
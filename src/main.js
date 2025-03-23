import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import { ElMessage, ElLoading } from 'element-plus'

const app = createApp(App)

// 配置axios实例
import axios from 'axios'
const axiosInstance = axios.create({
  baseURL: 'http://localhost:8081/api',  // 后端API基础地址
  timeout: 15000,                        // 超时时间（15秒）
  withCredentials: true,                // 携带跨域凭证
  headers: {
    'Content-Type': 'application/json',  // 默认请求头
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
  
  // 调试日志（开发环境）
  if (import.meta.env.DEV) {
    console.debug('[AXIOS] 请求发送 =>', {
      method: config.method?.toUpperCase(),
      url: config.url,
      params: config.params,
      data: config.data
    })
  }

  // 注入JWT Token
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
    
    // 调试日志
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
    
    // 错误上下文
    const errorContext = {
      code: error.code,
      status: error.response?.status,
      message: error.message,
      url: error.config?.url,
      method: error.config?.method?.toUpperCase()
    }

    // 错误分类处理
    let userMessage = '请求处理失败'
    if (error.code === 'ECONNABORTED') {
      userMessage = '请求超时，请检查网络'
    } else if (!error.response) {
      userMessage = '网络连接异常，请检查网络状态'
    } else {
      // 优先使用后端返回的错误信息
      userMessage = error.response.data?.message || 
                   error.response.statusText || 
                   '服务器返回未知错误'
    }

    // 特殊状态码处理
    switch (error.response?.status) {
      case 400: // 业务逻辑错误（用户未注册/密码错误）
        userMessage = error.response.data.message
        break
      case 401: // 未授权
        localStorage.removeItem('token')
        router.push('/login')
        break
      case 403: // 禁止访问
        userMessage = '权限不足，请联系管理员'
        break
      case 500: // 服务器错误
        console.error('服务器内部错误:', error.response.data)
        break
    }

    // 显示友好提示（排除400状态码的特殊处理）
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
app.config.globalProperties.$axios = axiosInstance  // axios实例
app.config.globalProperties.$message = ElMessage    // 消息组件

// 插件加载
app.use(router)
app.use(ElementPlus)

// 挂载应用
app.mount('#app')

// 导出axios实例（推荐模块化导入使用）
export default axiosInstance
// // src/utils/axios.js
// import axios from 'axios'

// const instance = axios.create({
//   baseURL: 'http://localhost:8081/api', // 根据实际后端地址修改
//   timeout: 10000,
//   withCredentials: true
// })

// // 请求拦截器
// instance.interceptors.request.use(config => {
//   const token = localStorage.getItem('token')
//   if (token) {
//     config.headers.Authorization = `Bearer ${token}`
//   }
//   return config
// })

// // 响应拦截器
// instance.interceptors.response.use(
//   response => response.data,
//   error => {
//     console.error('请求错误:', error)
//     return Promise.reject(error)
//   }
// )

// export default instance
// src/utils/axios.js
import axios from 'axios'
import { ElMessage, ElLoading } from 'element-plus'

// 创建axios实例
const instance = axios.create({
  baseURL: 'http://localhost:8081', // 基础URL不带/api，避免重复
  timeout: 15000,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 全局加载状态控制
let loadingInstance

// 请求拦截器
instance.interceptors.request.use(config => {
  // 显示加载状态（可根据需要调整）
  loadingInstance = ElLoading.service({
    lock: true,
    text: '加载中...',
    background: 'rgba(0, 0, 0, 0.7)'
  })

  // 自动添加API前缀（更灵活）
  if (!config.url.startsWith('/api/')) {  // 注意这里判断的是'/api/'而不是'/api'
    config.url = `/api${config.url.startsWith('/') ? '' : '/'}${config.url}`
  }

  // 注入Token
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }

  // 开发环境日志
  if (process.env.NODE_ENV === 'development') {
    console.log(`[AXIOS] 请求 ${config.method.toUpperCase()} ${config.url}`, {
      params: config.params,
      data: config.data
    })
  }

  return config
}, error => {
  loadingInstance?.close()
  return Promise.reject(error)
})

// 响应拦截器
instance.interceptors.response.use(
  response => {
    loadingInstance?.close()
    
    // 开发环境日志
    if (process.env.NODE_ENV === 'development') {
      console.log(`[AXIOS] 响应 ${response.config.url}`, response.data)
    }

    // 统一处理业务错误码
    if (response.data?.code && response.data.code !== 200) {
      ElMessage.error(response.data.message || '业务处理失败')
      return Promise.reject(response.data)
    }

    return response.data.data || response.data // 统一返回data字段
  },
  error => {
    loadingInstance?.close()
    
    // 错误处理
    let message = '请求失败'
    if (error.response) {
      switch (error.response.status) {
        case 400:
          message = error.response.data?.message || '参数错误'
          break
        case 401:
          message = '登录已过期，请重新登录'
          localStorage.removeItem('token')
          window.location.href = '/login'
          break
        case 403:
          message = '没有操作权限'
          break
        case 404:
          message = `请求地址不存在: ${error.config.url}`
          break
        case 500:
          message = '服务器内部错误'
          break
        default:
          message = `网络错误 (${error.response.status})`
      }
    } else if (error.message.includes('timeout')) {
      message = '请求超时'
    } else if (error.message.includes('Network Error')) {
      message = '网络连接异常'
    }

    ElMessage.error(message)
    console.error('请求错误详情:', error)
    return Promise.reject(error)
  }
)

export default instance
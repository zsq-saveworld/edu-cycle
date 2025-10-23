
const config = {
    BASE_URL: import.meta.env.VITE_BASE_URL || 'http://localhost:6982',
    API_PREFIX: import.meta.env.VITE_API_PREFIX || '/api',
    // 添加OSS基础路径
    OSS_BASE_URL: 'https://edu-cycle.oss-cn-beijing.aliyuncs.com'
}
  
export default config
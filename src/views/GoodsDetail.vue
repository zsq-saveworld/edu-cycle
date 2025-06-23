<script setup>
import config from '@/config'

// 修改卖家头像URL处理方法
const getSellerAvatarUrl = (path) => {
  if (!path) return defaultAvatar
  if (path.startsWith('http')) return path
  // 规范化路径：移除开头的斜杠
  const normalizedPath = path.replace(/^\//, '')
  // 修改：移除路径中的"avatar/"
  return `${config.OSS_BASE_URL}/${normalizedPath}`
}

const fetchSellerInfo = async () => {
  try {
    const response = await axios.get(`${config.API_PREFIX}/user/${goods.value.userId}`)
    const sellerData = response.data || response
    
    sellerInfo.value = {
      avatar: sellerData.avatar 
        ? getSellerAvatarUrl(sellerData.avatar)  // 使用新的头像URL处理方法
        : defaultAvatar,
    }
  } catch (error) {
  }
}
</script>
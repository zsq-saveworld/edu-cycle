<template>
  <div class="profile-container">
    <!-- 头像展示与上传区域 -->
    <div class="avatar-section">
      <!-- 上传组件：包裹头像并添加悬停蒙层 -->
      <el-upload
        class="avatar-uploader"
        action="#"
        :show-file-list="false"
        :auto-upload="false"
        :on-change="handleAvatarChange"
      >
        <!-- 原有头像展示 -->
        <el-avatar 
          :size="120" 
          :src="userForm.avatar ? getAvatarUrl(userForm.avatar) : '@/assets/user.png'"  
        />
        <!-- 新增上传提示蒙层 -->
        <div class="upload-mask">
          <el-icon><Camera /></el-icon>
        </div>
      </el-upload>
    </div>

    <!-- 信息编辑表单（保持原有结构不变） -->
    <el-form 
      :model="userForm" 
      label-width="80px"
      class="info-form"
      ref="formRef"
    >
      <!-- 原有表单项保持不变 -->
      <el-form-item label="昵称">
        <el-input 
          v-model="userForm.nickname"
          placeholder="请输入昵称"
        />
      </el-form-item>

      <el-form-item label="性别">
        <el-select 
          v-model="userForm.gender"
          placeholder="请选择"
        >
          <el-option :value="0" label="保密" />
          <el-option :value="1" label="男" />
          <el-option :value="2" label="女" />
        </el-select>
      </el-form-item>

      <el-form-item label="生日">
        <el-date-picker
          v-model="userForm.birthday"
          type="date"
          placeholder="选择日期"
          value-format="YYYY-MM-DD"
        />
      </el-form-item>
      <el-form-item label="宿舍">
  <el-select 
    v-model="userForm.dorm" 
    placeholder="请选择宿舍"
    clearable
  >
    <el-option-group
      v-for="group in dormOptions"
      :key="group.label"
      :label="group.label"
    >
      <el-option
        v-for="item in group.options"
        :key="item.value"
        :label="item.label"
        :value="item.value"
      />
    </el-option-group>
  </el-select>
</el-form-item>

      <el-form-item label="个性签名">
        <el-input
          v-model="userForm.bio"
          type="textarea"
          :autosize="{ minRows: 2 }"
          placeholder="介绍一下自己吧~"
        />
      </el-form-item>

      <div class="action-buttons">
        <el-button type="primary" @click="submitForm">保存</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from '@/utils/axios'
// 新增图标导入
import { Camera } from '@element-plus/icons-vue'
import config from '@/config'

// 修改头像URL处理方法
const getAvatarUrl = (path) => {
  if (!path) return '@/assets/user.png'
  if (path.startsWith('http')) return path
  // 规范化路径：移除开头的斜杠
  const normalizedPath = path.replace(/^\//, '')
  return `${config.OSS_BASE_URL}/${normalizedPath}`
}

const userForm = ref({
  nickname: '',
  gender: 0,
  birthday: '',
  bio: '',
  avatar: '',
  dorm:'北苑一舍'
})

const formRef = ref(null)

// 新增头像上传处理逻辑
const handleAvatarChange = async (file) => {
  // 文件格式验证
  if (!['image/jpeg', 'image/png'].includes(file.raw.type)) {
    ElMessage.error('仅支持 JPG/PNG 格式')
    return
  }
  
  // 创建表单数据对象
  const formData = new FormData()
  formData.append('avatar', file.raw)

  try {
    // 调用上传接口
    const res = await axios.post('/api/user/avatar', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    // 更新本地头像路径（假设接口返回完整URL）
    userForm.value.avatar = res.url
    // 上传成功后刷新页面
    window.location.reload()
  } catch (error) {
    console.error('头像上传失败:', error)
    ElMessage.error('头像上传失败')
  }
}

// 保持原有数据加载逻辑不变
const loadUserInfo = async () => {
  try {
    const res = await axios.get('/api/user/info')
    console.log('用户信息响应:', res)
    
    const userData = res.data?.data || res.data || res
    
    userForm.value = {
      nickname: userData.nickname || '',
      gender: userData.gender || 0,
      birthday: userData.birthday || '',
      bio: userData.bio || '',
      dorm: userData.dorm || '北苑一舍',
      avatar: userData.avatar || '@/assets/user.png'
    }
    
    console.log('表单数据:', userForm.value)
  } catch (error) {
    console.error('获取用户信息失败:', error)
    ElMessage.error('获取用户信息失败')
  }
}

// 保持原有提交逻辑不变
const submitForm = async () => {
  try {
    await axios.put('/api/user/info', userForm.value)
    ElMessage.success('修改成功')
    await loadUserInfo()
  } catch (error) {
    console.error('修改失败:', error)
    ElMessage.error('修改失败')
  }
}

onMounted(() => {
  loadUserInfo()
})

const dormOptions = ref([
  {
    label: '北苑',
    options: [
      { value: '北苑一舍', label: '北苑一舍' },
      { value: '北苑二舍', label: '北苑二舍' },
      { value: '北苑三舍', label: '北苑三舍' },
      { value: '北苑四舍', label: '北苑四舍' },
      { value: '北苑五舍', label: '北苑五舍' },
      { value: '北苑六舍', label: '北苑六舍' },
      { value: '北苑七舍', label: '北苑七舍' },
      { value: '北苑八舍', label: '北苑八舍' },
      { value: '北苑九舍', label: '北苑九舍' },
      { value: '北苑十舍', label: '北苑十舍' }
    ]
  },
  {
    label: '南苑',
    options: [
      { value: '南苑一舍', label: '南苑一舍' },
      { value: '南苑二舍', label: '南苑二舍' },
      { value: '南苑三舍', label: '南苑三舍' },
      { value: '南苑四舍', label: '南苑四舍' },
      { value: '南苑五舍', label: '南苑五舍' }
    ]
  }
])
</script>

<style scoped>
.profile-container {
  max-width: 800px;
  margin: 20px auto;
  padding: 30px;
}

.avatar-section {
  text-align: center;
  margin-bottom: 30px;
}

.info-form {
  margin-top: 20px;
}

.action-buttons {
  margin-top: 30px;
  text-align: center;
}

.avatar-uploader {
  position: relative;
  display: inline-block;
  cursor: pointer;
}

.upload-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0,0,0,0.5);
  border-radius: 50%;
  opacity: 0;
  transition: opacity 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.avatar-uploader:hover .upload-mask {
  opacity: 1;
}
</style>
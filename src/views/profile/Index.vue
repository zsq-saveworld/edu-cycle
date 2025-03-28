<template>
  <div class="profile-container">
    <!-- 头像展示 -->
    <div class="avatar-section">
      <el-avatar :size="120" :src="userForm.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
    </div>

    <!-- 信息编辑表单 -->
    <el-form 
      :model="userForm" 
      label-width="80px"
      class="info-form"
      ref="formRef"
    >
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

const userForm = ref({
  nickname: '',
  gender: 0,
  birthday: '',
  bio: '',
  avatar: ''
})

const formRef = ref(null)

// 加载用户数据（根据头部组件的API调整）
const loadUserInfo = async () => {
  try {
    const res = await axios.get('/api/user/info')
    console.log('用户信息响应:', res) // 调试用
    
    // 根据实际API响应结构调整
    const userData = res.data?.data || res.data || res
    
    // 确保所有字段都有值
    userForm.value = {
      nickname: userData.nickname || '',
      gender: userData.gender || 0,
      birthday: userData.birthday || '',
      bio: userData.bio || '',
      avatar: userData.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
    }
    
    console.log('表单数据:', userForm.value) // 调试用
  } catch (error) {
    console.error('获取用户信息失败:', error)
    ElMessage.error('获取用户信息失败')
  }
}

// 提交修改
const submitForm = async () => {
  try {
    await axios.put('/api/user/info', userForm.value)
    ElMessage.success('修改成功')
    await loadUserInfo() // 重新加载确保数据一致
  } catch (error) {
    console.error('修改失败:', error)
    ElMessage.error('修改失败')
  }
}

onMounted(() => {
  loadUserInfo()
})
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
</style>
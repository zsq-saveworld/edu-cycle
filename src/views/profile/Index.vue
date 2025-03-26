<template>
    <div class="profile-container">
      <!-- 头像展示 -->
      <div class="avatar-section">
        <el-avatar :size="120" :src="userInfo.avatar" />
      </div>
  
      <!-- 信息展示/编辑表单 -->
      <el-form 
        :model="userForm" 
        label-width="80px"
        class="info-form"
        ref="formRef"
      >
        <el-form-item label="昵称">
          <el-input 
            v-model="userForm.nickname"
            :readonly="!isEditing"
            placeholder="请输入昵称"
          />
        </el-form-item>
  
        <el-form-item label="性别">
          <el-select 
            v-model="userForm.gender"
            :disabled="!isEditing"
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
            :disabled="!isEditing"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
  
        <el-form-item label="个性签名">
          <el-input
            v-model="userForm.bio"
            type="textarea"
            :autosize="{ minRows: 2 }"
            :readonly="!isEditing"
            placeholder="介绍一下自己吧~"
          />
        </el-form-item>
  
        <div class="action-buttons">
          <el-button 
            v-if="!isEditing"
            type="primary"
            @click="startEditing"
          >
            修改信息
          </el-button>
          
          <template v-else>
            <el-button @click="cancelEditing">取消</el-button>
            <el-button type="primary" @click="submitForm">保存</el-button>
          </template>
        </div>
      </el-form>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted } from 'vue'
  import { ElMessage } from 'element-plus'
  import axios from '@/utils/axios'
  
  const userInfo = ref({})
  const userForm = ref({})
  const isEditing = ref(false)
  const formRef = ref(null)
  
  // 加载用户数据
  const loadUserInfo = async () => {
    try {
      const res = await axios.get('/api/user/info')
      userInfo.value = res.data
      Object.assign(userForm.value, res.data)
    } catch (error) {
      ElMessage.error('获取用户信息失败')
    }
  }
  
  // 进入编辑模式
  const startEditing = () => {
    isEditing.value = true
  }
  
  // 取消编辑
  const cancelEditing = () => {
    isEditing.value = false
    Object.assign(userForm.value, userInfo.value)
  }
  
  // 提交修改
  const submitForm = async () => {
    try {
      await axios.put('/api/user/info', userForm.value)
      ElMessage.success('修改成功')
      await loadUserInfo()
      isEditing.value = false
    } catch (error) {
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
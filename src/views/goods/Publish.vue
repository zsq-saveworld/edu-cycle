<template>
  <div class="publish-container">
    <el-card class="publish-card">
      <template #header>
        <div class="card-header">
          <span>发布新商品</span>
        </div>
      </template>
      
      <el-form 
        ref="formRef" 
        :model="form" 
        label-width="100px" 
        :rules="rules"
        @submit.prevent="submitForm"
      >
        <!-- 发布人信息 -->
        <el-form-item label="发布人">
          <el-input v-model="userInfo.nickname" disabled />
        </el-form-item>
        
        <!-- 发布时间 -->
        <el-form-item label="发布时间">
          <el-input v-model="currentTime" disabled />
        </el-form-item>
        
        <!-- 商品分类 -->
        <el-form-item label="商品分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类">
            <el-option
              v-for="item in categories"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        
        <!-- 商品描述 -->
        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入商品详细描述"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <!-- 价格 -->
        <el-form-item label="价格" prop="price">
          <el-input-number 
            v-model="form.price" 
            :min="0" 
            :precision="2" 
            :step="1"
            controls-position="right"
          />
          <span class="price-unit">元</span>
        </el-form-item>
        
        <!-- 折扣价 -->
        <el-form-item 
          label="折扣价" 
          prop="discountPrice"
          :rules="[
            {
              validator: validateDiscountPrice,
              trigger: 'change'
            }
          ]"
        >
          <el-input-number 
            v-model="form.discountPrice" 
            :min="0" 
            :precision="2" 
            :step="1"
            controls-position="right"
          />
          <span class="price-unit">元</span>
        </el-form-item>
        
        <!-- 商品状况 -->
        <el-form-item label="商品状况" prop="condition">
          <el-select v-model="form.condition" placeholder="请选择商品状况">
            <el-option label="全新" value="new" />
            <el-option label="几乎全新" value="like_new" />
            <el-option label="轻微使用痕迹" value="lightly_used" />
            <el-option label="明显使用痕迹" value="used" />
          </el-select>
        </el-form-item>
        
        <!-- 图片上传 -->
        <el-form-item label="商品图片" prop="images">
          <el-upload
            v-model:file-list="fileList"
            action="#"
            list-type="picture-card"
            :auto-upload="false"
            :on-change="handleChange"
            :on-remove="handleRemove"
            :multiple="true"
            :limit="5"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">
                最多上传5张图片，单张不超过2MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
        
        <!-- 提交按钮 -->
        <el-form-item>
          <el-button type="primary" @click="submitForm">发布商品</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from '@/utils/axios'
import config from '@/config'

// 表单引用
const formRef = ref()

// 表单数据
const form = reactive({
  category: '',
  description: '',
  price: 0,
  discountPrice: null,
  condition: '',
  images: []
})

// 文件列表
const fileList = ref([])

// 表单验证规则
const rules = reactive({
  category: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  description: [{ required: true, message: '请输入商品描述', trigger: 'blur' }],
  price: [{ required: true, message: '请输入商品价格', trigger: 'blur' }],
  condition: [{ required: true, message: '请选择商品状况', trigger: 'change' }],
  images: [{ 
    validator: (rule, value, callback) => {
      if (fileList.value.length === 0) {
        callback(new Error('请上传至少一张图片'))
      } else if (fileList.value.length > 5) {
        callback(new Error('最多上传5张图片'))
      } else {
        callback()
      }
    },
    trigger: 'change'
  }]
})

// 商品分类选项
const categories = [
  { value: 'digital', label: '数码产品' },
  { value: 'book_toy', label: '书籍玩具' },
  { value: 'beauty', label: '美妆个护' },
  { value: 'clothing', label: '服装鞋帽' },
  { value: 'others', label: '其他' }
]

// 用户信息
const userInfo = ref({
  nickname: '加载中...'
})

// 在组件挂载时获取用户信息
onMounted(async () => {
  try {
    const response = await axios.get(`${config.API_PREFIX}/user/info`)
    userInfo.value.nickname = response.data?.nickname || response.nickname || '未知用户'
  } catch (error) {
    console.error('获取用户信息失败:', error)
    userInfo.value.nickname = '未知用户'
  }
})

// 当前时间
const currentTime = computed(() => {
  return new Date().toLocaleString()
})

// 处理文件变化
const handleChange = (file, files) => {
  // 检查文件大小
  if (file.raw.size > 2 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过2MB')
    return false
  }
  
  // 检查文件类型
  const validTypes = ['image/jpeg', 'image/png', 'image/webp']
  if (!validTypes.includes(file.raw.type)) {
    ElMessage.error('只能上传JPG/PNG/WEBP格式的图片')
    return false
  }
  
  fileList.value = files
  form.images = files
  return true
}

// 处理文件移除
const handleRemove = (file, files) => {
  fileList.value = files
  form.images = files
}

// 验证折扣价
const validateDiscountPrice = (rule, value, callback) => {
  if (value === null || value === undefined || value === '') {
    callback()
  } else if (value > form.price) {
    callback(new Error('折扣价不能大于原价'))
  } else {
    callback()
  }
}

// 提交表单
const submitForm = async () => {
  try {
    // 验证表单
    await formRef.value.validate()
    
    // 检查折扣价是否大于原价
    if (form.discountPrice !== null && form.discountPrice > form.price) {
      try {
        await ElMessageBox.confirm(
          '折扣价大于原价，确定要继续提交吗？',
          '提示',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
      } catch (cancel) {
        // 用户点击了取消，不提交表单
        return
      }
    }

    const formData = new FormData()
    formData.append('goods', new Blob([JSON.stringify({
      category: form.category,
      description: form.description,
      price: form.price,
      discountPrice: form.discountPrice,
      condition: form.condition
    })], { type: 'application/json' }))
    
    fileList.value.forEach(file => {
      if (file.raw) {
        formData.append('images', file.raw)
      }
    })

    const response = await axios.post(`${config.API_PREFIX}/goods/publish`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })

    ElMessage.success('商品发布成功')
    resetForm()
  } catch (error) {
    if (error.response?.status === 400) {
      ElMessage.error('商品发布失败: ' + (error.response?.data?.message || error.message))
    } else if (!error.message.includes('validation failed')) {
      ElMessage.error('商品发布失败: ' + (error.response?.data?.message || error.message))
    }
    console.error('发布商品错误:', error)
  }
}

// 重置表单
const resetForm = () => {
  formRef.value.resetFields()
  form.category = ''
  form.description = ''
  form.price = 0
  form.discountPrice = null
  form.condition = ''
  fileList.value = []
}
</script>

<style scoped>
.publish-container {
  padding: 20px;
}

.publish-card {
  max-width: 800px;
  margin: 0 auto;
}

.card-header {
  font-size: 18px;
  font-weight: bold;
}

.price-unit {
  margin-left: 10px;
  color: #666;
}

:deep(.el-upload) {
  width: 100px;
  height: 100px;
  line-height: 100px;
}

:deep(.el-upload-list__item) {
  width: 100px;
  height: 100px;
}

:deep(.el-upload__tip) {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}
</style>
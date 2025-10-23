<template>
  <div class="publish-container">
    <el-card class="publish-card">
      <template #header>
        <div class="card-header">
          <span>编辑商品</span>
        </div>
      </template>

      <el-form 
        ref="formRef" 
        :model="form" 
        label-width="100px" 
        :rules="rules"
        v-loading="loading"
      >
        <!-- 基本信息 -->
        <el-form-item label="商品分类" prop="category">
          <el-select 
            v-model="form.category" 
            placeholder="请选择分类"
            :disabled="form.status !== 'ON_SALE'"
          >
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
            :disabled="form.status !== 'ON_SALE'"
          />
        </el-form-item>

        <!-- 价格信息 -->
        <el-form-item label="商品价格" prop="price">
          <el-input-number 
            v-model="form.price" 
            :min="0" 
            :precision="2" 
            :step="1"
            controls-position="right"
            :disabled="form.status !== 'ON_SALE'"
          />
          <span class="price-unit">元</span>
        </el-form-item>

        <el-form-item label="折扣价格">
          <el-input-number 
            v-model="form.discountPrice" 
            :min="0" 
            :precision="2" 
            :step="1"
            controls-position="right"
            :disabled="form.status !== 'ON_SALE'"
          />
          <span class="price-unit">元</span>
        </el-form-item>

        <!-- 商品状况 -->
        <el-form-item label="商品状况" prop="condition">
          <el-select 
            v-model="form.condition" 
            placeholder="请选择商品状况"
            :disabled="form.status !== 'ON_SALE'"
          >
            <el-option label="全新" value="new" />
            <el-option label="几乎全新" value="like_new" />
            <el-option label="轻微使用痕迹" value="lightly_used" />
            <el-option label="明显使用痕迹" value="used" />
          </el-select>
        </el-form-item>

        <!-- 图片上传 -->
        <el-form-item label="商品图片">
          <div class="image-tip" v-if="form.status !== 'ON_SALE'">
            <el-alert type="warning" show-icon>
              商品{{ statusTextMap[form.status] }}状态下不可修改图片
            </el-alert>
          </div>
          <div class="image-upload-container">
            <!-- 现有图片（当有新图片上传时隐藏） -->
            <div class="existing-images" v-if="fileList.length > 0 && !hasNewImages">
              <div class="image-preview" v-for="(file, index) in fileList" :key="file.uid || index">
                <img :src="file.url" alt="商品图片" />
              </div>
            </div>
            
            <!-- 上传组件 -->
            <el-upload
              v-model:file-list="newFileList"
              action="#"
              list-type="picture-card"
              :auto-upload="false"
              :on-change="handleChange"
              :on-remove="handleRemove"
              multiple
              :disabled="form.status !== 'ON_SALE'"
              :show-file-list="true"
            >
              <template #trigger>
                <el-button 
                  v-if="hasNewImages" 
                  type="text" 
                  size="small" 
                  :icon="Plus" 
                  class="add-more-button"
                />
                <el-button v-else type="primary" size="small">
                  {{ fileList.length > 0 ? '重新上传图片' : '上传图片' }}
                </el-button>
              </template>
            </el-upload>
            
            <!-- 提示信息 -->
            <div class="replace-tip" v-if="fileList.length > 0 && !hasNewImages">
              <el-alert type="info" show-icon :closable="false">
                上传新图片将替换现有图片
              </el-alert>
            </div>
          </div>
        </el-form-item>

        <!-- 操作按钮 -->
        <el-form-item>
          <el-button 
            type="primary" 
            @click="submitForm"
            :disabled="form.status !== 'ON_SALE'"
          >
            保存修改
          </el-button>
          <el-button @click="goBack">返回列表</el-button>

          <!-- 下架按钮（仅在出售中状态显示） -->
          <el-button
            v-if="form.status === 'ON_SALE'"
            type="danger"
            @click="handleSold"
            class="right-button"
          >
            下架商品
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from '@/utils/axios'
import { useRoute, useRouter } from 'vue-router'
import config from '@/config'

const route = useRoute()
const router = useRouter()

// 商品状态映射
const statusTextMap = {
  ON_SALE: '出售中',
  TRADING: '交易中',
  SOLD: '已下架'
}

// 表单数据
const form = reactive({
  goodsId: null,
  category: '',
  description: '',
  price: 0,
  discountPrice: null,
  condition: '',
  status: ''
})

// 原始商品数据
const goodsData = ref({})

// 加载状态
const loading = ref(true)

// 文件列表
const fileList = ref([]) // 现有图片
const newFileList = ref([]) // 新上传的图片
const hasNewImages = computed(() => newFileList.value.length > 0)

// 商品分类选项
const categories = [
  { value: 'digital', label: '数码产品' },
  { value: 'book_toy', label: '书籍玩具' },
  { value: 'beauty', label: '美妆个护' },
  { value: 'clothing', label: '服装鞋帽' },
  { value: 'others', label: '其他' }
]

// 表单验证规则
const rules = reactive({
  category: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  description: [{ required: true, message: '请输入商品描述', trigger: 'blur' }],
  price: [{ required: true, message: '请输入商品价格', trigger: 'blur' }],
  condition: [{ required: true, message: '请选择商品状况', trigger: 'change' }]
})

// 获取商品详情
const fetchGoodsDetail = async () => {
  try {
    loading.value = true
    const response = await axios.get(`${config.API_PREFIX}/goods/${route.params.id}`)
    
    // 填充表单数据
    Object.assign(form, {
      goodsId: response.goodsId,
      category: response.category,
      description: response.description,
      price: response.price,
      discountPrice: response.discountPrice,
      condition: response.condition,
      status: response.status
    })
    
    // 保存原始数据
    goodsData.value = response
    
    // 处理图片 - 添加路径规范化
    if (response.images && response.images.length > 0) {
      fileList.value = response.images.map((path, index) => {
        // 如果路径已经是完整URL，直接使用
        if (path.startsWith('http')) {
          return {
            uid: index,
            name: `image-${index}.jpg`,
            url: path
          }
        }
        // 否则规范化路径并拼接OSS基础URL
        const normalizedPath = path.replace(/^\//, '')
        return {
          uid: index,
          name: `image-${index}.jpg`,
          url: `${config.OSS_BASE_URL}/goods/${normalizedPath}`
        }
      })
    }
    
  } catch (error) {
    ElMessage.error('获取商品详情失败: ' + (error.response?.data?.message || error.message))
    console.error('获取商品详情错误:', error)
  } finally {
    loading.value = false
  }
}

// 处理文件变化
const handleChange = (file, files) => {
  newFileList.value = files
}

// 处理文件移除
const handleRemove = (file, files) => {
  newFileList.value = files
}

// 提交表单
const submitForm = async () => {
  try {
    loading.value = true
    
    const formData = new FormData()
    formData.append('goods', new Blob([JSON.stringify({
      goodsId: form.goodsId,
      category: form.category,
      description: form.description,
      price: form.price,
      discountPrice: form.discountPrice,
      condition: form.condition
    })], { type: 'application/json' }))
    
    // 如果有新图片上传，则上传它们（这将替换现有图片）
    if (newFileList.value.length > 0) {
      newFileList.value.forEach(file => {
        if (file.raw) {
          formData.append('images', file.raw)
        }
      })
    }
    
    await axios.put(`${config.API_PREFIX}/goods/update`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    ElMessage.success('商品更新成功')
    router.push('/home/goods/list')
  } catch (error) {
    ElMessage.error('商品更新失败: ' + (error.response?.data?.message || error.message))
    console.error('商品更新错误:', error)
  } finally {
    loading.value = false
  }
}

// 下架商品
const handleSold = async () => {
  try {
    await ElMessageBox.confirm('确定要下架该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await axios.put(`${config.API_PREFIX}/goods/status/${form.goodsId}`, {
      status: 'SOLD'
    }, {
      headers: {
        'Content-Type': 'application/json'
      }
    })
    
    ElMessage.success('商品已下架')
    router.push('/home/goods/list')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败: ' + (error.response?.data?.message || error.message))
      console.error('下架商品错误:', error)
    }
  }
}

// 返回列表
const goBack = () => {
  router.push('/home/goods/list')
}

onMounted(() => {
  fetchGoodsDetail()
})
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
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
}

.price-unit {
  margin-left: 10px;
  color: #666;
}

.image-tip {
  margin-bottom: 15px;
}

.right-button {
  float: right;
}

.image-upload-container {
  margin-top: 10px;
}

.existing-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 15px;
}

.image-preview {
  width: 100px;
  height: 100px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  overflow: hidden;
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.replace-tip {
  margin-top: 10px;
  margin-bottom: 15px;
}

.add-more-button {
  background: transparent !important;
  border: none !important;
  font-size: 18px;
  color: #409eff;
  padding: 8px;
}

.add-more-button:hover {
  color: #66b1ff;
}

:deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 100px;
  height: 100px;
}

:deep(.el-upload) {
  width: auto;
  height: auto;
  line-height: normal;
}

:deep(.el-upload-list__item) {
  width: 100px;
  height: 100px;
}

:deep(.el-upload-list--picture-card) {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
</style>
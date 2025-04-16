<template>
  <el-dialog 
    v-model="visible" 
    title="填写购买信息"
    width="600px"
    class="purchase-dialog"
  >
    <el-form 
      ref="formRef"
      :model="form" 
      label-width="100px"
      label-position="top"
      :rules="rules"
    >
      <el-form-item label="联系电话" prop="phone">
        <el-input 
          v-model="form.phone" 
          placeholder="请输入11位手机号码"
          size="large"
          clearable
        >
          <template #prefix>
            <el-icon><Iphone /></el-icon>
          </template>
        </el-input>
      </el-form-item>

      <el-form-item label="约定地点" prop="dorm">
        <el-input
          v-model="form.dorm"
          placeholder="例如：南苑3栋快递站、图书馆前坪等"
          size="large"
          clearable
        >
          <template #prefix>
            <el-icon><Location /></el-icon>
          </template>
        </el-input>
      </el-form-item>

      <el-form-item label="备注信息">
        <el-input
          v-model="form.remark"
          type="textarea"
          :rows="4"
          placeholder="可填写特殊时间要求或其他注意事项"
          maxlength="100"
          show-word-limit
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false" size="large">取消</el-button>
        <el-button 
          type="primary" 
          @click="submit"
          size="large"
          :loading="submitting"
        >
          立即下单
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'
import axios from '@/utils/axios'
import { ElMessage } from 'element-plus'
import { Iphone, Location } from '@element-plus/icons-vue'

const emit = defineEmits(['success'])
const visible = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const goodsPrice = ref(0)

const form = ref({
  goodsId: null,
  phone: '',
  dorm: '',
  remark: ''
})

const rules = {
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  dorm: [
    { required: true, message: '请填写约定交易地点', trigger: 'blur' }
  ]
}

const open = (goodsId, price) => {
  form.value = {
    goodsId,
    phone: '',
    dorm: '',
    remark: ''
  }
  goodsPrice.value = price
  visible.value = true
}

const submit = async () => {
  try {
    submitting.value = true; // 开启加载状态
    
    const response = await axios.post('/api/orders', {
      goodsId: form.value.goodsId,
      phone: form.value.phone,
      dorm: form.value.dorm,
      remark: form.value.remark
    });

    // 明确检查成功状态码
    if (response.status === 200 || response.data.code === 'SUCCESS') {
      ElMessage.success(response.data.message || '下单成功');
      emit('success'); // 通知父组件刷新数据
      visible.value = false; // 关闭弹窗
    } else {
      throw new Error(response.data.message || '下单失败');
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || error.message);
  } finally {
    submitting.value = false; // 无论成功失败都关闭加载状态
  }
}

defineExpose({ open })
</script>


<style scoped>
.purchase-dialog {
  :deep(.el-dialog__body) {
    padding: 20px 30px;
  }
  
  .el-form-item {
    margin-bottom: 22px;
    
    :deep(.el-form-item__label) {
      font-weight: 500;
      color: #606266;
      padding-bottom: 8px;
    }
  }
  
  .dialog-footer {
    padding-top: 16px;
    text-align: right;
    
    .el-button {
      width: 120px;
    }
  }
}

/* 响应式调整 */
@media (max-width: 768px) {
  .purchase-dialog {
    width: 90% !important;
    
    :deep(.el-dialog__body) {
      padding: 15px;
    }
    
    .el-form-item {
      margin-bottom: 18px;
    }
    
    .dialog-footer .el-button {
      width: 100px;
    }
  }
}
</style>
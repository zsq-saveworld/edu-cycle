<template>
    <div class="faq-container">
      <el-button 
        type="text" 
        class="back-btn" 
        @click="$router.go(-1)"
      >
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
      
      <el-card class="faq-card">
        <h1 class="faq-title">常见问题解答</h1>
        
        <div class="faq-section" v-for="(section, index) in faqData" :key="index">
          <h2 class="section-title">{{ section.title }}</h2>
          
          <div class="question-item" v-for="(item, idx) in section.items" :key="idx">
            <div class="question">
              <span class="q-mark">Q：</span>
              <strong>{{ item.question }}</strong>
            </div>
            <div class="answer">
              <span class="a-mark">A：</span>
              <div v-html="item.answer"></div>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </template>
  
  <script setup>
  import { ArrowLeft } from '@element-plus/icons-vue'
  
  const faqData = [
    {
      title: '基础使用类',
      items: [
        {
          question: '如何注册账号？',
          answer: '点击右上角"注册"按钮，使用手机号注册，注册后即可发布商品和购买。'
        },
        {
          question: '为什么无法购买商品？',
          answer: '可能用户没有进行登录，点击右上角进行"登录"'
        }
      ]
    },
    {
      title: '交易流程类',
      items: [
        {
          question: '如何购买商品？',
          answer: `
            <ol>
              <li>浏览商品 → 点击"立即购买"</li>
              <li>填写收货信息（仅用于联系，实际线下交易）</li>
              <li>线下完成交易后，请务必在APP点击"确认收货"</li>
            </ol>
          `
        },
        {
          question: '交易时需要注意什么？',
          answer: `
            • 建议选择校园内公共场所交易<br>
            • 确认商品与描述一致后再付款<br>
            • 系统仅记录交易信息，不处理资金担保
          `
        }
      ]
    },
    {
      title: '商品发布类',
      items: [
        {
          question: '为什么我只能上传5张图片？',
          answer: '为保证平台流畅性，我们限制单商品5张图片（建议：1张主图+4张细节图），请精选展示商品关键信息。'
        },
        {
          question: '修改商品为什么要重新上传所有图片？',
          answer: '因技术架构设计，图片修改需全量更新。建议先保存好原图再编辑，我们后续会优化此体验。'
        }
      ]
    },
    {
      title: '商家功能类',
      items: [
        {
          question: '商家后台能看到哪些数据？',
          answer: `
            ✓ 商品总浏览量<br>
            ✓ 历史订单总数<br>
            ✓ 近30天成交额<br>
            ✓ 各品类销售占比图<br>
            ✓ 最近10笔订单详情
          `
        },
        {
          question: '交易成功后款项如何结算？',
          answer: '本平台为线下交易系统，款项由买卖双方自行结算。平台仅提供交易信息记录服务。'
        }
      ]
    },
    {
      title: '账号安全类',
      items: [
        {
          question: '如何修改个人信息？',
          answer: '点击右上角头像 → "个人中心" → 可修改：<br>• 头像（支持JPG/PNG，小于2MB）<br>• 昵称<br>• 联系方式<br>• 宿舍<br>• 生日'
        },
        {
          question: '为什么我的商品被下架了？',
          answer: `
            可能原因：<br>
            • 包含违禁品信息（如电器、食品等）<br>
            • 图片含有联系方式<br>
            • 商品已经卖出<br>
            • 重复发布相同商品
          `
        }
      ]
    },
    {
      title: '特色功能类',
      items: [
        {
          question: '如何快速卖出商品？',
          answer: `
            技巧：<br>
            • 拍摄清晰实物图（建议使用纯色背景）<br>
            • 详细描述商品状态（如"9成新，2023年购入"）<br>
            • 合理定价（可参考平台同类商品）
          `
        }
      ]
    }
  ]
  </script>
  
  <style scoped>
  .faq-container {
    max-width: 1200px;
    margin: 20px auto;
    padding: 20px;
  }
  
  .back-btn {
    margin-bottom: 20px;
    font-size: 16px;
  }
  
  .faq-card {
    border-radius: 12px;
    padding: 30px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }
  
  .faq-title {
    text-align: center;
    margin-bottom: 40px;
    color: #303133;
    font-size: 28px;
  }
  
  .section-title {
    margin: 30px 0 20px;
    padding-bottom: 10px;
    border-bottom: 1px solid #eee;
    color: #409eff;
    font-size: 22px;
  }
  
  .question-item {
    margin-bottom: 25px;
    background: #f8fafc;
    border-radius: 8px;
    padding: 15px 20px;
  }
  
  .question {
    margin-bottom: 10px;
    font-size: 16px;
    color: #303133;
  }
  
  .answer {
    font-size: 15px;
    color: #606266;
    line-height: 1.6;
  }
  
  .q-mark, .a-mark {
    font-weight: bold;
    color: #f56c6c;
    margin-right: 5px;
  }
  
  .a-mark {
    color: #67c23a;
  }
  
  @media (max-width: 768px) {
    .faq-container {
      padding: 10px;
    }
    
    .faq-card {
      padding: 20px 15px;
    }
    
    .faq-title {
      font-size: 24px;
      margin-bottom: 30px;
    }
    
    .section-title {
      font-size: 20px;
    }
  }
  </style>
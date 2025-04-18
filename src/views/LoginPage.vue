<template>
  <div class="login-container">
    <!-- 左侧图片区域 (70%) -->
    <div class="login-image">
      <img src="/src/assets/cs.jpg" alt="背景图" class="bg-image" />
    </div>
    
    <!-- 右侧登录表单区域 (30%) -->
    <div class="login-form">
      <div class="form-wrapper">
        <!-- Logo和标题 -->
        <div class="logo-container">
          <img src="@/assets/logo.png" alt="校易淘" class="logo" />
          <span class="logo-text">校易淘</span>
        </div>
        
        <h2>欢迎回来</h2>
        <p class="subtitle">请登录您的账户</p>
        
        <form @submit.prevent="handleLogin">
          <div class="form-group">
            <label for="username">账号</label>
            <input 
              id="username"
              type="text" 
              v-model.trim="username" 
              required
              placeholder="请输入您的账号"
            />
          </div>
          
          <div class="form-group">
            <label for="password">密码</label>
            <input 
              id="password"
              type="password" 
              v-model.trim="password" 
              required
              placeholder="请输入您的密码"
            />
          </div>
          
          <button 
            type="submit" 
            :disabled="isLoading"
            :class="{ 'loading': isLoading }"
          >
            <span v-if="!isLoading">登录</span>
            <span v-else class="loading-text">
              <span class="loading-dots">.</span>
              <span class="loading-dots">.</span>
              <span class="loading-dots">.</span>
            </span>
          </button>
        </form>
        
        <div class="register-link">
          还没有账号？<a href="#" @click.prevent="goToRegister">立即注册</a>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import '@/css/login.css'
export default {
  name: 'LoginPage',
  data() {
    return {
      username: '',
      password: '',
      isLoading: false
    };
  },
  methods: {
    async handleLogin() {
      if (!this.username || !this.password) {
        this.$message.warning('请输入用户名和密码')
        return
      }

      this.isLoading = true
      try {
        const response = await this.$axios.post('/auth/login', {
          username: this.username,
          password: this.password
        })

        if (response.data.code !== 200) {
          this.$message.error(response.data.message || '登录失败')
          return
        }

        const token = response.data.data?.token
        if (token) {
          localStorage.setItem('token', token)
          this.$message.success('登录成功，正在跳转...')
          setTimeout(() => {
            this.$router.push('/shopping')
          }, 1500)
        } else {
          this.$message.error('令牌获取失败')
        }
      } catch (error) {
        if (error.response) {
          const errorData = error.response.data
          if (errorData.code === 400) {
            this.$message.error(errorData.message)
          } else {
            this.$message.error(errorData.message || `请求错误：${error.response.status}`)
          }
        } else if (error.request) {
          this.$message.error('网络连接异常，请检查网络')
        } else {
          this.$message.error('请求配置错误：' + error.message)
        }
      } finally {
        this.isLoading = false
      }
    },
    goToRegister() {
      this.$router.push('/register')
    }
  }
}
</script>


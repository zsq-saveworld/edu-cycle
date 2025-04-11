<template>
  <div class="page-container">
    <div class="wrapper">
      <form @submit.prevent="handleLogin">
        <h2>登录</h2>
        <div class="input-filed">
          <input 
            type="text" 
            v-model.trim="username" 
            required
            placeholder=" "
          />
          <label>请输入账号</label>
        </div>
        <div class="input-filed">
          <input 
            type="password" 
            v-model.trim="password" 
            required
            placeholder=" "
          />
          <label>请输入密码</label>
        </div>
        <button 
          type="submit" 
          :disabled="isLoading"
          :class="{ 'loading': isLoading }"
        >
          {{ isLoading ? '登录中...' : '登录' }}
        </button>
        <div class="register">
          <p>还没有账号？ 
            <a href="#" @click.prevent="goToRegister">立即注册</a>
          </p>
        </div>
      </form>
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
      // 基础验证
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

        // 处理业务逻辑错误（code非200）
        if (response.data.code !== 200) {
          this.$message.error(response.data.message || '登录失败')
          return
        }

        // 登录成功处理
        const token = response.data.data?.token
        if (token) {
          localStorage.setItem('token', token)
          this.$message.success('登录成功，正在跳转...')
          setTimeout(() => {
            this.$router.push('/home')
          }, 1500)
        } else {
          this.$message.error('令牌获取失败')
        }
      } catch (error) {
        // 细化错误处理
        if (error.response) {
          // 后端返回的错误（4xx/5xx）
          const errorData = error.response.data
          if (errorData.code === 400) {
            this.$message.error(errorData.message) // 直接显示用户未注册/密码错误
          } else {
            this.$message.error(errorData.message || `请求错误：${error.response.status}`)
          }
        } else if (error.request) {
          // 请求已发送但无响应
          this.$message.error('网络连接异常，请检查网络')
        } else {
          // 其他配置错误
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
<style scoped src="@/css/login.css"></style>

<template>
  <div class="page-container">
    <div class="wrapper">
      <form @submit.prevent="handleRegister">
        <h2>注册</h2>
        <div class="input-filed">
          <input 
            type="text" 
            v-model.trim="username" 
            required
          />
          <label>请输入账号</label>
        </div>
        <div class="input-filed">
          <input 
            type="password" 
            v-model.trim="password"
            required
          />
          <label>请输入密码</label>
        </div>
        <div class="input-filed">
          <input 
            type="password" 
            v-model.trim="confirmPassword"
            required
          />
          <label>确认密码</label>
        </div>
        <button type="submit" :disabled="isLoading">
          {{ isLoading ? '注册中...' : '注册' }}
        </button>
        <div class="register">
          <p>已经有账号？ <a href="#" @click.prevent="goToLogin">登录</a></p>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import '@/css/register.css'
export default {
  name: 'RegisterPage',
  data() {
    return {
      username: '',
      password: '',
      confirmPassword: '',
      isLoading: false
    }
  },
  methods: {
    async handleRegister() {
    // 密码一致性验证
    if (this.password !== this.confirmPassword) {
      this.$message.error('两次输入的密码不一致')
      return
    }

    // 密码强度验证（至少6位）
    if (this.password.length < 6) {
      this.$message.error('密码长度至少6位')
      return
    }

    this.isLoading = true
    try {
      const response = await this.$axios.post('/auth/register', {
        username: this.username,
        password: this.password
      })

      if (response.data.code === 200) {
        this.$message.success('注册成功，请登录')
        this.$router.push('/login')
      }
    } catch (error) {
      // 显示后端返回的具体错误信息
      const msg = error.response?.data?.message || '注册失败'
      this.$message.error(msg)
    } finally {
      this.isLoading = false
    }
  },
    goToLogin() {
      this.$router.push('/login')
    }
  }
}
</script>
<style scoped src="@/css/register.css"></style>

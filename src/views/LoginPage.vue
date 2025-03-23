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
        <button type="submit" :disabled="isLoading">
          {{ isLoading ? '登录中...' : '登录' }}
        </button>
        <div class="register">
          <p>还没有账号？ <a href="#" @click.prevent="goToRegister">注册</a></p>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
export default {
  name: 'LoginPage',
  data() {
    return {
      username: '',
      password: '',
      isLoading: false
    }
  },
  methods: {
    async handleLogin() {
      // 简单客户端验证
      if (!this.username || !this.password) {
        this.$message.warning('请填写完整信息')
        return
      }

      this.isLoading = true
      try {
        const response = await this.$axios.post('/auth/login', {
          username: this.username,
          password: this.password
        })
        
        if (response.data.code === 200) {
          localStorage.setItem('token', response.data.data.token)
          this.$message.success('登录成功')
          this.$router.push('/home')
        }
      } catch (error) {
        const msg = error.response?.data?.message || '登录失败'
        this.$message.error(msg)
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

<style scoped>
/* 完全保持原有样式 */
.page-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: url('@/assets/login.jpg') center/cover no-repeat;
  display: flex;
  justify-content: center;
  align-items: center;
}

.wrapper {
  width: 400px;
  border-radius: 15px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.37);
}

.input-filed {
  position: relative;
  border-bottom: 2px solid rgba(255, 255, 255, 0.3);
  margin: 20px 0;
}

.input-filed label {
  position: absolute;
  top: 50%;
  left: 0;
  transform: translateY(-50%);
  color: #ffffff;
  font-size: 16px;
  pointer-events: none;
  transition: 0.3s ease;
}

.input-filed input {
  width: 100%;
  height: 40px;
  background: transparent;
  border: none;
  outline: none;
  font-size: 16px;
  color: #ffffff;
  padding: 0 10px;
}

.input-filed input:focus ~ label,
.input-filed input:valid ~ label {
  font-size: 0.9rem;
  top: 10px;
  transform: translateY(-150%);
  color: #ffdde1;
}

button {
  background-color: #409EFF;
  color: #ffffff;
  font-weight: 600;
  border: none;
  padding: 15px 20px;
  cursor: pointer;
  border-radius: 25px;
  font-size: 16px;
  width: 100%;
  margin-top: 20px;
}

button:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.register {
  text-align: center;
  margin-top: 30px;
  color: #409EFF;
}

.register a {
  color: #409EFF;
  text-decoration: none;
}

.register a:hover {
  text-decoration: underline;
}
</style>
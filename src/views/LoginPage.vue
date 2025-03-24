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
<style scoped>
/* 全屏背景容器 */
.page-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: url('/src/assets/login.jpg') center/cover no-repeat;
  display: flex;
  justify-content: center;
  align-items: center;
}

/* 表单容器 */
.wrapper {
  width: 400px;
  border-radius: 15px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.37);
  transition: all 0.3s ease;
  z-index: 1;
}

.wrapper:hover {
  box-shadow: 0 12px 48px rgba(0, 0, 0, 0.5);
}

form {
  display: flex;
  flex-direction: column;
}

h2 {
  font-size: 2.2rem;
  margin-bottom: 25px;
  color:  #000000;
  letter-spacing: 1px;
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
  border: 2px solid transparent;
  transition: all 0.3s ease;
}

button:hover {
  color: #000000;
  background: rgba(255, 255, 255, 0.2);
  border-color: #ffffff;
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
.loading {
  opacity: 0.7;
  cursor: not-allowed;
  background-color: #a0cfff !important;
}

.loading:hover {
  background-color: #a0cfff !important;
  border-color: transparent !important;
}
</style>
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginPage.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/RegisterPage.vue')
  },
  {
    path: '/',
    redirect: '/login'
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

export default router<template>
  <div class="page-container">
    <div class="wrapper">
      <form @submit.prevent="handleLogin">
        <h2>登录</h2>
        <div class="input-filed">
          <input type="text" v-model="username" required />
          <label>请输入账号</label>
        </div>
        <div class="input-filed">
          <input type="password" v-model="password" required />
          <label>请输入密码</label>
        </div>
        <button type="submit">登录</button>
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
    };
  },
  methods: {
    async handleLogin() {
      try {
        const response = await this.$axios.post('/auth/login', {
          username: this.username,
          password: this.password
        });
        
        if (response.data.code === 200) {
          localStorage.setItem('token', response.data.data.token);
          this.$message.success('登录成功！');
          this.$router.push('/home');
        } else {
          this.$message.error(response.data.message);
        }
      } catch (error) {
        const msg = error.response?.data?.message || '登录失败，请检查网络';
        this.$message.error(msg);
      }
    },
    goToRegister() {
      this.$router.push('/register');
    }
  }
};
</script>

<style scoped>
/* 全屏背景容器 */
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
</style>
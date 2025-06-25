<template>
  <div class="login-container">
    <!-- 左侧图片区域 (70%) -->
    <div class="login-image">
      <img src="/src/assets/BG.jpg" alt="背景图" class="bg-image" />
    </div>
    
    <!-- 右侧注册表单区域 (30%) -->
    <div class="login-form">
      <div class="form-wrapper">
        <!-- Logo和标题 -->
        <div class="logo-container">
          <img src="@/assets/logo.png" alt="校易淘" class="logo" />
          <span class="logo-text">校易淘</span>
        </div>
        
        <h2>创建账户</h2>
        <p class="subtitle">加入校易淘</p>
        
        <form @submit.prevent="handleRegister">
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
              placeholder="至少6位字符"
            />
          </div>
          
          <div class="form-group">
            <label for="confirmPassword">确认密码</label>
            <input 
              id="confirmPassword"
              type="password" 
              v-model.trim="confirmPassword" 
              required
              placeholder="再次输入密码"
            />
          </div>
          
          <button 
            type="submit" 
            :disabled="isLoading"
            :class="{ 'loading': isLoading }"
          >
            <span v-if="!isLoading">注册</span>
            <span v-else class="loading-text">
              <span class="loading-dots">.</span>
              <span class="loading-dots">.</span>
              <span class="loading-dots">.</span>
            </span>
          </button>
        </form>
        
        <div class="register-link">
          已有账号？<a href="#" @click.prevent="goToLogin">立即登录</a>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import '@/styles/login.css'
export default {
  name: 'RegisterPage',
  data() {
    return {
      username: '',
      password: '',
      confirmPassword: '',
      isLoading: false
    };
  },
  methods: {
    async handleRegister() {
      // 密码一致性验证
      if (this.password !== this.confirmPassword) {
        this.$message.error('两次输入的密码不一致');
        return;
      }

      // 密码强度验证（至少6位）
      if (this.password.length < 6) {
        this.$message.error('密码长度至少6位');
        return;
      }

      this.isLoading = true;
      try {
        const response = await this.$axios.post('/auth/register', {
          username: this.username,
          password: this.password
        });

        if (response.data.code === 200) {
          this.$message.success('注册成功，请登录');
          this.$router.push('/login');
        } else {
          this.$message.error(response.data.message || '注册失败');
        }
      } catch (error) {
        // 显示后端返回的具体错误信息
        const msg = error.response?.data?.message || '注册失败';
        this.$message.error(msg);
      } finally {
        this.isLoading = false;
      }
    },
    goToLogin() {
      this.$router.push('/login');
    }
  }
}
</script>
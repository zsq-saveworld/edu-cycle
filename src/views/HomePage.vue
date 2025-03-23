<template>
    <div class="home-container">
      <h1>欢迎回来！</h1>
      <button @click="handleLogout">退出登录</button>
    </div>
  </template>
  
  <script>
export default {
  mounted() {
    // 添加页面访问时的权限检查
    if (!localStorage.getItem('token')) {
      this.$router.replace('/login')
    }
  },
  methods: {
    handleLogout() {
      // 可以添加登出API调用
      localStorage.removeItem('token')
      this.$message.success('已退出登录')
      this.$router.push('/login')
    }
  }
}
</script>
  
  <style scoped>
  .home-container {
    padding: 40px;
    text-align: center;
  }
  </style>
<template>
    <div class="home-container">
      <h1>欢迎回来！</h1>
      <button @click="handleLogout">退出登录</button>
    </div>
  </template>
  
  <script>
  export default {
    methods: {
      handleLogout() {
        localStorage.removeItem('token')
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
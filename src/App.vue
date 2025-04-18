<template>
  <div id="app">
    
    <router-view />
  </div>
</template>

<script>
export default {
  name: 'App'
}
</script>

<style>
 @import "@/assets/css/base.css"; /* 基础样式 */
 @import "@/assets/css/shopping.css"; /* 确保购物页样式提前加载 */
#app {
  font-family: Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  min-height: 100vh;
}

.debug-text {
  position: fixed;
  bottom: 20px;
  right: 20px;
  color: red;
  z-index: 9999;
  font-weight: bold;
}
</style>
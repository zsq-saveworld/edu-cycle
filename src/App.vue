<template>
  <div id="app">
    <!-- 测试文本始终显示 -->
    <div class="debug-text">测试文本</div>
    <!-- 动态路由视图 -->
    <router-view />
  </div>
</template>

<script>
export default {
  name: 'App'
}
</script>

<style>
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
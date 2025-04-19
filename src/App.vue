<template>
  <div id="app">
    <router-view v-slot="{ Component, route }">
      <transition
        name="page-fade"
        mode="out-in"
        @before-enter="beforeEnter"
        @after-enter="afterEnter"
      >
        <component 
          :is="Component" 
          :key="route.path"
          class="router-view"
        />
      </transition>
    </router-view>
    
    <!-- 全局加载指示器 -->
    <div v-if="globalLoading" class="global-loading">
      <div class="loading-spinner"></div>
    </div>
  </div>
</template>

<script>
import { ref, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { debounce } from 'lodash-es'

export default {
  name: 'App',
  setup() {
    const router = useRouter()
    const globalLoading = ref(false)
    let loadingTimeout = null

    // 防抖的路由切换处理
    const handleRouteChange = debounce(() => {
      globalLoading.value = false
    }, 300)

    // 监听路由变化显示全局加载
    router.beforeEach(() => {
      clearTimeout(loadingTimeout)
      loadingTimeout = setTimeout(() => {
        globalLoading.value = true
      }, 150) // 150ms后显示加载动画
    })

    router.afterEach(() => {
      clearTimeout(loadingTimeout)
      handleRouteChange()
    })

    // 全局防抖样式注入
    onMounted(() => {
      const style = document.createElement('style')
      style.innerHTML = `
        html {
          scroll-behavior: smooth;
          overflow-x: hidden;
          -webkit-overflow-scrolling: touch;
        }
        body {
          margin: 0;
          padding: 0;
          overflow-y: scroll;
          overflow-x: hidden;
          backface-visibility: hidden;
          -webkit-backface-visibility: hidden;
          perspective: 1000;
          -webkit-perspective: 1000;
          transform-style: preserve-3d;
        }
        .router-view {
          transform: translateZ(0);
        }
      `
      document.head.appendChild(style)
    })

    return {
      globalLoading
    }
  },
  methods: {
    beforeEnter() {
      // 页面进入前的回调
      window.scrollTo({
        top: 0,
        behavior: 'instant' // 立即滚动避免动画期间的抖动
      })
      document.documentElement.style.overflow = 'hidden'
    },
    afterEnter() {
      // 页面进入后的回调
      document.documentElement.style.overflow = ''
    }
  }
}
</script>

<style>
/* 基础样式 */
#app {
  font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  min-height: 100vh;
  background-color: #f5f5f5;
  color: #333;
  transform: translateZ(0);
  backface-visibility: hidden;
  -webkit-backface-visibility: hidden;
}

/* 路由过渡效果 */
.page-fade-enter-active,
.page-fade-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: absolute;
  width: 100%;
  transform: translateZ(0);
}

.page-fade-enter-from {
  opacity: 0;
  transform: translateX(20px) translateZ(0);
}

.page-fade-leave-to {
  opacity: 0;
  transform: translateX(-20px) translateZ(0);
}

.router-view {
  position: relative;
  min-height: calc(100vh - 60px);
  transform: translateZ(0);
  will-change: transform;
}

/* 全局加载动画 */
.global-loading {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(255, 255, 255, 0.85);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
  backdrop-filter: blur(2px);
  transform: translateZ(0);
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 4px solid rgba(64, 158, 255, 0.1);
  border-top: 4px solid #409eff;
  border-radius: 50%;
  animation: spin 0.8s cubic-bezier(0.5, 0.1, 0.5, 0.9) infinite;
  transform: translateZ(0);
}

@keyframes spin {
  0% { transform: rotate(0deg) translateZ(0); }
  100% { transform: rotate(360deg) translateZ(0); }
}

/* 全局滚动条样式 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background: rgba(241, 241, 241, 0.5);
  border-radius: 3px;
}

::-webkit-scrollbar-thumb {
  background: rgba(193, 193, 193, 0.8);
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .page-fade-enter-from,
  .page-fade-leave-to {
    transform: translateY(10px) translateZ(0) !important; /* 移动端改为垂直动画 */
  }
  
  #app {
    font-size: 14px;
  }
  
  .page-fade-enter-active,
  .page-fade-leave-active {
    transition-duration: 0.25s;
  }
  
  .global-loading {
    backdrop-filter: none;
  }
}
</style>
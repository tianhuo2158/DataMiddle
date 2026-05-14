<template>
  <el-container class="layout-container">
    <NotificationDrawer />

    <!-- ===== 桌面/平板：固定侧边栏 ===== -->
    <el-aside
      v-if="!isMobile"
      :width="sidebarCollapsed ? '64px' : '250px'"
      class="sidebar"
      :class="{ collapsed: sidebarCollapsed }"
    >
      <SidebarContent :collapsed="sidebarCollapsed" @toggle="sidebarCollapsed = !sidebarCollapsed" />
    </el-aside>

    <!-- ===== 移动端：抽屉侧边栏 ===== -->
    <el-drawer
      v-if="isMobile"
      v-model="mobileDrawerOpen"
      direction="ltr"
      :size="260"
      :with-header="false"
      class="mobile-sidebar-drawer"
    >
      <SidebarContent :collapsed="false" @navigate="mobileDrawerOpen = false" />
    </el-drawer>

    <!-- ===== 右侧主区域 ===== -->
    <el-container class="main-container">

      <!-- 桌面端 Header -->
      <el-header v-if="!isMobile" class="header" :height="'60px'">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="sidebarCollapsed = !sidebarCollapsed">
            <Fold v-if="!sidebarCollapsed" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <NotificationBell />
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="28" class="user-avatar">
                {{ (userStore.userInfo?.username || 'A')[0].toUpperCase() }}
              </el-avatar>
              <span class="user-name hidden-tablet">{{ userStore.userInfo?.username || '管理员' }}</span>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="settings">系统设置</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 移动端顶栏 -->
      <div v-if="isMobile" class="mobile-header">
        <el-icon class="mobile-menu-btn" @click="mobileDrawerOpen = true">
          <Menu />
        </el-icon>
        <span class="mobile-title">{{ currentTitle }}</span>
        <div class="mobile-header-right">
          <NotificationBell />
          <el-avatar :size="30" class="user-avatar" @click="handleCommand('profile')">
            {{ (userStore.userInfo?.username || 'A')[0].toUpperCase() }}
          </el-avatar>
        </div>
      </div>

      <!-- 内容区 -->
      <el-main :class="['main-content', { 'main-content-dashboard': isDashboard, 'mobile-main': isMobile }]">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>

      <!-- 移动端底部导航 -->
      <div v-if="isMobile" class="mobile-bottom-nav">
        <div
          v-for="nav in mobileNavs"
          :key="nav.path"
          class="bottom-nav-item"
          :class="{ active: route.path === nav.path || route.path.startsWith(nav.path + '/') }"
          @click="router.push(nav.path)"
        >
          <el-icon class="nav-icon"><component :is="nav.icon" /></el-icon>
          <span class="nav-label">{{ nav.label }}</span>
        </div>
      </div>

    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { useBreakpoint } from '@/composables/useBreakpoint'
import NotificationBell from '@/components/NotificationDrawer.vue'
import SidebarContent from './SidebarContent.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const { isMobile } = useBreakpoint()

const sidebarCollapsed = ref(false)
const mobileDrawerOpen = ref(false)

const currentTitle = computed(() => (route.meta.title as string) || 'Dashboard')
const isDashboard = computed(() => route.path === '/dashboard')

// 路由变化时关闭移动端抽屉
watch(() => route.path, () => { mobileDrawerOpen.value = false })

const handleCommand = (command: string) => {
  if (command === 'logout') {
    userStore.logout()
  } else if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'settings') {
    router.push('/settings')
  }
}

// 移动端底部快捷导航（5个核心模块）
const mobileNavs = [
  { path: '/dashboard',        icon: 'Odometer',     label: '首页' },
  { path: '/inventory/stock',  icon: 'Box',          label: '库存' },
  { path: '/oms/sales-order',  icon: 'ShoppingCart', label: '订单' },
  { path: '/notifications',    icon: 'Bell',         label: '消息' },
  { path: '/profile',          icon: 'User',         label: '我的' }
]
</script>

<style scoped>
/* ===== 整体布局 ===== */
.layout-container {
  height: 100vh;
  height: 100dvh;
  overflow: hidden;
}

/* ===== 侧边栏 ===== */
.sidebar {
  background: #304156;
  color: #fff;
  transition: width 0.25s ease;
  overflow: hidden;
  flex-shrink: 0;
}
.sidebar.collapsed {
  width: 64px !important;
}

/* ===== 主容器 ===== */
.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-width: 0;
}

/* ===== 桌面顶栏 ===== */
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  padding: 0 20px;
  flex-shrink: 0;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}
.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
  padding: 6px;
  border-radius: 6px;
  transition: background 0.2s;
}
.collapse-btn:hover { background: #f0f2f5; }
.breadcrumb { font-size: 13px; }
.header-right {
  display: flex;
  align-items: center;
  gap: 4px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.2s;
}
.user-info:hover { background: #f5f7ff; }
.user-avatar {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}
.user-name {
  font-size: 13px;
  color: #303133;
  font-weight: 500;
}

/* ===== 移动端顶栏 ===== */
.mobile-header {
  height: var(--mobile-header-height, 52px);
  display: flex;
  align-items: center;
  padding: 0 12px;
  background: #fff;
  border-bottom: 1px solid #e8eaf0;
  flex-shrink: 0;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  gap: 10px;
  position: sticky;
  top: 0;
  z-index: 100;
}
.mobile-menu-btn {
  font-size: 22px;
  cursor: pointer;
  color: #303133;
  padding: 4px;
  flex-shrink: 0;
}
.mobile-title {
  flex: 1;
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.mobile-header-right {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

/* ===== 内容区 ===== */
.main-content {
  background: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
  flex: 1;
}
.main-content-dashboard {
  background: #080f1f !important;
  padding: 0 !important;
  overflow: hidden !important;
}
.mobile-main {
  padding: 12px !important;
  padding-bottom: calc(var(--mobile-bottom-nav-height, 56px) + 12px) !important;
}

/* ===== 移动端底部导航 ===== */
.mobile-bottom-nav {
  height: var(--mobile-bottom-nav-height, 56px);
  display: flex;
  align-items: stretch;
  background: #fff;
  border-top: 1px solid #e8eaf0;
  flex-shrink: 0;
  padding-bottom: env(safe-area-inset-bottom, 0);
  box-shadow: 0 -2px 12px rgba(0,0,0,0.08);
  z-index: 100;
}
.bottom-nav-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
  -webkit-tap-highlight-color: transparent;
}
.bottom-nav-item:active {
  background: #f5f7ff;
}
.bottom-nav-item.active .nav-icon,
.bottom-nav-item.active .nav-label {
  color: var(--color-primary, #409eff);
}
.bottom-nav-item.active::before {
  content: '';
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 32px;
  height: 3px;
  background: var(--color-primary, #409eff);
  border-radius: 0 0 3px 3px;
}
.nav-icon {
  font-size: 20px;
  color: #909399;
  transition: color 0.2s;
}
.nav-label {
  font-size: 10px;
  color: #909399;
  transition: color 0.2s;
}

/* ===== 移动端侧边栏抽屉 ===== */
:deep(.mobile-sidebar-drawer .el-drawer__body) {
  padding: 0;
  background: #304156;
}
:deep(.mobile-sidebar-drawer) {
  background: #304156;
}

/* ===== 过渡动画 ===== */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* ===== 平板适配（768~991px）===== */
@media (min-width: 768px) and (max-width: 991px) {
  .sidebar { width: 200px !important; }
  .main-content { padding: 16px !important; }
  .hidden-tablet { display: none !important; }
}
</style>

<template>
  <div class="notification-bell" @click="open = true">
    <el-badge :value="notifStore.unreadCount || ''" :hidden="notifStore.unreadCount === 0" class="bell-badge">
      <el-icon class="bell-icon"><Bell /></el-icon>
    </el-badge>
  </div>

  <!-- 通知抽屉 -->
  <el-drawer
    v-model="open"
    title=""
    direction="rtl"
    size="400px"
    :with-header="false"
    class="notification-drawer"
  >
    <!-- 抽屉头部 -->
    <div class="drawer-header">
      <div class="drawer-title">
        <el-icon class="title-icon"><Bell /></el-icon>
        <span>消息通知</span>
        <el-badge v-if="notifStore.unreadCount > 0" :value="notifStore.unreadCount" class="header-badge" />
      </div>
      <div class="drawer-actions">
        <el-button link size="small" @click="notifStore.markAllAsRead()">全部已读</el-button>
        <el-button link size="small" type="danger" @click="notifStore.clearAll()">清空</el-button>
        <el-icon class="close-btn" @click="open = false"><Close /></el-icon>
      </div>
    </div>

    <!-- 分类过滤 -->
    <div class="filter-bar">
      <el-radio-group v-model="activeFilter" size="small">
        <el-radio-button value="all">全部 ({{ notifStore.notifications.length }})</el-radio-button>
        <el-radio-button value="unread">未读 ({{ notifStore.unreadCount }})</el-radio-button>
        <el-radio-button value="inventory">库存</el-radio-button>
        <el-radio-button value="order">订单</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 通知列表 -->
    <div class="notification-list" v-if="filteredNotifications.length > 0">
      <transition-group name="notif-list">
        <div
          v-for="notif in filteredNotifications"
          :key="notif.id"
          class="notif-item"
          :class="{ unread: !notif.read, [`type-${notif.type}`]: true }"
          @click="handleNotifClick(notif)"
        >
          <div class="notif-icon-wrap" :class="`icon-${notif.type}`">
            <el-icon>
              <Warning v-if="notif.type === 'warning'" />
              <InfoFilled v-else-if="notif.type === 'info'" />
              <SuccessFilled v-else-if="notif.type === 'success'" />
              <CircleCloseFilled v-else />
            </el-icon>
          </div>
          <div class="notif-body">
            <div class="notif-header-row">
              <span class="notif-title">{{ notif.title }}</span>
              <span class="notif-time">{{ notif.time }}</span>
            </div>
            <p class="notif-content">{{ notif.content }}</p>
            <div class="notif-footer">
              <el-tag size="small" :type="categoryTagType(notif.category)">{{ categoryLabel(notif.category) }}</el-tag>
            </div>
          </div>
          <div class="notif-dot" v-if="!notif.read"></div>
          <el-icon class="delete-btn" @click.stop="notifStore.deleteNotification(notif.id)"><Delete /></el-icon>
        </div>
      </transition-group>
    </div>

    <!-- 空状态 -->
    <div class="empty-state" v-else>
      <el-icon class="empty-icon"><BellFilled /></el-icon>
      <p>暂无通知消息</p>
    </div>

    <!-- 底部操作 -->
    <div class="drawer-footer">
      <el-button size="small" @click="goToNotifications">查看全部通知</el-button>
    </div>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useNotificationStore } from '@/store/notification'
import type { Notification } from '@/store/notification'

const open = ref(false)
const activeFilter = ref('all')
const router = useRouter()
const notifStore = useNotificationStore()

const filteredNotifications = computed(() => {
  if (activeFilter.value === 'all') return notifStore.notifications
  if (activeFilter.value === 'unread') return notifStore.notifications.filter(n => !n.read)
  return notifStore.notifications.filter(n => n.category === activeFilter.value)
})

const categoryLabel = (cat: string) => {
  const map: Record<string, string> = {
    inventory: '库存', order: '订单', system: '系统', logistics: '物流', mall: '商城'
  }
  return map[cat] || cat
}

const categoryTagType = (cat: string) => {
  const map: Record<string, string> = {
    inventory: 'warning', order: '', system: 'danger', logistics: 'info', mall: 'success'
  }
  return map[cat] || 'info'
}

const handleNotifClick = (notif: Notification) => {
  notifStore.markAsRead(notif.id)
  if (notif.link) {
    open.value = false
    router.push(notif.link)
  }
}

const goToNotifications = () => {
  open.value = false
  router.push('/notifications')
}
</script>

<style scoped>
/* ===== 铃铛按钮 ===== */
.notification-bell {
  cursor: pointer;
  display: flex;
  align-items: center;
  padding: 6px 10px;
  border-radius: 8px;
  transition: background 0.2s;
  margin-right: 8px;
}
.notification-bell:hover {
  background: #f0f2f5;
}
.bell-icon {
  font-size: 20px;
  color: #606266;
}
:deep(.bell-badge .el-badge__content) {
  font-size: 10px;
  min-width: 16px;
  height: 16px;
  line-height: 16px;
  padding: 0 4px;
}

/* ===== 抽屉 ===== */
:deep(.notification-drawer .el-drawer__body) {
  padding: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.drawer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}
.drawer-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
}
.title-icon {
  font-size: 18px;
}
.header-badge :deep(.el-badge__content) {
  background: #ff6b6b;
}
.drawer-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}
.drawer-actions :deep(.el-button) {
  color: rgba(255,255,255,0.85) !important;
  font-size: 12px;
}
.drawer-actions :deep(.el-button:hover) {
  color: #fff !important;
}
.close-btn {
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: background 0.2s;
  color: rgba(255,255,255,0.85);
}
.close-btn:hover {
  background: rgba(255,255,255,0.2);
  color: #fff;
}

/* ===== 过滤条 ===== */
.filter-bar {
  padding: 12px 16px;
  background: #fafafa;
  border-bottom: 1px solid #f0f0f0;
}
:deep(.filter-bar .el-radio-group) {
  display: flex;
  gap: 0;
}
:deep(.filter-bar .el-radio-button__inner) {
  padding: 4px 10px;
  font-size: 12px;
}

/* ===== 通知列表 ===== */
.notification-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px 0;
}

.notif-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 20px;
  cursor: pointer;
  position: relative;
  transition: background 0.2s;
  border-left: 3px solid transparent;
}
.notif-item:hover {
  background: #f5f7ff;
}
.notif-item.unread {
  background: #f0f5ff;
  border-left-color: #409eff;
}
.notif-item + .notif-item {
  border-top: 1px solid #f5f5f5;
}

.notif-icon-wrap {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 18px;
}
.icon-warning { background: #fff7e6; color: #fa8c16; }
.icon-info    { background: #e6f4ff; color: #1677ff; }
.icon-success { background: #f6ffed; color: #52c41a; }
.icon-error   { background: #fff1f0; color: #ff4d4f; }

.notif-body {
  flex: 1;
  min-width: 0;
}
.notif-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}
.notif-title {
  font-size: 13px;
  font-weight: 600;
  color: #1a1a2e;
}
.notif-time {
  font-size: 11px;
  color: #aaa;
  white-space: nowrap;
  margin-left: 8px;
}
.notif-content {
  margin: 0 0 6px;
  font-size: 12px;
  color: #666;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.notif-footer {
  display: flex;
  align-items: center;
  gap: 6px;
}

.notif-dot {
  width: 8px;
  height: 8px;
  background: #409eff;
  border-radius: 50%;
  flex-shrink: 0;
  margin-top: 4px;
}

.delete-btn {
  opacity: 0;
  color: #ccc;
  transition: opacity 0.2s, color 0.2s;
  font-size: 14px;
  flex-shrink: 0;
}
.notif-item:hover .delete-btn {
  opacity: 1;
}
.delete-btn:hover {
  color: #ff4d4f;
}

/* ===== 空状态 ===== */
.empty-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #bbb;
}
.empty-icon {
  font-size: 64px;
  margin-bottom: 12px;
  opacity: 0.3;
}

/* ===== 底部 ===== */
.drawer-footer {
  padding: 12px 20px;
  border-top: 1px solid #f0f0f0;
  text-align: center;
}

/* ===== 动画 ===== */
.notif-list-enter-active,
.notif-list-leave-active {
  transition: all 0.3s ease;
}
.notif-list-enter-from,
.notif-list-leave-to {
  opacity: 0;
  transform: translateX(20px);
}
.notif-list-leave-active {
  position: absolute;
  width: 100%;
}
</style>

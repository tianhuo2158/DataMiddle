<template>
  <div class="notifications-page">
    <!-- 顶部统计卡片 -->
    <div class="stats-row">
      <div class="stat-card total">
        <div class="stat-icon"><el-icon><BellFilled /></el-icon></div>
        <div class="stat-info">
          <div class="stat-num">{{ notifStore.notifications.length }}</div>
          <div class="stat-label">全部消息</div>
        </div>
      </div>
      <div class="stat-card unread">
        <div class="stat-icon"><el-icon><Bell /></el-icon></div>
        <div class="stat-info">
          <div class="stat-num">{{ notifStore.unreadCount }}</div>
          <div class="stat-label">未读消息</div>
        </div>
      </div>
      <div class="stat-card warning">
        <div class="stat-icon"><el-icon><Warning /></el-icon></div>
        <div class="stat-info">
          <div class="stat-num">{{ warningCount }}</div>
          <div class="stat-label">预警消息</div>
        </div>
      </div>
      <div class="stat-card today">
        <div class="stat-icon"><el-icon><Clock /></el-icon></div>
        <div class="stat-info">
          <div class="stat-num">{{ todayCount }}</div>
          <div class="stat-label">今日消息</div>
        </div>
      </div>
    </div>

    <!-- 主内容区 -->
    <el-row :gutter="16" style="margin-top:16px">
      <!-- 左：分类面板 -->
      <el-col :span="5">
        <el-card class="category-card" shadow="never">
          <div class="category-title">消息分类</div>
          <div
            v-for="cat in categories"
            :key="cat.key"
            class="category-item"
            :class="{ active: activeCategory === cat.key }"
            @click="activeCategory = cat.key"
          >
            <el-icon :class="`cat-icon cat-${cat.key}`"><component :is="cat.icon" /></el-icon>
            <span>{{ cat.label }}</span>
            <el-badge
              v-if="getCategoryUnread(cat.key) > 0"
              :value="getCategoryUnread(cat.key)"
              class="cat-badge"
            />
          </div>

          <el-divider />
          <div class="category-title">消息类型</div>
          <div
            v-for="type in types"
            :key="type.key"
            class="category-item"
            :class="{ active: activeType === type.key }"
            @click="activeType = type.key"
          >
            <span class="type-dot" :class="`dot-${type.key}`"></span>
            <span>{{ type.label }}</span>
          </div>
        </el-card>
      </el-col>

      <!-- 右：消息列表 -->
      <el-col :span="19">
        <el-card shadow="never" class="list-card">
          <!-- 工具栏 -->
          <div class="toolbar">
            <div class="toolbar-left">
              <el-input v-model="searchText" placeholder="搜索消息..." clearable style="width:220px">
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-select v-model="sortBy" style="width:130px" size="default">
                <el-option label="最新在前" value="newest" />
                <el-option label="未读在前" value="unread" />
              </el-select>
            </div>
            <div class="toolbar-right">
              <el-button @click="notifStore.markAllAsRead()" :icon="Check">全部已读</el-button>
              <el-button type="danger" plain @click="notifStore.clearAll()" :icon="Delete">清空消息</el-button>
            </div>
          </div>

          <!-- 消息列表 -->
          <div class="notif-list" v-if="displayNotifications.length > 0">
            <div
              v-for="notif in displayNotifications"
              :key="notif.id"
              class="notif-row"
              :class="{ unread: !notif.read }"
              @click="notifStore.markAsRead(notif.id)"
            >
              <div class="row-left">
                <div class="notif-avatar" :class="`avatar-${notif.type}`">
                  <el-icon>
                    <Warning v-if="notif.type === 'warning'" />
                    <InfoFilled v-else-if="notif.type === 'info'" />
                    <SuccessFilled v-else-if="notif.type === 'success'" />
                    <CircleCloseFilled v-else />
                  </el-icon>
                </div>
              </div>
              <div class="row-body">
                <div class="row-top">
                  <span class="row-title">{{ notif.title }}</span>
                  <el-tag size="small" :type="getCatType(notif.category)">{{ getCatLabel(notif.category) }}</el-tag>
                  <el-tag size="small" plain :type="getTypeStyle(notif.type)">{{ getTypeLabel(notif.type) }}</el-tag>
                </div>
                <p class="row-content">{{ notif.content }}</p>
                <div class="row-bottom">
                  <el-icon><Clock /></el-icon>
                  <span class="row-time">{{ notif.time }}</span>
                  <span v-if="!notif.read" class="unread-tag">未读</span>
                </div>
              </div>
              <div class="row-actions">
                <el-button
                  v-if="notif.link"
                  link
                  size="small"
                  @click.stop="goLink(notif)"
                >查看详情</el-button>
                <el-button
                  link
                  size="small"
                  type="danger"
                  @click.stop="notifStore.deleteNotification(notif.id)"
                >删除</el-button>
              </div>
            </div>
          </div>

          <!-- 空状态 -->
          <el-empty v-else description="暂无消息" :image-size="80" />

          <!-- 分页 -->
          <div class="pagination" v-if="displayNotifications.length > 0">
            <el-pagination
              background
              layout="total, prev, pager, next"
              :total="filteredNotifications.length"
              :page-size="10"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useNotificationStore } from '@/store/notification'
import type { Notification } from '@/store/notification'
import { Check, Delete, Search } from '@element-plus/icons-vue'

const notifStore = useNotificationStore()
const router = useRouter()

const activeCategory = ref('all')
const activeType = ref('all')
const searchText = ref('')
const sortBy = ref('newest')

const categories = [
  { key: 'all', label: '全部消息', icon: 'BellFilled' },
  { key: 'inventory', label: '库存预警', icon: 'Box' },
  { key: 'order', label: '订单消息', icon: 'ShoppingCart' },
  { key: 'logistics', label: '物流动态', icon: 'Location' },
  { key: 'mall', label: '商城消息', icon: 'Shop' },
  { key: 'system', label: '系统通知', icon: 'Setting' }
]

const types = [
  { key: 'all', label: '全部类型' },
  { key: 'warning', label: '预警' },
  { key: 'error', label: '错误' },
  { key: 'info', label: '信息' },
  { key: 'success', label: '成功' }
]

const warningCount = computed(() =>
  notifStore.notifications.filter(n => n.type === 'warning' || n.type === 'error').length
)
const todayCount = computed(() =>
  notifStore.notifications.filter(n => n.time.includes('分钟') || n.time.includes('小时') || n.time === '刚刚').length
)

const getCategoryUnread = (cat: string) => {
  if (cat === 'all') return notifStore.unreadCount
  return notifStore.notifications.filter(n => n.category === cat && !n.read).length
}

const filteredNotifications = computed(() => {
  let list = notifStore.notifications
  if (activeCategory.value !== 'all') list = list.filter(n => n.category === activeCategory.value)
  if (activeType.value !== 'all') list = list.filter(n => n.type === activeType.value)
  if (searchText.value) list = list.filter(n =>
    n.title.includes(searchText.value) || n.content.includes(searchText.value)
  )
  if (sortBy.value === 'unread') list = [...list].sort((a, b) => (a.read ? 1 : 0) - (b.read ? 1 : 0))
  return list
})

const displayNotifications = computed(() => filteredNotifications.value.slice(0, 10))

const getCatLabel = (cat: string) => {
  const map: Record<string, string> = {
    inventory: '库存', order: '订单', system: '系统', logistics: '物流', mall: '商城'
  }
  return map[cat] || cat
}
const getCatType = (cat: string) => {
  const map: Record<string, string> = {
    inventory: 'warning', order: '', system: 'danger', logistics: 'info', mall: 'success'
  }
  return map[cat] || 'info'
}
const getTypeLabel = (type: string) => {
  const map: Record<string, string> = { warning: '预警', error: '错误', info: '信息', success: '成功' }
  return map[type] || type
}
const getTypeStyle = (type: string) => {
  const map: Record<string, string> = { warning: 'warning', error: 'danger', info: 'info', success: 'success' }
  return map[type] || 'info'
}

const goLink = (notif: Notification) => {
  notifStore.markAsRead(notif.id)
  if (notif.link) router.push(notif.link)
}
</script>

<style scoped>
.notifications-page { padding: 0; }

/* 统计卡片 */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}
.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px 20px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}
.total .stat-icon   { background: linear-gradient(135deg,#667eea,#764ba2); color:#fff; }
.unread .stat-icon  { background: linear-gradient(135deg,#f093fb,#f5576c); color:#fff; }
.warning .stat-icon { background: linear-gradient(135deg,#fa8231,#f7b733); color:#fff; }
.today .stat-icon   { background: linear-gradient(135deg,#4facfe,#00f2fe); color:#fff; }
.stat-num { font-size: 24px; font-weight: 700; color: #1a1a2e; }
.stat-label { font-size: 12px; color: #999; margin-top: 2px; }

/* 分类卡片 */
.category-card { height: 100%; }
.category-title {
  font-size: 12px;
  color: #999;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 8px;
  padding: 0 4px;
}
.category-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 10px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 13px;
  color: #555;
  transition: all 0.2s;
  position: relative;
  margin-bottom: 2px;
}
.category-item:hover { background: #f5f7ff; color: #409eff; }
.category-item.active { background: #ecf5ff; color: #409eff; font-weight: 600; }
.cat-icon { font-size: 16px; }
.cat-inventory { color: #fa8c16; }
.cat-order     { color: #1677ff; }
.cat-logistics { color: #52c41a; }
.cat-mall      { color: #f5222d; }
.cat-system    { color: #722ed1; }
.cat-all       { color: #667eea; }
.cat-badge { margin-left: auto; }
:deep(.cat-badge .el-badge__content) {
  font-size: 10px;
  min-width: 16px;
  height: 16px;
  line-height: 16px;
  padding: 0 4px;
}
.type-dot {
  width: 8px; height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}
.dot-warning { background: #fa8c16; }
.dot-error   { background: #ff4d4f; }
.dot-info    { background: #1677ff; }
.dot-success { background: #52c41a; }
.dot-all     { background: #d9d9d9; }

/* 列表卡片 */
.list-card { height: 100%; }
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  gap: 12px;
}
.toolbar-left { display: flex; gap: 8px; }
.toolbar-right { display: flex; gap: 8px; }

/* 消息行 */
.notif-row {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 14px 16px;
  border-radius: 10px;
  cursor: pointer;
  transition: background 0.2s;
  border: 1px solid transparent;
  margin-bottom: 8px;
  background: #fafafa;
}
.notif-row:hover { background: #f0f5ff; border-color: #d6e4ff; }
.notif-row.unread { background: #f0f5ff; border-left: 3px solid #409eff; }

.notif-avatar {
  width: 40px; height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}
.avatar-warning { background:#fff7e6; color:#fa8c16; }
.avatar-info    { background:#e6f4ff; color:#1677ff; }
.avatar-success { background:#f6ffed; color:#52c41a; }
.avatar-error   { background:#fff1f0; color:#ff4d4f; }

.row-body { flex: 1; min-width: 0; }
.row-top {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
  flex-wrap: wrap;
}
.row-title { font-size: 14px; font-weight: 600; color: #1a1a2e; }
.row-content {
  margin: 0 0 8px;
  font-size: 13px;
  color: #666;
  line-height: 1.5;
}
.row-bottom {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #aaa;
}
.row-time { margin-left: 2px; }
.unread-tag {
  background: #409eff;
  color: #fff;
  padding: 1px 6px;
  border-radius: 4px;
  font-size: 11px;
  margin-left: 8px;
}

.row-actions {
  display: flex;
  flex-direction: column;
  gap: 4px;
  align-items: flex-end;
  flex-shrink: 0;
}

.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>

<template>
  <div class="sidebar-wrap">
    <!-- Logo 区域 -->
    <div class="logo" :class="{ 'logo-collapsed': collapsed }">
      <div class="logo-icon-wrap">
        <el-icon class="logo-icon"><Connection /></el-icon>
      </div>
      <transition name="logo-text">
        <div v-if="!collapsed" class="logo-text">
          <span class="logo-title">供应链平台</span>
          <span class="logo-sub">SCM System</span>
        </div>
      </transition>
    </div>

    <!-- 菜单 -->
    <el-scrollbar class="menu-scrollbar">
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        router
        :unique-opened="true"
        :collapse="collapsed"
        :collapse-transition="false"
        @select="onSelect"
      >
        <!-- 仪表板 -->
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon>
          <template #title>仪表板</template>
        </el-menu-item>

        <!-- 系统管理 -->
        <el-sub-menu index="system">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/system/user">用户管理</el-menu-item>
          <el-menu-item index="/system/role">角色管理</el-menu-item>
          <el-menu-item index="/system/permission">权限管理</el-menu-item>
          <el-menu-item index="/system/dept">部门管理</el-menu-item>
          <el-menu-item index="/system/menu">菜单设置</el-menu-item>
        </el-sub-menu>

        <!-- 主数据管理 -->
        <el-sub-menu index="masterdata">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>主数据管理</span>
          </template>
          <el-menu-item index="/masterdata/product">商品管理</el-menu-item>
          <el-menu-item index="/masterdata/customer">客户管理</el-menu-item>
          <el-menu-item index="/masterdata/supplier">供应商管理</el-menu-item>
        </el-sub-menu>

        <!-- 库存管理 -->
        <el-sub-menu index="inventory">
          <template #title>
            <el-icon><Box /></el-icon>
            <span>库存管理</span>
          </template>
          <el-menu-item index="/inventory/stock">库存查询</el-menu-item>
          <el-menu-item index="/inventory/inbound">入库管理</el-menu-item>
          <el-menu-item index="/inventory/outbound">出库管理</el-menu-item>
          <el-menu-item index="/inventory/lock">库存锁定</el-menu-item>
        </el-sub-menu>

        <!-- 订单管理 -->
        <el-sub-menu index="oms">
          <template #title>
            <el-icon><ShoppingCart /></el-icon>
            <span>订单管理</span>
          </template>
          <el-menu-item index="/oms/purchase">采购订单</el-menu-item>
          <el-menu-item index="/oms/sales-order">销售订单</el-menu-item>
          <el-menu-item index="/oms/sync">库存同步</el-menu-item>
          <el-menu-item index="/oms/routing">路由模拟器</el-menu-item>
          <el-menu-item index="/oms/routing-rules">路由规则&amp;补货</el-menu-item>
        </el-sub-menu>

        <!-- 仓库管理 -->
        <el-sub-menu index="wms">
          <template #title>
            <el-icon><Van /></el-icon>
            <span>仓库管理</span>
          </template>
          <el-menu-item index="/wms/receipt">收货管理</el-menu-item>
          <el-menu-item index="/wms/picking">拣货管理</el-menu-item>
          <el-menu-item index="/wms/inventory">盘点管理</el-menu-item>
        </el-sub-menu>

        <!-- 物流管理 -->
        <el-sub-menu index="logistics">
          <template #title>
            <el-icon><Location /></el-icon>
            <span>物流管理</span>
          </template>
          <el-menu-item index="/logistics/dashboard">物流总览</el-menu-item>
          <el-menu-item index="/logistics/company">物流公司</el-menu-item>
          <el-menu-item index="/logistics/tracking">物流跟踪</el-menu-item>
        </el-sub-menu>

        <!-- 线上商城 -->
        <el-sub-menu index="mall">
          <template #title>
            <el-icon><Shop /></el-icon>
            <span>线上商城</span>
          </template>
          <el-menu-item index="/mall/home">商城首页</el-menu-item>
          <el-menu-item index="/mall/cart">购物车</el-menu-item>
          <el-menu-item index="/mall/orders">我的订单</el-menu-item>
          <el-menu-item index="/mall/member-tag">会员标签管理</el-menu-item>
          <el-menu-item index="/mall/member-segment">会员分群引擎</el-menu-item>
          <el-menu-item index="/mall/member-behavior">行为埋点分析</el-menu-item>
          <el-menu-item index="/mall/push-task">定向推送任务</el-menu-item>
          <el-menu-item index="/mall/pos-terminal">POS门店集成</el-menu-item>
        </el-sub-menu>

        <!-- 财务管理 -->
        <el-sub-menu index="finance">
          <template #title>
            <el-icon><Money /></el-icon>
            <span>财务管理</span>
          </template>
          <el-menu-item index="/finance/cost">成本管理</el-menu-item>
          <el-menu-item index="/finance/payable">应付账款</el-menu-item>
          <el-menu-item index="/finance/receivable">应收账款</el-menu-item>
          <el-menu-item index="/finance/transaction">资金流水</el-menu-item>
        </el-sub-menu>

        <!-- 数据中心 Phase D -->
        <el-sub-menu index="analytics">
          <template #title>
            <el-icon><DataAnalysis /></el-icon>
            <span>数据中心</span>
          </template>
          <el-menu-item index="/analytics/ods-monitor">ODS接入监控</el-menu-item>
          <el-menu-item index="/analytics/forecast">节日需求预测</el-menu-item>
          <el-menu-item index="/analytics/quota-recommend">配额智能推荐</el-menu-item>
          <el-menu-item index="/analytics/bi-dashboard">BI综合看板</el-menu-item>
        </el-sub-menu>

        <!-- 报表分析 -->
        <el-sub-menu index="report">
          <template #title>
            <el-icon><DataAnalysis /></el-icon>
            <span>报表分析</span>
          </template>
          <el-menu-item index="/report/dashboard">报表总览</el-menu-item>
          <el-menu-item index="/report/turnover">周转率分析</el-menu-item>
          <el-menu-item index="/report/slow-moving">滞销商品</el-menu-item>
          <el-menu-item index="/report/export">数据导出</el-menu-item>
        </el-sub-menu>

        <!-- 工具中心 -->
        <el-sub-menu index="tools">
          <template #title>
            <el-icon><Tools /></el-icon>
            <span>工具中心</span>
          </template>
          <el-menu-item index="/notifications">消息通知</el-menu-item>
          <el-menu-item index="/dashboard-editor">看板编辑器</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-scrollbar>

    <!-- 底部用户信息（展开状态） -->
    <div v-if="!collapsed" class="sidebar-footer">
      <div class="footer-divider"></div>
      <div class="footer-user">
        <el-avatar :size="30" class="footer-avatar">A</el-avatar>
        <div class="footer-user-info">
          <span class="footer-username">管理员</span>
          <span class="footer-role">超级管理员</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Money } from '@element-plus/icons-vue'

defineProps<{
  collapsed: boolean
}>()

const emit = defineEmits<{
  toggle: []
  navigate: []
}>()

const route = useRoute()
const activeMenu = computed(() => route.path)

const onSelect = () => {
  emit('navigate')
}
</script>

<style scoped>
.sidebar-wrap {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #304156;
  overflow: hidden;
}

/* ===== Logo ===== */
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 16px;
  background: #2b3a4b;
  gap: 10px;
  flex-shrink: 0;
  overflow: hidden;
  transition: padding 0.25s;
}
.logo-collapsed {
  padding: 0;
  justify-content: center;
}
.logo-icon-wrap {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #409eff, #667eea);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.logo-icon { font-size: 20px; color: #fff; }
.logo-text {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.logo-title {
  font-size: 14px;
  font-weight: 700;
  color: #fff;
  white-space: nowrap;
}
.logo-sub {
  font-size: 10px;
  color: rgba(255,255,255,0.45);
  white-space: nowrap;
}
.logo-text-enter-active,
.logo-text-leave-active { transition: opacity 0.2s, transform 0.2s; }
.logo-text-enter-from,
.logo-text-leave-to { opacity: 0; transform: translateX(-10px); }

/* ===== 滚动区 ===== */
.menu-scrollbar {
  flex: 1;
}

/* ===== 菜单 ===== */
.sidebar-menu {
  border-right: none !important;
  background: #304156 !important;
}
:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
  color: rgba(255,255,255,0.7) !important;
  height: 44px !important;
  line-height: 44px !important;
  font-size: 13px !important;
}
:deep(.el-menu-item:hover),
:deep(.el-sub-menu__title:hover) {
  background: rgba(255,255,255,0.08) !important;
  color: #fff !important;
}
:deep(.el-menu-item.is-active) {
  background: #409eff !important;
  color: #fff !important;
}
:deep(.el-menu-item.is-active)::before {
  content: '';
  position: absolute;
  left: 0;
  top: 6px;
  bottom: 6px;
  width: 3px;
  background: #fff;
  border-radius: 0 2px 2px 0;
}
:deep(.el-sub-menu .el-menu) {
  background: #1f2d3d !important;
}
:deep(.el-sub-menu .el-menu-item) {
  background: #1f2d3d !important;
  color: rgba(255,255,255,0.6) !important;
  height: 40px !important;
  line-height: 40px !important;
  font-size: 13px !important;
  padding-left: 48px !important;
}
:deep(.el-sub-menu .el-menu-item:hover) {
  background: rgba(255,255,255,0.08) !important;
  color: #fff !important;
}
:deep(.el-sub-menu .el-menu-item.is-active) {
  background: #409eff !important;
  color: #fff !important;
}
:deep(.el-sub-menu__title) {
  padding-left: 16px !important;
}
:deep(.el-menu-item) {
  padding-left: 16px !important;
}
/* 收起状态 */
:deep(.el-menu--collapse .el-menu-item),
:deep(.el-menu--collapse .el-sub-menu__title) {
  padding: 0 !important;
  justify-content: center !important;
}
:deep(.el-menu--collapse) {
  width: 64px !important;
}

/* ===== 底部用户区 ===== */
.sidebar-footer {
  flex-shrink: 0;
  padding-bottom: 8px;
}
.footer-divider {
  height: 1px;
  background: rgba(255,255,255,0.08);
  margin: 0 12px 8px;
}
.footer-user {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 14px;
  cursor: pointer;
  border-radius: 8px;
  margin: 0 8px;
  transition: background 0.2s;
}
.footer-user:hover { background: rgba(255,255,255,0.08); }
.footer-avatar {
  background: linear-gradient(135deg, #409eff, #667eea);
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
}
.footer-user-info {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.footer-username {
  font-size: 12px;
  color: rgba(255,255,255,0.85);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.footer-role {
  font-size: 10px;
  color: rgba(255,255,255,0.4);
  white-space: nowrap;
}
</style>

import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/home',
    redirect: '/dashboard'
  },
  {
    path: '/',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      // ==================== 仪表板 ====================
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表板', icon: 'dashboard' }
      },

      // ==================== 系统管理 ====================
      {
        path: 'system/user',
        name: 'UserManagement',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', icon: 'user' }
      },
      {
        path: 'system/role',
        name: 'RoleManagement',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', icon: 'role' }
      },
      {
        path: 'system/dept',
        name: 'DeptManagement',
        component: () => import('@/views/system/dept/index.vue'),
        meta: { title: '部门管理', icon: 'dept' }
      },
      {
        path: 'system/language',
        name: 'LanguageSettings',
        component: () => import('@/views/system/language/index.vue'),
        meta: { title: '语言设置', icon: 'language' }
      },

      // ==================== 主数据管理 ====================
      {
        path: 'masterdata/product',
        name: 'ProductManagement',
        component: () => import('@/views/masterdata/product/index.vue'),
        meta: { title: '商品管理', icon: 'product' }
      },
      {
        path: 'masterdata/supplier',
        name: 'SupplierManagement',
        component: () => import('@/views/masterdata/supplier/index.vue'),
        meta: { title: '供应商管理', icon: 'supplier' }
      },
      {
        path: 'masterdata/customer',
        name: 'CustomerManagement',
        component: () => import('@/views/masterdata/customer/index.vue'),
        meta: { title: '客户管理', icon: 'customer' }
      },

      // ==================== 库存管理 ====================
      {
        path: 'inventory/stock',
        name: 'StockManagement',
        component: () => import('@/views/inventory/stock/index.vue'),
        meta: { title: '库存查询', icon: 'stock' }
      },
      {
        path: 'inventory/inbound',
        name: 'InboundManagement',
        component: () => import('@/views/inventory/inbound/index.vue'),
        meta: { title: '入库管理', icon: 'inbound' }
      },
      {
        path: 'inventory/outbound',
        name: 'OutboundManagement',
        component: () => import('@/views/inventory/outbound/index.vue'),
        meta: { title: '出库管理', icon: 'outbound' }
      },
      {
        path: 'inventory/lock',
        name: 'StockLockManagement',
        component: () => import('@/views/inventory/lock/index.vue'),
        meta: { title: '库存锁定', icon: 'lock' }
      },

      // ==================== 订单管理系统 ====================
      {
        path: 'oms/purchase',
        name: 'PurchaseOrderManagement',
        component: () => import('@/views/oms/purchase/index.vue'),
        meta: { title: '采购订单', icon: 'purchase' }
      },
      {
        path: 'oms/sales-order',
        name: 'SalesOrderManagement',
        component: () => import('@/views/oms/sales-order/index.vue'),
        meta: { title: '销售订单', icon: 'sales' }
      },
      {
        path: 'oms/sync',
        name: 'StockSyncManagement',
        component: () => import('@/views/oms/sync/index.vue'),
        meta: { title: '库存同步', icon: 'sync' }
      },

      // ==================== 仓库管理系统 ====================
      {
        path: 'wms/receipt',
        name: 'ReceiptManagement',
        component: () => import('@/views/wms/receipt/index.vue'),
        meta: { title: '收货管理', icon: 'receipt' }
      },
      {
        path: 'wms/picking',
        name: 'PickingManagement',
        component: () => import('@/views/wms/picking/index.vue'),
        meta: { title: '拣货管理', icon: 'picking' }
      },
      {
        path: 'wms/inventory',
        name: 'InventoryCheck',
        component: () => import('@/views/wms/inventory/index.vue'),
        meta: { title: '盘点管理', icon: 'inventory' }
      },

      // ==================== 物流管理 ====================
      {
        path: 'logistics/dashboard',
        name: 'LogisticsDashboard',
        component: () => import('@/views/logistics/dashboard/index.vue'),
        meta: { title: '物流总览', icon: 'logistics' }
      },
      {
        path: 'logistics/company',
        name: 'LogisticsCompany',
        component: () => import('@/views/logistics/company/index.vue'),
        meta: { title: '物流公司', icon: 'company' }
      },
      {
        path: 'logistics/tracking',
        name: 'LogisticsTracking',
        component: () => import('@/views/logistics/tracking/index.vue'),
        meta: { title: '物流跟踪', icon: 'tracking' }
      },

      // ==================== 线上商城 ====================
      {
        path: 'mall/home',
        name: 'MallHome',
        component: () => import('@/views/mall/home/index.vue'),
        meta: { title: '商城首页', icon: 'mall' }
      },
      {
        path: 'mall/cart',
        name: 'MallCart',
        component: () => import('@/views/mall/cart/index.vue'),
        meta: { title: '购物车', icon: 'cart' }
      },
      {
        path: 'mall/orders',
        name: 'MallOrders',
        component: () => import('@/views/mall/orders/index.vue'),
        meta: { title: '我的订单', icon: 'orders' }
      },
      {
        path: 'mall/member-tag',
        name: 'MemberTagManagement',
        component: () => import('@/views/mall/member-tag/index.vue'),
        meta: { title: '会员标签管理', icon: 'tag' }
      },
      {
        path: 'mall/member-segment',
        name: 'MemberSegmentManagement',
        component: () => import('@/views/mall/member-segment/index.vue'),
        meta: { title: '会员分群引擎', icon: 'segment' }
      },
      {
        path: 'mall/member-behavior',
        name: 'MemberBehaviorLog',
        component: () => import('@/views/mall/member-behavior/index.vue'),
        meta: { title: '行为埋点分析', icon: 'DataLine' }
      },
      {
        path: 'mall/push-task',
        name: 'PushTask',
        component: () => import('@/views/mall/push-task/index.vue'),
        meta: { title: '定向推送任务', icon: 'Promotion' }
      },
      {
        path: 'mall/pos-terminal',
        name: 'PosTerminal',
        component: () => import('@/views/mall/pos-terminal/index.vue'),
        meta: { title: 'POS门店集成', icon: 'Shop' }
      },

      // ==================== 财务管理 ====================
      {
        path: 'finance/cost',
        name: 'FinanceCost',
        component: () => import('@/views/finance/cost/index.vue'),
        meta: { title: '成本管理', icon: 'cost' }
      },
      {
        path: 'finance/payable',
        name: 'FinancePayable',
        component: () => import('@/views/finance/payable/index.vue'),
        meta: { title: '应付账款', icon: 'payable' }
      },
      {
        path: 'finance/receivable',
        name: 'FinanceReceivable',
        component: () => import('@/views/finance/receivable/index.vue'),
        meta: { title: '应收账款', icon: 'receivable' }
      },
      {
        path: 'finance/transaction',
        name: 'FinanceTransaction',
        component: () => import('@/views/finance/transaction/index.vue'),
        meta: { title: '资金流水', icon: 'transaction' }
      },

      // ==================== 报表分析 ====================
      {
        path: 'report/dashboard',
        name: 'ReportDashboard',
        component: () => import('@/views/report/dashboard/index.vue'),
        meta: { title: '报表总览', icon: 'report' }
      },
      {
        path: 'report/turnover',
        name: 'TurnoverAnalysis',
        component: () => import('@/views/report/turnover/index.vue'),
        meta: { title: '周转率分析', icon: 'turnover' }
      },
      {
        path: 'report/slow-moving',
        name: 'SlowMovingAnalysis',
        component: () => import('@/views/report/slow-moving/index.vue'),
        meta: { title: '滞销商品', icon: 'slow' }
      },
      {
        path: 'report/export',
        name: 'ReportExport',
        component: () => import('@/views/report/export/index.vue'),
        meta: { title: '数据导出', icon: 'export' }
      },

      // ==================== Phase E: 路由引擎强化 ====================
      {
        path: 'oms/routing',
        name: 'OrderRouting',
        component: () => import('@/views/oms/routing/index.vue'),
        meta: { title: '路由模拟器', icon: 'Position' }
      },
      {
        path: 'oms/routing-rules',
        name: 'RoutingRules',
        component: () => import('@/views/oms/routing-rules/index.vue'),
        meta: { title: '路由规则&补货监控', icon: 'Setting' }
      },

      // ==================== 数据中心 (Phase D) ====================
      {
        path: 'analytics/ods-monitor',
        name: 'OdsMonitor',
        component: () => import('@/views/analytics/ods-monitor/index.vue'),
        meta: { title: 'ODS接入监控', icon: 'DataAnalysis' }
      },
      {
        path: 'analytics/forecast',
        name: 'FestivalForecast',
        component: () => import('@/views/analytics/forecast/index.vue'),
        meta: { title: '节日需求预测', icon: 'TrendCharts' }
      },
      {
        path: 'analytics/quota-recommend',
        name: 'QuotaRecommend',
        component: () => import('@/views/analytics/quota-recommend/index.vue'),
        meta: { title: '配额智能推荐', icon: 'Star' }
      },
      {
        path: 'analytics/bi-dashboard',
        name: 'BiDashboard',
        component: () => import('@/views/analytics/bi-dashboard/index.vue'),
        meta: { title: 'BI综合看板', icon: 'Histogram' }
      },

      // ==================== 个人中心 & 系统设置 ====================
      {
        path: 'profile',
        name: 'UserProfile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', icon: 'profile' }
      },
      {
        path: 'settings',
        name: 'SystemSettings',
        component: () => import('@/views/settings/index.vue'),
        meta: { title: '系统设置', icon: 'settings' }
      },

      // ==================== 消息通知 ====================
      {
        path: 'notifications',
        name: 'Notifications',
        component: () => import('@/views/notifications/index.vue'),
        meta: { title: '消息通知', icon: 'bell' }
      },

      // ==================== 看板编辑器 ====================
      {
        path: 'dashboard-editor',
        name: 'DashboardEditor',
        component: () => import('@/views/dashboard-editor/index.vue'),
        meta: { title: '看板编辑器', icon: 'editor' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// Navigation guard
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const token = localStorage.getItem('token')
  
  if (to.path !== '/login' && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router

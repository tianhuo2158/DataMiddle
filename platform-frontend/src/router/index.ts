import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useUserStore } from '../store/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/index.vue'),
    meta: { title: '登录' }
  },

  {
    path: '/',
    component: () => import('../views/layout/index.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('../views/home/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/dashboard/index.vue'),
        meta: { title: '数据大屏', icon: 'Monitor' }
      },
      // 分析大屏（D2 Doris OLAP）
      {
        path: 'analytics',
        name: 'Analytics',
        meta: { title: '分析大屏', icon: 'DataAnalysis' },
        children: [
          {
            path: 'sales',
            name: 'AnalyticsSales',
            component: () => import('../views/analytics/sales-overview.vue'),
            meta: { title: '销售总览', icon: 'TrendCharts' }
          },
          {
            path: 'inventory',
            name: 'AnalyticsInventory',
            component: () => import('../views/analytics/inventory-analysis.vue'),
            meta: { title: '库存分析', icon: 'Box' }
          },
          {
            path: 'purchase',
            name: 'AnalyticsPurchase',
            component: () => import('../views/analytics/purchase-analysis.vue'),
            meta: { title: '采购分析', icon: 'ShoppingCart' }
          },
          {
            path: 'lineage',
            name: 'DataLineage',
            component: () => import('../views/analytics/data-lineage.vue'),
            meta: { title: '数据血缘', icon: 'Share' }
          },
          {
            path: 'quota-dashboard',
            name: 'QuotaDashboard',
            component: () => import('../views/analytics/quota-dashboard.vue'),
            meta: { title: '配额实时大屏', icon: 'Monitor' }
          },
          {
            path: 'rfm-dashboard',
            name: 'RfmDashboard',
            component: () => import('../views/analytics/rfm-dashboard.vue'),
            meta: { title: '会员RFM分层', icon: 'UserFilled' }
          },
          {
            path: 'roi-analysis',
            name: 'RoiAnalysis',
            component: () => import('../views/analytics/roi-analysis.vue'),
            meta: { title: '活动ROI分析', icon: 'TrendCharts' }
          },
          {
            path: 'quota-recommend',
            name: 'QuotaRecommend',
            component: () => import('../views/analytics/quota-recommend.vue'),
            meta: { title: '配额智能推荐', icon: 'MagicStick' }
          },
          {
            path: 'holiday-forecast',
            name: 'HolidayForecast',
            component: () => import('../views/analytics/holiday-forecast.vue'),
            meta: { title: '节日需求预测', icon: 'Calendar' }
          },
          {
            path: 'etl-monitor',
            name: 'EtlMonitor',
            component: () => import('../views/analytics/etl-monitor.vue'),
            meta: { title: 'ETL同步监控', icon: 'Cpu' }
          }
        ]
      },
      // 系统管理
      {
        path: 'system',
        name: 'System',
        meta: { title: '系统管理', icon: 'Setting' },
        children: [
          {
            path: 'user',
            name: 'User',
            component: () => import('../views/system/user/index.vue'),
            meta: { title: '用户管理', icon: 'User' }
          },
          {
            path: 'role',
            name: 'Role',
            component: () => import('../views/system/role/index.vue'),
            meta: { title: '角色管理', icon: 'Avatar' }
          },
          {
            path: 'permission',
            name: 'Permission',
            component: () => import('../views/system/permission/index.vue'),
            meta: { title: '权限管理', icon: 'Lock' }
          },
          {
            path: 'menu',
            name: 'Menu',
            component: () => import('../views/system/menu/index.vue'),
            meta: { title: '菜单管理', icon: 'Menu' }
          },
          {
            path: 'dept',
            name: 'Dept',
            component: () => import('../views/system/dept/index.vue'),
            meta: { title: '部门管理', icon: 'OfficeBuilding' }
          }
        ]
      },
      // 主数据管理
      {
        path: 'masterdata',
        name: 'MasterData',
        meta: { title: '主数据管理', icon: 'Document' },
        children: [
          {
            path: 'product',
            name: 'Product',
            component: () => import('../views/masterdata/product/index.vue'),
            meta: { title: '商品管理', icon: 'Goods' }
          },
          {
            path: 'category',
            name: 'ProductCategory',
            component: () => import('../views/masterdata/category/index.vue'),
            meta: { title: '商品分类', icon: 'Grid' }
          },
          {
            path: 'brand',
            name: 'ProductBrand',
            component: () => import('../views/masterdata/brand/index.vue'),
            meta: { title: '品牌管理', icon: 'Flag' }
          },
          {
            path: 'bom',
            name: 'BomManage',
            component: () => import('../views/masterdata/bom/index.vue'),
            meta: { title: 'BOM物料清单', icon: 'Files' }
          },
          {
            path: 'customer',
            name: 'Customer',
            component: () => import('../views/masterdata/customer/index.vue'),
            meta: { title: '客户管理', icon: 'UserFilled' }
          },
          {
            path: 'supplier',
            name: 'Supplier',
            component: () => import('../views/masterdata/supplier/index.vue'),
            meta: { title: '供应商管理', icon: 'Shop' }
          },
          {
            path: 'warehouse',
            name: 'Warehouse',
            component: () => import('../views/masterdata/warehouse/index.vue'),
            meta: { title: '仓库管理', icon: 'House' }
          },
          {
            path: 'entity',
            name: 'LegalEntity',
            component: () => import('../views/masterdata/entity/index.vue'),
            meta: { title: '法人主体', icon: 'OfficeBuilding' }
          },
          {
            path: 'channel',
            name: 'ChannelManage',
            component: () => import('../views/masterdata/channel/index.vue'),
            meta: { title: '渠道管理', icon: 'Connection' }
          }
        ]
      },
      // 库存管理
      {
        path: 'inventory',
        name: 'Inventory',
        meta: { title: '库存管理', icon: 'Box' },
        children: [
          {
            path: 'stock',
            name: 'Stock',
            component: () => import('../views/inventory/stock/index.vue'),
            meta: { title: '库存查询', icon: 'DataLine' }
          },
          {
            path: 'inbound',
            name: 'Inbound',
            component: () => import('../views/inventory/inbound/index.vue'),
            meta: { title: '入库管理', icon: 'Bottom' }
          },
          {
            path: 'outbound',
            name: 'Outbound',
            component: () => import('../views/inventory/outbound/index.vue'),
            meta: { title: '出库管理', icon: 'Top' }
          },
          {
            path: 'alert',
            name: 'StockAlert',
            component: () => import('../views/inventory/alert/index.vue'),
            meta: { title: '库存预警', icon: 'Warning' }
          },
          {
            path: 'transfer',
            name: 'StockTransfer',
            component: () => import('../views/inventory/transfer/index.vue'),
            meta: { title: '调拨管理', icon: 'Sort' }
          },
          {
            path: 'safety',
            name: 'SafetyStock',
            component: () => import('../views/inventory/safety/index.vue'),
            meta: { title: '安全库存', icon: 'Shield' }
          },
          {
            path: 'batch',
            name: 'BatchManage',
            component: () => import('../views/inventory/batch/index.vue'),
            meta: { title: '批次管理', icon: 'Collection' }
          },
          {
            path: 'stocklock',
            name: 'StockLock',
            component: () => import('../views/inventory/stocklock/index.vue'),
            meta: { title: '超卖防控', icon: 'Lock' }
          },
          {
            path: 'main-warehouse',
            name: 'MainWarehouse',
            component: () => import('../views/inventory/main-warehouse/index.vue'),
            meta: { title: '总仓管理', icon: 'Odometer' }
          },
          {
            path: 'forward',
            name: 'ForwardWarehouse',
            component: () => import('../views/inventory/forward/index.vue'),
            meta: { title: '前置仓', icon: 'Position' }
          },
          {
            path: 'virtual',
            name: 'VirtualWarehouse',
            component: () => import('../views/inventory/virtual/index.vue'),
            meta: { title: '虚拟仓', icon: 'MagicStick' }
          }
        ]
      },
      // 赠品配额管理
      {
        path: 'gift',
        name: 'Gift',
        meta: { title: '赠品管理', icon: 'Present' },
        children: [
          {
            path: 'quota',
            name: 'GiftQuota',
            component: () => import('../views/gift/quota/index.vue'),
            meta: { title: '赠品配额', icon: 'Ticket' }
          },
          {
            path: 'bundle-check',
            name: 'BundleCheck',
            component: () => import('../views/gift/bundle-check/index.vue'),
            meta: { title: '礼盒配额预检', icon: 'Box' }
          }
        ]
      },
      // OMS订单管理
      {
        path: 'oms',
        name: 'OMS',
        meta: { title: '订单管理', icon: 'List' },
        children: [
          {
            path: 'order',
            name: 'Order',
            component: () => import('../views/oms/order/index.vue'),
            meta: { title: '订单列表', icon: 'DocumentCopy' }
          },
          {
            path: 'sync',
            name: 'Sync',
            component: () => import('../views/oms/sync/index.vue'),
            meta: { title: '订单同步', icon: 'Refresh' }
          },
          {
            path: 'routing',
            name: 'OmsRouting',
            component: () => import('../views/oms/routing/index.vue'),
            meta: { title: '路由模拟器', icon: 'Position' }
          },
          {
            path: 'routing-rules',
            name: 'OmsRoutingRules',
            component: () => import('../views/oms/routing-rules/index.vue'),
            meta: { title: '路由规则&补货', icon: 'Setting' }
          }
        ]
      },
      // TMS配送管理
      {
        path: 'tms',
        name: 'TMS',
        meta: { title: 'TMS配送', icon: 'Van' },
        children: [
          {
            path: 'delivery',
            name: 'TmsDelivery',
            component: () => import('../views/tms/delivery/index.vue'),
            meta: { title: '配送管理', icon: 'Truck' }
          }
        ]
      },
      // 采购管理
      {
        path: 'purchase',
        name: 'Purchase',
        meta: { title: '采购管理', icon: 'ShoppingCart' },
        children: [
          {
            path: 'order',
            name: 'PurchaseOrder',
            component: () => import('../views/purchase/order/index.vue'),
            meta: { title: '采购订单', icon: 'Document' }
          },
          {
            path: 'request',
            name: 'PurchaseRequest',
            component: () => import('../views/purchase/request/index.vue'),
            meta: { title: '采购申请', icon: 'EditPen' }
          },
          {
            path: 'receipt',
            name: 'PurchaseReceipt',
            component: () => import('../views/purchase/receipt/index.vue'),
            meta: { title: '采购收货', icon: 'Box' }
          },
          {
            path: 'inbound',
            name: 'PurchaseInbound',
            component: () => import('../views/purchase/inbound/index.vue'),
            meta: { title: '采购入库', icon: 'Bottom' }
          },
          {
            path: 'quality',
            name: 'PurchaseQuality',
            component: () => import('../views/purchase/quality/index.vue'),
            meta: { title: '采购质检', icon: 'CircleCheck' }
          }
        ]
      },
      // 销售管理
      {
        path: 'sales',
        name: 'Sales',
        meta: { title: '销售管理', icon: 'TrendCharts' },
        children: [
          {
            path: 'order',
            name: 'SalesOrder',
            component: () => import('../views/sales/order/index.vue'),
            meta: { title: '销售订单', icon: 'Document' }
          },
          {
            path: 'delivery',
            name: 'SalesDelivery',
            component: () => import('../views/sales/delivery/index.vue'),
            meta: { title: '发货管理', icon: 'Van' }
          },
          {
            path: 'picking',
            name: 'SalesPicking',
            component: () => import('../views/sales/picking/index.vue'),
            meta: { title: '拣货单', icon: 'List' }
          },
          {
            path: 'return',
            name: 'SalesReturn',
            component: () => import('../views/sales/return/index.vue'),
            meta: { title: '退货管理', icon: 'RefreshLeft' }
          },
          {
            path: 'logistics',
            name: 'SalesLogistics',
            component: () => import('../views/sales/logistics/index.vue'),
            meta: { title: '运费配置', icon: 'Setting' }
          }
        ]
      },
      // 生产管理
      {
        path: 'production',
        name: 'Production',
        meta: { title: '生产管理', icon: 'Operation' },
        children: [
          {
            path: 'order',
            name: 'ProductionOrder',
            component: () => import('../views/production/order/index.vue'),
            meta: { title: '生产工单', icon: 'Document' }
          },
          {
            path: 'bom',
            name: 'ProductionBom',
            component: () => import('../views/production/bom/index.vue'),
            meta: { title: '生产商品库', icon: 'Goods' }
          },
          {
            path: 'picking',
            name: 'ProductionPicking',
            component: () => import('../views/production/picking/index.vue'),
            meta: { title: '领料管理', icon: 'Files' }
          },
          {
            path: 'workreport',
            name: 'WorkReport',
            component: () => import('../views/production/workreport/index.vue'),
            meta: { title: '工序报工', icon: 'Tickets' }
          },
          {
            path: 'inbound',
            name: 'ProductionInbound',
            component: () => import('../views/production/inbound/index.vue'),
            meta: { title: '完工入库', icon: 'Bottom' }
          }
        ]
      },
      // 集成对接
      {
        path: 'integration',
        name: 'Integration',
        meta: { title: '系统集成', icon: 'Connection' },
        children: [
          {
            path: 'manage',
            name: 'IntegrationManage',
            component: () => import('../views/integration/index.vue'),
            meta: { title: '对接监控', icon: 'Link' }
          },
          {
            path: 'config',
            name: 'IntegrationConfig',
            component: () => import('../views/integration/config.vue'),
            meta: { title: '供应商配置', icon: 'Setting' }
          }
        ]
      },
      // 质量管理
      {
        path: 'quality',
        name: 'Quality',
        meta: { title: '质量管理', icon: 'Finished' },
        children: [
          {
            path: 'inspection',
            name: 'QualityInspection',
            component: () => import('../views/quality/inspection/index.vue'),
            meta: { title: '质检单管理', icon: 'DocumentChecked' }
          },
          {
            path: 'check',
            name: 'QualityCheck',
            component: () => import('../views/quality/check/index.vue'),
            meta: { title: '质检流程', icon: 'CircleCheck' }
          },
          {
            path: 'nonconforming',
            name: 'NonconformingProduct',
            component: () => import('../views/quality/nonconforming/index.vue'),
            meta: { title: '不合格品单', icon: 'Warning' }
          },
          {
            path: 'unqualified',
            name: 'UnqualifiedProduct',
            component: () => import('../views/quality/unqualified/index.vue'),
            meta: { title: '不合格品处理', icon: 'RefreshLeft' }
          },
          {
            path: 'config',
            name: 'QualityConfig',
            component: () => import('../views/quality/config/index.vue'),
            meta: { title: '质检项配置', icon: 'Setting' }
          },
          {
            path: 'trace',
            name: 'QualityTrace',
            component: () => import('../views/quality/trace/index.vue'),
            meta: { title: '质量追溯', icon: 'Search' }
          }
        ]
      },
      // 报表分析
      {
        path: 'report',
        name: 'Report',
        meta: { title: '报表分析', icon: 'DataAnalysis' },
        children: [
          {
            path: 'stock',
            name: 'StockReport',
            component: () => import('../views/report/stock/index.vue'),
            meta: { title: '库存报表', icon: 'TrendCharts' }
          },
          {
            path: 'sales',
            name: 'SalesReport',
            component: () => import('../views/report/sales/index.vue'),
            meta: { title: '销售报表', icon: 'Histogram' }
          },
          {
            path: 'purchase',
            name: 'PurchaseReport',
            component: () => import('../views/report/purchase/index.vue'),
            meta: { title: '采购报表', icon: 'ShoppingCart' }
          },
          {
            path: 'production',
            name: 'ProductionReport',
            component: () => import('../views/report/production/index.vue'),
            meta: { title: '生产报表', icon: 'Operation' }
          }
        ]
      },
      // 物流管理
      {
        path: 'logistics',
        name: 'Logistics',
        meta: { title: '物流管理', icon: 'Van' },
        children: [
          {
            path: 'company',
            name: 'LogisticsCompany',
            component: () => import('../views/logistics/company/index.vue'),
            meta: { title: '物流公司', icon: 'OfficeBuilding' }
          },
          {
            path: 'track',
            name: 'LogisticsTrack',
            component: () => import('../views/logistics/track/index.vue'),
            meta: { title: '物流跟踪', icon: 'Location' }
          }
        ]
      },
      // 财务管理
      {
        path: 'finance',
        name: 'Finance',
        meta: { title: '财务管理', icon: 'Wallet' },
        children: [
          {
            path: 'payable',
            name: 'AccountPayable',
            component: () => import('../views/finance/payable/index.vue'),
            meta: { title: '应付账款', icon: 'Money' }
          },
          {
            path: 'receivable',
            name: 'AccountReceivable',
            component: () => import('../views/finance/receivable/index.vue'),
            meta: { title: '应收账款', icon: 'Coin' }
          },
          {
            path: 'transaction',
            name: 'TransactionFlow',
            component: () => import('../views/finance/transaction/index.vue'),
            meta: { title: '统一交易流水', icon: 'List' }
          },
          {
            path: 'cost',
            name: 'CostManagement',
            component: () => import('../views/finance/cost/index.vue'),
            meta: { title: '成本管理', icon: 'DataLine' }
          },
          {
            path: 'report',
            name: 'FinanceReport',
            component: () => import('../views/finance/report/index.vue'),
            meta: { title: '报表分析', icon: 'DataAnalysis' }
          },
          {
            path: 'budget',
            name: 'BudgetOverview',
            component: () => import('../views/finance/budget/index.vue'),
            meta: { title: '2026年度预算', icon: 'TrendCharts' }
          },
          {
            path: 'budget/sales',
            name: 'BudgetSales',
            component: () => import('../views/finance/budget/sales.vue'),
            meta: { title: '销售预算明细', icon: 'Goods' }
          },
          {
            path: 'budget/supply',
            name: 'BudgetSupply',
            component: () => import('../views/finance/budget/supply.vue'),
            meta: { title: '供应链计划', icon: 'Box' }
          },
          {
            path: 'budget/inventory',
            name: 'BudgetInventory',
            component: () => import('../views/finance/budget/inventory.vue'),
            meta: { title: '库存基准', icon: 'Histogram' }
          },
          {
            path: 'budget/drilldown',
            name: 'BudgetDrilldown',
            component: () => import('../views/finance/budget/drilldown.vue'),
            meta: { title: '销售穿透追踪', icon: 'DataLine' }
          },
          {
            path: 'budget/bi-history',
            name: 'BudgetBIHistory',
            component: () => import('../views/finance/budget/bi-history.vue'),
            meta: { title: '历史数据对比', icon: 'TrendCharts' }
          },
          {
            path: 'budget/bi-analysis',
            name: 'BudgetBIAnalysis',
            component: () => import('../views/finance/budget/bi-analysis.vue'),
            meta: { title: '多维度BI分析', icon: 'DataBoard' }
          },
          {
            path: 'budget/bi-multi-dimension',
            name: 'BudgetBIMultiDimension',
            component: () => import('../views/finance/budget/bi-multi-dimension.vue'),
            meta: { title: '多维自由拖拽分析', icon: 'Operation' }
          },
          {
            path: 'budget/channel-battle-map',
            name: 'ChannelBattleMap',
            component: () => import('../views/finance/budget/channel-battle-map.vue'),
            meta: { title: '渠道作战地图', icon: 'Compass' }
          },
          {
            path: 'budget/store-daily-card',
            name: 'StoreDailyCard',
            component: () => import('../views/finance/budget/store-daily-card.vue'),
            meta: { title: '门店日度执行卡', icon: 'Shop' }
          },
          {
            path: 'org-structure',
            name: 'OrgStructure',
            component: () => import('../views/finance/org-structure/index.vue'),
            meta: { title: '组织架构', icon: 'OfficeBuilding' }
          }
        ]
      },
      // 预售+虚拟仓管理
      {
        path: 'presale',
        name: 'Presale',
        meta: { title: '预售管理', icon: 'Promotion' },
        children: [
          {
            path: 'activity',
            name: 'PresaleActivity',
            component: () => import('../views/presale/activity/index.vue'),
            meta: { title: '预售活动', icon: 'Calendar' }
          },
          {
            path: 'activity/create',
            name: 'PresaleActivityCreate',
            component: () => import('../views/presale/activity/create.vue'),
            meta: { title: '新建预售活动', icon: 'Plus', hidden: true }
          },
          {
            path: 'order',
            name: 'PresaleOrder',
            component: () => import('../views/presale/order/index.vue'),
            meta: { title: '预售订单', icon: 'List' }
          },
          {
            path: 'quota',
            name: 'VirtualQuota',
            component: () => import('../views/presale/quota/index.vue'),
            meta: { title: '虚拟仓配额', icon: 'Box' }
          },
          {
            path: 'quota/monitor',
            name: 'QuotaMonitor',
            component: () => import('../views/presale/quota/monitor.vue'),
            meta: { title: '配额监控大屏', icon: 'Monitor' }
          },
          {
            path: 'quota/records',
            name: 'QuotaRecords',
            component: () => import('../views/presale/quota/records.vue'),
            meta: { title: '配额流水记录', icon: 'Document' }
          },
          {
            path: 'product-config',
            name: 'PresaleProductConfig',
            component: () => import('../views/presale/product-config/index.vue'),
            meta: { title: '预售商品配置', icon: 'Goods' }
          }
        ]
      },
      // 商城管理（保留纯交易功能）
      {
        path: 'mall',
        name: 'Mall',
        meta: { title: '商城管理', icon: 'ShoppingBag' },
        children: [
          {
            path: 'store',
            name: 'StoreManagement',
            component: () => import('../views/mall/store/index.vue'),
            meta: { title: '门店管理', icon: 'Shop' }
          },
          {
            path: 'cart',
            name: 'MallCart',
            component: () => import('../views/mall/cart/index.vue'),
            meta: { title: '购物车', icon: 'ShoppingCart' }
          },
          {
            path: 'checkout',
            name: 'MallCheckout',
            component: () => import('../views/mall/checkout/index.vue'),
            meta: { title: '结算', icon: 'CreditCard' }
          },
          {
            path: 'my-orders',
            name: 'MyOrders',
            component: () => import('../views/mall/my-orders/index.vue'),
            meta: { title: '我的订单', icon: 'Document' }
          },
          {
            path: 'order',
            name: 'MallOrder',
            component: () => import('../views/mall/order/index.vue'),
            meta: { title: '商城订单(管理)', icon: 'List' }
          },
          {
            path: 'guide-staff',
            name: 'GuideStaff',
            component: () => import('../views/mall/guide-staff/index.vue'),
            meta: { title: '导购员管理', icon: 'UserFilled' }
          },
          {
            path: 'seckill',
            name: 'MallSeckill',
            component: () => import('../views/mall/seckill/index.vue'),
            meta: { title: '秒杀活动管理', icon: 'Timer' }
          },
          {
            path: 'aftersale',
            name: 'MallAfterSale',
            component: () => import('../views/mall/aftersale/index.vue'),
            meta: { title: '售后管理', icon: 'RefreshLeft' }
          },
          {
            path: 'review',
            name: 'MallReview',
            component: () => import('../views/mall/review/index.vue'),
            meta: { title: '商品评价', icon: 'ChatLineSquare' }
          },
          {
            path: 'identity',
            name: 'MemberIdentity',
            component: () => import('../views/mall/identity/index.vue'),
            meta: { title: '身份识别管理', icon: 'Stamp' }
          },
          {
            path: 'memberimport',
            name: 'MemberImport',
            component: () => import('../views/mall/memberimport/index.vue'),
            meta: { title: '会员档案导入', icon: 'Upload' }
          },
          {
            path: 'activity',
            name: 'MallActivity',
            component: () => import('../views/mall/activity/index.vue'),
            meta: { title: '商城活动管理', icon: 'Calendar' }
          },
          {
            path: 'locker',
            name: 'MallLocker',
            component: () => import('../views/mall/locker/index.vue'),
            meta: { title: '门店寄存管理', icon: 'Box' }
          },
          {
            path: 'postal',
            name: 'MallPostal',
            component: () => import('../views/mall/postal/index.vue'),
            meta: { title: '代邮寄管理', icon: 'Promotion' }
          },
          {
            path: 'points-log',
            name: 'MallPointsLog',
            component: () => import('../views/mall/points-log/index.vue'),
            meta: { title: '积分流水管理', icon: 'Coin' }
          },
          {
            path: 'member-points',
            name: 'MemberPoints',
            component: () => import('../views/mall/member-points/index.vue'),
            meta: { title: '积分管理', icon: 'Star' }
          },
          {
            path: 'coupon',
            name: 'MallCoupon',
            component: () => import('../views/mall/coupon/index.vue'),
            meta: { title: '优惠券模板管理', icon: 'Ticket' }
          }
        ]
      },
      // B端分销系统
      {
        path: 'distributor',
        name: 'Distributor',
        meta: { title: 'B端分销系统', icon: 'Connection' },
        children: [
          {
            path: 'manage',
            name: 'DistributorManage',
            component: () => import('../views/distributor/index.vue'),
            meta: { title: '分销商管理', icon: 'UserFilled' }
          },
          {
            path: 'order',
            name: 'DistributorOrder',
            component: () => import('../views/distributor/order.vue'),
            meta: { title: '分销订单', icon: 'Document' }
          },
          {
            path: 'receivable',
            name: 'DistributorReceivable',
            component: () => import('../views/distributor/receivable.vue'),
            meta: { title: '应收对账', icon: 'Money' }
          }
        ]
      },
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/home'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  // 拦截外链菜单触发的路由跳转，直接取消导航（留在当前页）
  if (to.path === '/crm-portal-ext') {
    next(false)
    return
  }

  if (to.path === '/login') {
    next()
  } else {
    if (userStore.token) {
      next()
    } else {
      next('/login')
    }
  }
})

export default router

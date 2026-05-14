<template>
  <div class="layout-container">
    <!-- 顶部导航栏 -->
    <el-header class="layout-header">
      <div class="header-left">
        <el-icon class="menu-icon" @click="toggleSidebar">
          <Fold v-if="!isCollapse" />
          <Expand v-else />
        </el-icon>
        <div class="logo-area">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" width="20" height="20" class="logo-icon">
            <path d="M21 16V8a2 2 0 00-1-1.73l-7-4a2 2 0 00-2 0l-7 4A2 2 0 003 8v8a2 2 0 001 1.73l7 4a2 2 0 002 0l7-4A2 2 0 0021 16z"/>
            <polyline points="7.5,4.21 12,6.81 16.5,4.21"/>
            <line x1="12" y1="22.08" x2="12" y2="12"/>
          </svg>
          <span class="system-title">供应链数据中心</span>
        </div>
      </div>
      
      <div class="header-right">
        <div class="header-status">
          <span class="status-dot"></span>
          <span class="status-text">系统运行正常</span>
        </div>
        <el-dropdown @command="handleCommand">
          <div class="user-info">
            <el-avatar :size="30" :src="userStore.userInfo?.avatar" class="user-avatar">
              <el-icon><User /></el-icon>
            </el-avatar>
            <span class="username">{{ userStore.userInfo?.username || 'Admin' }}</span>
            <el-icon class="arrow-down"><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>
                个人中心
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    
    <el-container class="main-container">
      <!-- 左侧菜单 -->
      <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-sidebar">
        <!-- Logo区域 -->
        <div class="sidebar-logo" v-show="!isCollapse">
          <svg viewBox="0 0 24 24" fill="none" stroke="#36d1dc" stroke-width="1.5" width="22" height="22">
            <path d="M21 16V8a2 2 0 00-1-1.73l-7-4a2 2 0 00-2 0l-7 4A2 2 0 003 8v8a2 2 0 001 1.73l7 4a2 2 0 002 0l7-4A2 2 0 0021 16z"/>
            <polyline points="7.5,4.21 12,6.81 16.5,4.21"/>
            <line x1="12" y1="22.08" x2="12" y2="12"/>
          </svg>
          <div class="sidebar-logo-text">
            <div class="sidebar-logo-title">供应链数据中心</div>
            <div class="sidebar-logo-sub">Supply Chain Platform</div>
          </div>
        </div>
        <div class="sidebar-logo sidebar-logo-collapsed" v-show="isCollapse">
          <svg viewBox="0 0 24 24" fill="none" stroke="#36d1dc" stroke-width="1.5" width="22" height="22">
            <path d="M21 16V8a2 2 0 00-1-1.73l-7-4a2 2 0 00-2 0l-7 4A2 2 0 003 8v8a2 2 0 001 1.73l7 4a2 2 0 002 0l7-4A2 2 0 0021 16z"/>
          </svg>
        </div>

        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :collapse-transition="false"
          background-color="#0f1729"
          text-color="rgba(255,255,255,0.65)"
          active-text-color="#36d1dc"
          class="sidebar-menu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="/home">
            <el-icon><HomeFilled /></el-icon>
            <template #title>首页</template>
          </el-menu-item>

          <el-menu-item index="/dashboard">
            <el-icon><Monitor /></el-icon>
            <template #title>数据大屏</template>
          </el-menu-item>

          <el-sub-menu index="analytics">
            <template #title>
              <el-icon><DataAnalysis /></el-icon>
              <span>分析大屏</span>
            </template>
            <el-menu-item index="/analytics/sales">
              <el-icon><TrendCharts /></el-icon>
              销售总览
            </el-menu-item>
            <el-menu-item index="/analytics/inventory">
              <el-icon><Box /></el-icon>
              库存分析
            </el-menu-item>
            <el-menu-item index="/analytics/purchase">
              <el-icon><ShoppingCart /></el-icon>
              采购分析
            </el-menu-item>
            <el-menu-item index="/analytics/lineage">
              <el-icon><Share /></el-icon>
              数据血缘
            </el-menu-item>
            <el-menu-item index="/analytics/quota-dashboard">
              <el-icon><Monitor /></el-icon>
              配额实时大屏
            </el-menu-item>
            <el-menu-item index="/analytics/rfm-dashboard">
              <el-icon><UserFilled /></el-icon>
              会员RFM分层
            </el-menu-item>
            <el-menu-item index="/analytics/roi-analysis">
              <el-icon><TrendCharts /></el-icon>
              活动ROI分析
            </el-menu-item>
            <el-menu-item index="/analytics/quota-recommend">
              <el-icon><MagicStick /></el-icon>
              配额智能推荐
            </el-menu-item>
            <el-menu-item index="/analytics/holiday-forecast">
              <el-icon><Calendar /></el-icon>
              节日需求预测
            </el-menu-item>
            <el-menu-item index="/analytics/etl-monitor">
              <el-icon><Cpu /></el-icon>
              ETL同步监控
            </el-menu-item>
          </el-sub-menu>

          <el-menu-item index="finance-report" @click="openFinanceReport">
            <el-icon><TrendCharts /></el-icon>
            <template #title>财务经营大屏</template>
          </el-menu-item>

          <el-menu-item index="budget-report" @click="openBudgetReport">
            <el-icon><DataAnalysis /></el-icon>
            <template #title>经营预算</template>
          </el-menu-item>

          <el-menu-item index="procurement-budget" @click="openProcurementBudget">
            <el-icon><ShoppingCart /></el-icon>
            <template #title>采购预算</template>
          </el-menu-item>

          <el-menu-item index="/finance/org-structure">
            <el-icon><OfficeBuilding /></el-icon>
            <template #title>组织架构</template>
          </el-menu-item>

          <!-- 分组：基础数据 -->
          <div class="menu-group-label" v-show="!isCollapse">基础数据</div>
          
          <el-sub-menu index="masterdata">
            <template #title>
              <el-icon><Document /></el-icon>
              <span>主数据管理</span>
            </template>
            <el-menu-item index="/masterdata/product">商品管理</el-menu-item>
            <el-menu-item index="/masterdata/category">商品分类</el-menu-item>
            <el-menu-item index="/masterdata/brand">品牌管理</el-menu-item>
            <el-menu-item index="/masterdata/bom">BOM物料清单</el-menu-item>
            <el-menu-item index="/masterdata/customer">客户管理</el-menu-item>
            <el-menu-item index="/masterdata/supplier">供应商管理</el-menu-item>
            <el-menu-item index="/masterdata/warehouse">仓库管理</el-menu-item>
            <el-menu-item index="/masterdata/entity">法人主体</el-menu-item>
            <el-menu-item index="/masterdata/channel">渠道管理</el-menu-item>
          </el-sub-menu>

          <!-- 分组：业务管理 -->
          <div class="menu-group-label" v-show="!isCollapse">业务管理</div>

          <el-sub-menu index="inventory">
            <template #title>
              <el-icon><Box /></el-icon>
              <span>库存管理</span>
            </template>
            <el-menu-item index="/inventory/stock">库存查询</el-menu-item>
            <el-menu-item index="/inventory/inbound">入库管理</el-menu-item>
            <el-menu-item index="/inventory/outbound">出库管理</el-menu-item>
            <el-menu-item index="/inventory/alert">库存预警</el-menu-item>
            <el-menu-item index="/inventory/transfer">调拨管理</el-menu-item>
            <el-menu-item index="/inventory/safety">安全库存</el-menu-item>
            <el-menu-item index="/inventory/batch">批次管理</el-menu-item>
            <el-menu-item index="/inventory/stocklock">超卖防控</el-menu-item>
            <el-menu-item index="/inventory/main-warehouse">总仓管理</el-menu-item>
            <el-menu-item index="/inventory/forward">前置仓</el-menu-item>
            <el-menu-item index="/inventory/virtual">虚拟仓</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="gift">
            <template #title>
              <el-icon><Present /></el-icon>
              <span>赠品管理</span>
            </template>
            <el-menu-item index="/gift/quota">赠品配额</el-menu-item>
            <el-menu-item index="/gift/bundle-check">礼盒配额预检</el-menu-item>
          </el-sub-menu>
          
          <el-sub-menu index="oms">
            <template #title>
              <el-icon><List /></el-icon>
              <span>订单管理</span>
            </template>
            <el-menu-item index="/oms/order">订单列表</el-menu-item>
            <el-menu-item index="/oms/sync">订单同步</el-menu-item>
            <el-menu-item index="/oms/routing">路由模拟器</el-menu-item>
            <el-menu-item index="/oms/routing-rules">路由规则&amp;补货</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="tms">
            <template #title>
              <el-icon><Van /></el-icon>
              <span>TMS配送</span>
            </template>
            <el-menu-item index="/tms/delivery">配送管理</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="purchase">
            <template #title>
              <el-icon><ShoppingCart /></el-icon>
              <span>采购管理</span>
            </template>
            <el-menu-item index="/purchase/order">采购订单</el-menu-item>
            <el-menu-item index="/purchase/request">采购申请</el-menu-item>
            <el-menu-item index="/purchase/receipt">采购收货</el-menu-item>
            <el-menu-item index="/purchase/inbound">采购入库</el-menu-item>
            <el-menu-item index="/purchase/quality">采购质检</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="sales">
            <template #title>
              <el-icon><TrendCharts /></el-icon>
              <span>销售管理</span>
            </template>
            <el-menu-item index="/sales/order">销售订单</el-menu-item>
            <el-menu-item index="/sales/delivery">发货管理</el-menu-item>
            <el-menu-item index="/sales/picking">拣货单</el-menu-item>
            <el-menu-item index="/sales/return">退货管理</el-menu-item>
            <el-menu-item index="/sales/logistics">运费配置</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="production">
            <template #title>
              <el-icon><Operation /></el-icon>
              <span>生产管理</span>
            </template>
            <el-menu-item index="/production/order">生产工单</el-menu-item>
            <el-menu-item index="/production/bom">生产商品库</el-menu-item>
            <el-menu-item index="/production/picking">领料管理</el-menu-item>
            <el-menu-item index="/production/workreport">工序报工</el-menu-item>
            <el-menu-item index="/production/inbound">完工入库</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="presale">
            <template #title>
              <el-icon><Promotion /></el-icon>
              <span>预售管理</span>
            </template>
            <el-menu-item index="/presale/activity">预售活动</el-menu-item>
            <el-menu-item index="/presale/product-config">预售商品配置</el-menu-item>
            <el-menu-item index="/presale/order">预售订单</el-menu-item>
            <el-menu-item index="/presale/quota">虚拟仓配额</el-menu-item>
            <el-menu-item index="/presale/quota/monitor">配额监控大屏</el-menu-item>
            <el-menu-item index="/presale/quota/records">配额流水记录</el-menu-item>
          </el-sub-menu>

          <!-- 分组：质量与物流 -->
          <div class="menu-group-label" v-show="!isCollapse">质量与物流</div>

          <el-sub-menu index="quality">
            <template #title>
              <el-icon><Finished /></el-icon>
              <span>质量管理</span>
            </template>
            <el-menu-item index="/quality/inspection">质检单管理</el-menu-item>
            <el-menu-item index="/quality/check">质检流程</el-menu-item>
            <el-menu-item index="/quality/nonconforming">不合格品单</el-menu-item>
            <el-menu-item index="/quality/unqualified">不合格品处理</el-menu-item>
            <el-menu-item index="/quality/config">质检项配置</el-menu-item>
            <el-menu-item index="/quality/trace">质量追溯</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="logistics">
            <template #title>
              <el-icon><Van /></el-icon>
              <span>物流管理</span>
            </template>
            <el-menu-item index="/logistics/company">物流公司</el-menu-item>
            <el-menu-item index="/logistics/track">物流跟踪</el-menu-item>
          </el-sub-menu>

          <!-- 分组：财务管理 -->
          <div class="menu-group-label" v-show="!isCollapse">财务管理</div>

          <el-sub-menu index="finance">
            <template #title>
              <el-icon><Wallet /></el-icon>
              <span>财务管理</span>
            </template>
            <el-menu-item index="/finance/payable">应付账款</el-menu-item>
            <el-menu-item index="/finance/receivable">应收账款</el-menu-item>
            <el-menu-item index="/finance/transaction">统一交易流水</el-menu-item>
            <el-menu-item index="/finance/cost">成本管理</el-menu-item>
            <el-sub-menu index="finance-budget">
              <template #title>📊 2026年度预算</template>
              <el-menu-item index="/finance/budget">预算总览</el-menu-item>
              <el-menu-item index="/finance/budget/sales">销售预算明细</el-menu-item>
              <el-menu-item index="/finance/budget/supply">供应链计划</el-menu-item>
              <el-menu-item index="/finance/budget/inventory">库存基准</el-menu-item>
              <el-menu-item index="/finance/budget/drilldown">销售穿透追踪</el-menu-item>
              <el-menu-item index="/finance/budget/bi-history">历史数据对比</el-menu-item>
              <el-menu-item index="/finance/budget/bi-analysis">多维度BI分析</el-menu-item>
              <el-menu-item index="/finance/budget/channel-battle-map">渠道作战地图</el-menu-item>
              <el-menu-item index="/finance/budget/store-daily-card">门店日度执行卡</el-menu-item>
            </el-sub-menu>
          </el-sub-menu>

          <!-- 分组：商城与分析 -->
          <div class="menu-group-label" v-show="!isCollapse">商城与分析</div>

          <el-sub-menu index="mall">
            <template #title>
              <el-icon><Goods /></el-icon>
              <span>商城管理</span>
            </template>
            <!-- 用户购物流程 -->
            <el-menu-item index="/mall/cart">购物车</el-menu-item>
            <el-menu-item index="/mall/checkout">结算页</el-menu-item>
            <el-menu-item index="/mall/my-orders">我的订单</el-menu-item>
            <el-menu-item index="/mall/store">门店管理</el-menu-item>
            <el-menu-item index="/mall/order">商城订单(管理)</el-menu-item>
            <el-menu-item index="/mall/guide-staff">导购员管理</el-menu-item>
            <el-menu-item index="/mall/seckill">秒杀活动管理</el-menu-item>
            <el-menu-item index="/mall/aftersale">售后管理</el-menu-item>
            <el-menu-item index="/mall/review">商品评价</el-menu-item>
            <el-menu-item index="/mall/identity">身份识别管理</el-menu-item>
            <el-menu-item index="/mall/memberimport">会员档案导入</el-menu-item>
            <el-menu-item index="/mall/activity">商城活动管理</el-menu-item>
            <el-menu-item index="/mall/locker">门店寄存管理</el-menu-item>
            <el-menu-item index="/mall/postal">代邮寄管理</el-menu-item>
            <el-menu-item index="/mall/points-log">积分流水管理</el-menu-item>
            <el-menu-item index="/mall/member-points">积分管理</el-menu-item>
            <el-menu-item index="/mall/coupon">优惠券模板管理</el-menu-item>
          </el-sub-menu>

          <!-- B端分销系统 -->
          <el-sub-menu index="distributor">
            <template #title>
              <el-icon><Connection /></el-icon>
              <span>B端分销系统</span>
            </template>
            <el-menu-item index="/distributor/manage">分销商管理</el-menu-item>
            <el-menu-item index="/distributor/order">分销订单</el-menu-item>
            <el-menu-item index="/distributor/receivable">应收对账</el-menu-item>
          </el-sub-menu>

          <!-- CRM客户关系管理系统（独立部署，独立端口）跳转入口 -->
          <div class="menu-group-label" v-show="!isCollapse">CRM客户关系</div>

          <div class="crm-portal-item" @click="openCrmPortal">
            <el-icon><Link /></el-icon>
            <span v-show="!isCollapse" class="crm-portal-text">
              CRM客户关系管理
              <el-tag size="small" type="primary" class="crm-tag">独立系统</el-tag>
            </span>
          </div>

          <el-sub-menu index="report">
            <template #title>
              <el-icon><DataAnalysis /></el-icon>
              <span>报表分析</span>
            </template>
            <el-menu-item index="/report/stock">库存报表</el-menu-item>
            <el-menu-item index="/report/sales">销售报表</el-menu-item>
            <el-menu-item index="/report/purchase">采购报表</el-menu-item>
            <el-menu-item index="/report/production">生产报表</el-menu-item>
          </el-sub-menu>

          <!-- 分组：系统 -->
          <div class="menu-group-label" v-show="!isCollapse">系统</div>

          <el-sub-menu index="system">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>系统管理</span>
            </template>
            <el-menu-item index="/system/user">用户管理</el-menu-item>
            <el-menu-item index="/system/role">角色管理</el-menu-item>
            <el-menu-item index="/system/permission">权限管理</el-menu-item>
            <el-menu-item index="/system/menu">菜单管理</el-menu-item>
            <el-menu-item index="/system/dept">部门管理</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="integration">
            <template #title>
              <el-icon><Connection /></el-icon>
              <span>系统集成</span>
            </template>
            <el-menu-item index="/integration/manage">对接监控</el-menu-item>
            <el-menu-item index="/integration/config">供应商配置</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-aside>
      
      <!-- 主内容区 -->
      <el-main :class="['layout-main', { 'layout-main-home': isHome }]">
        <router-view v-slot="{ Component }">
          <component :is="Component" />
        </router-view>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../../store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)

const activeMenu = computed(() => route.path)
const isHome = computed(() => route.path === '/home' || route.path === '/finance/budget/bi-analysis')

const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
}

const openFinanceReport = () => {
  window.open('/caiwureport.html', '_blank')
}

const openBudgetReport = () => {
  window.open('/budget-2026-2027.html', '_blank')
}

const openProcurementBudget = () => {
  window.open('/procurement-budget-2026.html', '_blank')
}

const openCrmPortal = () => {
  // SSO跳转：携带当前平台Token，CRM系统自动完成身份验证
  const token = localStorage.getItem('token') || localStorage.getItem('access_token') || ''
  const username = userStore.userInfo?.username || ''
  // 开发环境：CRM独立跑在5174端口，路由无/crm前缀
  // 生产环境：CRM部署在 /crm/ 子路径下
  const isDev = window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1'
  const crmBase = isDev
    ? `http://${window.location.hostname}:5174`
    : `${window.location.origin}/crm`
  // 构建跳转URL：携带token和用户信息
  const redirectUrl = `${crmBase}/login?from=platform&token=${encodeURIComponent(token)}&user=${encodeURIComponent(username)}`
  window.open(redirectUrl, '_blank')
}

// el-menu 不使用 router 模式，手动处理路由跳转
const externalMenuKeys = ['/crm-portal-ext', 'finance-report', 'budget-report', 'procurement-budget']
const handleMenuSelect = (index: string) => {
  // 外链菜单不做路由跳转，由各自的 @click 处理
  if (externalMenuKeys.includes(index)) return
  // 其他菜单手动跳转路由
  if (index && index.startsWith('/')) {
    router.push(index)
  }
}

const handleCommand = async (command: string) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(async () => {
      await userStore.logout()
      ElMessage.success('退出成功')
      router.push('/login')
    }).catch(() => {
      // 取消退出
    })
  } else if (command === 'profile') {
    ElMessage.info('个人中心功能开发中')
  }
}
</script>

<style scoped lang="scss">
.layout-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

/* ===== Header ===== */
.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  padding: 0 20px;
  z-index: 100;
  box-shadow: 0 1px 8px rgba(0,0,0,0.06);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.menu-icon {
  font-size: 18px;
  cursor: pointer;
  color: #909399;
  padding: 4px;
  border-radius: 4px;
  transition: all 0.2s;

  &:hover {
    color: #36d1dc;
    background: rgba(54,209,220,0.08);
  }
}

.logo-area {
  display: flex;
  align-items: center;
  gap: 8px;

  .logo-icon {
    stroke: #36d1dc;
  }

  .system-title {
    font-size: 16px;
    font-weight: 700;
    color: #1a2a4a;
    letter-spacing: 0.5px;
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-status {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 10px;
  background: rgba(103,194,58,0.08);
  border-radius: 20px;
  border: 1px solid rgba(103,194,58,0.2);

  .status-dot {
    width: 7px;
    height: 7px;
    border-radius: 50%;
    background: #67c23a;
    box-shadow: 0 0 0 2px rgba(103,194,58,0.25);
    animation: pulse 2s infinite;
  }

  .status-text {
    font-size: 12px;
    color: #67c23a;
    font-weight: 500;
  }
}

@keyframes pulse {
  0%, 100% { box-shadow: 0 0 0 2px rgba(103,194,58,0.25); }
  50% { box-shadow: 0 0 0 4px rgba(103,194,58,0.1); }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: background 0.2s;

  &:hover { background: #f5f7fa; }

  .username {
    font-size: 13px;
    color: #606266;
    font-weight: 500;
  }

  .arrow-down {
    font-size: 12px;
    color: #c0c4cc;
  }
}

/* ===== Sidebar ===== */
.main-container {
  flex: 1;
  overflow: hidden;
  height: 0;
}

.layout-sidebar {
  background: #0f1729;
  transition: width 0.3s;
  overflow-x: hidden;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 12px rgba(0,0,0,0.18);

  &::-webkit-scrollbar { width: 4px; }
  &::-webkit-scrollbar-track { background: transparent; }
  &::-webkit-scrollbar-thumb { background: rgba(255,255,255,0.1); border-radius: 2px; }
}

/* sidebar logo */
.sidebar-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(255,255,255,0.06);
  flex-shrink: 0;
  min-height: 64px;
}

.sidebar-logo-collapsed {
  justify-content: center;
  padding: 16px;
}

.sidebar-logo-text {
  .sidebar-logo-title {
    font-size: 13px;
    font-weight: 700;
    color: #fff;
    line-height: 1.3;
    white-space: nowrap;
  }
  .sidebar-logo-sub {
    font-size: 10px;
    color: rgba(54,209,220,0.6);
    margin-top: 2px;
    letter-spacing: 0.5px;
    white-space: nowrap;
  }
}

/* menu group labels */
.menu-group-label {
  padding: 14px 20px 4px;
  font-size: 10px;
  letter-spacing: 2px;
  color: rgba(255,255,255,0.25);
  text-transform: uppercase;
  font-weight: 600;
  user-select: none;
}

/* sidebar menu */
.sidebar-menu {
  border-right: none !important;
  flex: 1;

  :deep(.el-menu-item) {
    height: 42px;
    line-height: 42px;
    margin: 2px 8px;
    border-radius: 6px;
    width: calc(100% - 16px) !important;
    padding-left: 16px !important;
    color: rgba(255,255,255,0.6);
    font-size: 13px;
    transition: all 0.2s;

    &:hover {
      background: rgba(54,209,220,0.1) !important;
      color: rgba(255,255,255,0.9) !important;
    }

    &.is-active {
      background: linear-gradient(135deg, rgba(54,209,220,0.2), rgba(91,134,229,0.15)) !important;
      color: #36d1dc !important;

      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 6px;
        bottom: 6px;
        width: 3px;
        border-radius: 0 2px 2px 0;
        background: #36d1dc;
      }
    }
  }

  :deep(.el-sub-menu__title) {
    height: 42px;
    line-height: 42px;
    margin: 2px 8px;
    border-radius: 6px;
    width: calc(100% - 16px) !important;
    padding-left: 16px !important;
    color: rgba(255,255,255,0.6);
    font-size: 13px;
    transition: all 0.2s;
    box-sizing: border-box;

    &:hover {
      background: rgba(255,255,255,0.06) !important;
      color: rgba(255,255,255,0.9) !important;
    }
  }

  :deep(.el-sub-menu.is-active > .el-sub-menu__title) {
    color: #36d1dc !important;
  }

  :deep(.el-sub-menu .el-menu-item) {
    padding-left: 44px !important;
    height: 38px;
    line-height: 38px;
    font-size: 12px;
  }

  :deep(.el-menu--inline) {
    background: rgba(0,0,0,0.15) !important;
    border-radius: 6px;
    margin: 2px 8px;
    width: calc(100% - 16px) !important;
    overflow: hidden;

    .el-menu-item {
      margin: 1px 0 !important;
      width: 100% !important;
      border-radius: 4px;
    }
  }

  :deep(.el-sub-menu__icon-arrow) {
    color: rgba(255,255,255,0.3);
  }

  :deep(.el-icon) {
    color: inherit;
  }
}

/* ===== Main Content ===== */
.layout-main {
  background: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
  height: 100%;
  box-sizing: border-box;
}

.layout-main-home {
  background: transparent;
  padding: 0;
  overflow-y: auto;
  height: 100%;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* CRM独立入口样式 */
.crm-portal-item {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 4px;
  padding: 0 20px;
  height: 50px;
  cursor: pointer;
  color: rgba(255,255,255,0.65);
  background: linear-gradient(135deg, rgba(54,209,220,0.12), rgba(91,134,229,0.12));
  border: 1px solid rgba(54,209,220,0.2);
  border-radius: 4px;
  transition: all 0.2s;

  .el-icon {
    color: #36d1dc;
    font-size: 16px;
    flex-shrink: 0;
  }

  &:hover {
    background: linear-gradient(135deg, rgba(54,209,220,0.22), rgba(91,134,229,0.22));
    border-color: rgba(54,209,220,0.4);
    color: #36d1dc;
  }
}

.crm-portal-text {
  display: flex;
  align-items: center;
  font-size: 14px;
  white-space: nowrap;
}

.crm-tag {
  margin-left: 6px;
  font-size: 10px;
  padding: 0 4px;
  height: 16px;
  line-height: 16px;
}
</style>

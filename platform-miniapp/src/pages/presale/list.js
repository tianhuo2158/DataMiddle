// Presale activity list page
const app = getApp()

// Status mapping: backend status → frontend tab key
const STATUS_MAP = {
  'ACTIVE':   'ongoing',
  'BALANCE':  'ongoing',
  'SHIPPING': 'ongoing',
  'DRAFT':    'upcoming',
  'ENDED':    'ended',
  'CANCELLED':'ended'
}

Page({
  data: {
    activeTab: 'ongoing',
    tabIndicatorLeft: 0,
    loading: false,
    activityList: [],
    hasMore: false,
    pageNum: 1
  },

  onLoad() {
    this.loadActivities()
  },

  onShow() {
    this.loadActivities()
  },

  // Switch tab
  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    const leftMap = { ongoing: 0, upcoming: 250, ended: 500 }
    this.setData({
      activeTab: tab,
      tabIndicatorLeft: leftMap[tab] || 0,
      activityList: [],
      pageNum: 1
    })
    this.loadActivities()
  },

  // Load activity list from backend
  loadActivities() {
    const { activeTab } = this.data
    const statusFilter = {
      ongoing:  'ACTIVE,BALANCE,SHIPPING',
      upcoming: 'DRAFT',
      ended:    'ENDED,CANCELLED'
    }[activeTab]

    this.setData({ loading: true })

    app.request({
      url: `/presale/activity/page?pageNum=1&pageSize=20&status=${statusFilter}`
    }).then(res => {
      if (res && res.code === 200 && res.data) {
        const records = res.data.records || []
        const list = records.map(item => this._formatActivity(item))
        this.setData({ activityList: list, loading: false })
      } else {
        this.setData({ loading: false })
      }
    }).catch(() => {
      this.setData({ loading: false })
      wx.showToast({ title: '加载失败，请重试', icon: 'none' })
    })
  },

  // Format backend activity data for display
  _formatActivity(item) {
    const tabKey = STATUS_MAP[item.status] || 'ended'
    const statusTextMap = {
      ACTIVE:    '预售中',
      BALANCE:   '待付尾款',
      SHIPPING:  '发货中',
      DRAFT:     '即将开始',
      ENDED:     '已结束',
      CANCELLED: '已取消'
    }
    const btnTextMap = {
      ACTIVE:    '立即预订',
      BALANCE:   '支付尾款',
      SHIPPING:  '查看进度',
      DRAFT:     '到期提醒',
      ENDED:     '已结束',
      CANCELLED: '已结束'
    }

    // Get product info from activityProducts if available
    const products = item.products || []
    const firstProduct = products[0] || {}

    const totalQuota = item.totalPresaleQty || 0
    const soldQty    = item.currentPresaleQty || 0
    const remainQuota = Math.max(0, totalQuota - soldQty)
    const quotaPercent = totalQuota > 0 ? Math.round((remainQuota / totalQuota) * 100) : 0

    return {
      id:            item.id,
      activityName:  item.activityName,
      description:   item.description || '',
      coverImage:    firstProduct.productImage || item.coverImage || '',
      depositAmount: firstProduct.depositAmount || item.depositAmount || '0',
      presalePrice:  firstProduct.presalePrice  || '0',
      originalPrice: firstProduct.originalPrice || '0',
      deliveryDate:  item.shipStart ? item.shipStart.substring(0, 10) : '',
      remainQuota,
      totalQuota,
      quotaPercent,
      status:        tabKey,
      statusKey:     tabKey,
      statusText:    statusTextMap[item.status] || '未知',
      btnText:       btnTextMap[item.status]    || '查看'
    }
  },

  // Navigate to detail
  goDetail(e) {
    const id = e.currentTarget.dataset.id
    const item = this.data.activityList.find(a => a.id == id)
    if (item && item.statusKey === 'ended') return
    wx.navigateTo({ url: `/pages/presale/detail?id=${id}` })
  },

  // Navigate to my orders
  goMyOrders() {
    wx.navigateTo({ url: '/pages/presale/my-orders' })
  }
})

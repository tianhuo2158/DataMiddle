// My presale orders page
const app = getApp()

const STATUS_LABEL = {
  PENDING_DEPOSIT:   { text: '待付定金',   tab: 'deposit_pending' },
  DEPOSIT_PAID:      { text: '定金已付',   tab: 'deposit_paid'    },
  PENDING_BALANCE:   { text: '待付尾款',   tab: 'tail_pending'    },
  BALANCE_PAID:      { text: '尾款已付',   tab: 'completed'       },
  SHIPPING:          { text: '发货中',     tab: 'completed'       },
  COMPLETED:         { text: '已完成',     tab: 'completed'       },
  CANCELLED:         { text: '已取消',     tab: 'completed'       },
  REFUNDING:         { text: '退款中',     tab: 'completed'       },
  REFUNDED:          { text: '已退款',     tab: 'completed'       },
  DEPOSIT_REFUNDED:  { text: '定金已退',   tab: 'completed'       }
}

Page({
  data: {
    activeTab: 'all',
    orderList: [],
    loading: false
  },

  onLoad() {
    this.loadOrders()
  },

  onShow() {
    this.loadOrders()
  },

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab, orderList: [] })
    this.loadOrders()
  },

  loadOrders() {
    const userId = wx.getStorageSync('userId')
    if (!userId) {
      // Not logged in - show empty
      this.setData({ orderList: [] })
      return
    }

    const { activeTab } = this.data
    // Map frontend tab to backend status filter
    const statusFilter = {
      all:             '',
      deposit_paid:    'DEPOSIT_PAID',
      tail_pending:    'PENDING_BALANCE',
      completed:       'BALANCE_PAID,SHIPPING,COMPLETED,CANCELLED'
    }[activeTab] || ''

    const url = `/presale/order/page?userId=${userId}${statusFilter ? '&status=' + statusFilter : ''}&pageNum=1&pageSize=50`

    this.setData({ loading: true })
    app.request({ url }).then(res => {
      if (res && res.code === 200) {
        const records = (res.data && res.data.records) || (Array.isArray(res.data) ? res.data : [])
        const list = records.map(o => this._formatOrder(o))
        this.setData({ orderList: list, loading: false })
      } else {
        this.setData({ loading: false })
      }
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  _formatOrder(o) {
    const statusInfo = STATUS_LABEL[o.status] || { text: o.status, tab: 'all' }
    return {
      id:              o.id,
      orderNo:         o.presaleOrderNo,
      activityName:    o.productName || '预售商品',
      coverImage:      o.coverImage  || '',
      depositAmount:   parseFloat(o.depositAmount  || 0).toFixed(2),
      balanceAmount:   parseFloat(o.balanceAmount  || 0).toFixed(2),
      presalePrice:    parseFloat(o.unitPrice       || 0).toFixed(2),
      quantity:        o.quantity || 1,
      tailPayDeadline: o.balanceDeadline ? o.balanceDeadline.substring(0, 10) : '',
      status:          o.status,           // 保留原始状态key，供WXML条件判断
      statusTab:       statusInfo.tab,     // tab分组名单独存放
      statusText:      statusInfo.text,
      showPayBalance:  o.status === 'PENDING_BALANCE',
      showCancel:      o.status === 'PENDING_DEPOSIT' || o.status === 'DEPOSIT_PAID'
    }
  },

  goOrderDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/presale/order-detail?id=' + id })
  },

  // Pay balance
  payBalance(e) {
    const id = e.currentTarget.dataset.id
    const order = this.data.orderList.find(o => o.id == id)
    if (!order) return

    wx.showModal({
      title: '支付尾款',
      content: `支付尾款 ¥${order.balanceAmount}（x${order.quantity}），完成预售订单`,
      confirmText: '立即支付',
      success: (res) => {
        if (res.confirm) {
          wx.showLoading({ title: '处理中...', mask: true })
          app.request({
            url: `/presale/order/${id}/pay-balance`,
            method: 'POST'
          }).then(r => {
            wx.hideLoading()
            if (r && r.code === 200) {
              wx.showToast({ title: '尾款支付成功！', icon: 'success', duration: 2000 })
              setTimeout(() => this.loadOrders(), 2000)
            } else {
              wx.showToast({ title: r.message || '支付失败，请重试', icon: 'none' })
            }
          }).catch(() => {
            wx.hideLoading()
            wx.showToast({ title: '网络异常，请重试', icon: 'none' })
          })
        }
      }
    })
  },

  // Cancel order
  cancelOrder(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '取消订单',
      content: '确认取消本次预售订单？定金将在3-5个工作日内退回。',
      confirmText: '确认取消',
      cancelText:  '保留订单',
      success: (res) => {
        if (res.confirm) {
          app.request({
            url: `/presale/order/${id}/cancel?reason=User+cancelled`,
            method: 'POST'
          }).then(r => {
            if (r && r.code === 200) {
              wx.showToast({ title: '订单已取消', icon: 'success' })
              setTimeout(() => this.loadOrders(), 1500)
            } else {
              wx.showToast({ title: r.message || '取消失败，请重试', icon: 'none' })
            }
          }).catch(() => {
            wx.showToast({ title: '网络异常', icon: 'none' })
          })
        }
      }
    })
  },

  // Pay balance - navigate to order-detail where full payment flow is handled
  payTail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/presale/order-detail?id=' + id })
  },

  goPresaleList() {
    wx.navigateBack()
  }
})

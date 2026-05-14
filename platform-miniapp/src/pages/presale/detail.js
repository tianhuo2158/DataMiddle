// Presale detail page
const app = getApp()

Page({
  data: {
    activity: null,
    loading: true,
    submitting: false,
    quantity: 1,
    // Address selection
    selectedAddr: null,
    addresses: [],
    showAddrPicker: false
  },

  onLoad(options) {
    const id = options.id
    if (!id) {
      wx.showToast({ title: '活动不存在', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 1500)
      return
    }
    this.activityId = id
    this.loadDetail(id)
    this.loadAddresses()
  },

  // Load activity detail from backend
  loadDetail(id) {
    this.setData({ loading: true })
    app.request({ url: `/presale/activity/${id}` }).then(res => {
      if (res && res.code === 200 && res.data) {
        const activity = this._formatDetail(res.data)
        this.setData({ activity, loading: false })
        wx.setNavigationBarTitle({ title: activity.activityName })
      } else {
        this.setData({ loading: false })
        wx.showToast({ title: '活动不存在', icon: 'none' })
        setTimeout(() => wx.navigateBack(), 1500)
      }
    }).catch(() => {
      this.setData({ loading: false })
      wx.showToast({ title: '加载失败，请重试', icon: 'none' })
    })
  },

  // Load user addresses
  async loadAddresses() {
    const token = wx.getStorageSync('token')
    if (!token) return
    try {
      const res = await app.request({ url: '/mall/member/address/list', showLoading: false })
      if (res && res.code === 200) {
        const list = res.data || []
        const def = list.find(a => a.isDefault) || list[0] || null
        this.setData({ addresses: list, selectedAddr: def })
      }
    } catch (e) {}
  },

  // Format detail data
  _formatDetail(item) {
    const products = item.products || []
    const firstProduct = products[0] || {}

    const totalQuota  = item.totalPresaleQty  || 0
    const soldQty     = item.currentPresaleQty || 0
    const remainQuota = Math.max(0, totalQuota - soldQty)
    const quotaPercent = totalQuota > 0 ? Math.round((remainQuota / totalQuota) * 100) : 0
    const soldPercent  = totalQuota > 0 ? Math.round((soldQty / totalQuota) * 100) : 0

    const depositAmount = parseFloat(firstProduct.depositAmount || item.depositAmount || 0)
    const presalePrice  = parseFloat(firstProduct.presalePrice  || 0)
    const originalPrice = parseFloat(firstProduct.originalPrice || presalePrice)
    const balanceAmount = parseFloat(firstProduct.balanceAmount || Math.max(0, presalePrice - depositAmount))
    const savingAmount  = Math.max(0, originalPrice - presalePrice).toFixed(2)

    const statusTextMap = {
      ACTIVE:   '预售中',  BALANCE:  '待付尾款',
      SHIPPING: '发货中',  DRAFT:    '即将开始',
      ENDED:    '已结束',  CANCELLED:'已取消'
    }
    const btnTextMap = {
      ACTIVE:   '立即预订', BALANCE:  '立即支付尾款',
      SHIPPING: '查看进度', DRAFT:    '到期提醒',
      ENDED:    '已结束',   CANCELLED:'已结束'
    }

    return {
      id:             item.id,
      activityName:   item.activityName,
      description:    item.description || '',
      coverImage:     firstProduct.productImage || '',
      depositAmount:  depositAmount.toFixed(2),
      presalePrice:   presalePrice.toFixed(2),
      originalPrice:  originalPrice.toFixed(2),
      balanceAmount:  balanceAmount.toFixed(2),
      savingAmount,
      tailPayDeadline: item.balanceEnd ? item.balanceEnd.substring(0, 10) : '',
      deliveryDate:    item.shipStart  ? item.shipStart.substring(0, 10) : '',
      remainQuota,
      totalQuota,
      soldQuota: soldQty,
      quotaPercent,
      soldPercent,
      statusKey:  item.status,
      statusText: statusTextMap[item.status] || '未知',
      btnText:    btnTextMap[item.status]    || '查看',
      details: [
        { label: '规格',     value: firstProduct.specification || '礼盒装' },
        { label: '产地',     value: '新疆维吾尔自治区' },
        { label: '配送方式', value: '顺丰快递 · 冷链运输' },
        { label: '发货时间', value: item.shipStart ? item.shipStart.substring(0, 10) : '待定' },
        { label: '活动时间', value: `定金 ${item.depositStart ? item.depositStart.substring(0,10) : ''} ~ ${item.depositEnd ? item.depositEnd.substring(0,10) : ''}` }
      ]
    }
  },

  // Pre-order / remind button
  onPresale() {
    const { activity } = this.data
    if (!activity) return
    const status = activity.statusKey

    if (status === 'ENDED' || status === 'CANCELLED') return

    if (status === 'DRAFT') {
      wx.showToast({ title: '已设置提醒，开始时将通知您', icon: 'success' })
      return
    }

    if (status === 'SHIPPING') {
      wx.showToast({ title: '您的订单正在准备发货', icon: 'none' })
      return
    }

    if (status === 'BALANCE') {
      // Pay balance - navigate to my orders
      wx.navigateTo({ url: '/pages/presale/my-orders' })
      return
    }

    // ACTIVE - pay deposit: check login first
    const token = wx.getStorageSync('token')
    if (!token) {
      wx.showModal({
        title: '请先登录',
        content: '下单预售需要登录账号',
        confirmText: '去登录',
        success: (res) => {
          if (res.confirm) wx.navigateTo({ url: '/pages/login/login' })
        }
      })
      return
    }

    // Show address picker first
    this.setData({ showAddrPicker: true })
  },

  // Address picker: select address
  selectAddr(e) {
    const addr = e.currentTarget.dataset.addr
    this.setData({ selectedAddr: addr, showAddrPicker: false })
    this._doPresaleOrder()
  },

  // Address picker: proceed without address
  skipAddr() {
    this.setData({ showAddrPicker: false })
    this._doPresaleOrder()
  },

  // Close address picker
  closeAddrPicker() {
    this.setData({ showAddrPicker: false })
  },

  // Navigate to add address
  goAddAddress() {
    this.setData({ showAddrPicker: false })
    wx.navigateTo({ url: '/pages/member/address-edit' })
  },

  _doPresaleOrder() {
    const qty = this.data.quantity
    const { activity } = this.data
    const totalDeposit = (parseFloat(activity.depositAmount) * qty).toFixed(2)

    wx.showModal({
      title: '确认支付定金',
      content: `支付定金 ¥${totalDeposit}，预订 ${qty} 份\n${activity.activityName}`,
      confirmText: '立即支付',
      cancelText: '取消',
      success: (res) => {
        if (res.confirm) {
          this.createPresaleOrder(qty)
        }
      }
    })
  },

  // Create presale order
  createPresaleOrder(quantity) {
    if (this.data.submitting) return
    const { activity, selectedAddr } = this.data
    const userId = wx.getStorageSync('userId')

    this.setData({ submitting: true })
    wx.showLoading({ title: '提交中...', mask: true })

    app.request({
      url: '/presale/order/create',
      method: 'POST',
      data: {
        presaleActivityId: activity.id,
        userId:            parseInt(userId) || 0,
        productId:         activity.productId || 1,
        productName:       activity.activityName,
        quantity,
        depositAmount:     parseFloat(activity.depositAmount),
        balanceAmount:     parseFloat(activity.balanceAmount),
        totalAmount:       (parseFloat(activity.presalePrice) * quantity).toFixed(2),
        unitPrice:         parseFloat(activity.presalePrice),
        receiverName:    selectedAddr ? (selectedAddr.receiverName || '') : '',
        receiverPhone:   selectedAddr ? (selectedAddr.receiverPhone || '') : '',
        receiverAddress: selectedAddr ? (selectedAddr.address || selectedAddr.detailAddress || '') : '',
        receiverProvince: selectedAddr ? (selectedAddr.province || '') : '',
        receiverCity:    selectedAddr ? (selectedAddr.city || '') : ''
      }
    }).then(res => {
      wx.hideLoading()
      this.setData({ submitting: false })
      if (res && res.code === 200) {
        wx.showToast({ title: '定金支付成功，预订确认！', icon: 'success', duration: 2000 })
        setTimeout(() => {
          wx.navigateTo({ url: '/pages/presale/my-orders' })
        }, 2000)
      } else {
        wx.showToast({ title: res.message || '下单失败，请重试', icon: 'none' })
      }
    }).catch(() => {
      wx.hideLoading()
      this.setData({ submitting: false })
      wx.showToast({ title: '网络异常，请重试', icon: 'none' })
    })
  },

  // Adjust quantity
  changeQty(e) {
    const delta = e.currentTarget.dataset.delta
    const { quantity, activity } = this.data
    const remain = activity ? activity.remainQuota : 1
    let newQty = quantity + delta
    if (newQty < 1) newQty = 1
    if (newQty > Math.min(remain, 10)) newQty = Math.min(remain, 10)
    this.setData({ quantity: newQty })
  },

  goMyOrders() {
    wx.navigateTo({ url: '/pages/presale/my-orders' })
  }
})

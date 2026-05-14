const app = getApp();

Page({
  data: {
    staffId: null,
    staffName: '',
    storeName: '',
    storeId: null,
    stats: {
      todayOrders: 0,
      weekOrders: 0,
      weekAmount: '0.00',
      monthOrders: 0,
      monthAmount: '0.00',
      totalOrders: 0
    },
    todayOrders: []
  },

  onLoad(options) {
    // 从全局缓存读取导购身份
    const guideInfo = wx.getStorageSync('guideInfo') || {};
    if (!guideInfo.staffId) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      wx.navigateBack();
      return;
    }
    this.setData({
      staffId: guideInfo.staffId,
      staffName: guideInfo.staffName || '',
      storeName: guideInfo.storeName || '',
      storeId: guideInfo.storeId || null
    });
  },

  onShow() {
    if (this.data.staffId) {
      this.loadWorkbenchData();
    }
  },

  async loadWorkbenchData() {
    try {
      const res = await app.request({
        url: '/mall/guide-staff/workbench/' + this.data.staffId,
        showLoading: false
      });
      if (res && res.code === 200) {
        const d = res.data || {};
        const monthAmount = d.totalAmount != null ? parseFloat(d.totalAmount).toFixed(2) : '0.00';
        this.setData({
          stats: {
            todayOrders: d.todayOrders || 0,
            weekOrders: d.weekOrders || 0,
            weekAmount: d.weekAmount != null ? parseFloat(d.weekAmount).toFixed(2) : '0.00',
            monthOrders: d.monthOrders || d.totalOrders || 0,
            monthAmount: monthAmount,
            totalOrders: d.totalOrders || 0
          }
        });
      }
    } catch (e) {}
    // 加载今日订单（从导购员订单数据）
    this.loadTodayOrders();
  },

  async loadTodayOrders() {
    try {
      const res = await app.request({
        url: '/mall/order/list?staffId=' + this.data.staffId + '&dateRange=today',
        showLoading: false,
        silent: true
      });
      if (res && res.code === 200) {
        const list = Array.isArray(res.data) ? res.data : (res.data && res.data.records) || [];
        const STATUS_MAP = {
          'PENDING': { text: '待付款', cls: 'status-pending' },
          'PAID': { text: '已付款', cls: 'status-paid' },
          'SHIPPED': { text: '已发货', cls: 'status-shipped' },
          'COMPLETED': { text: '已完成', cls: 'status-done' },
          'CANCELLED': { text: '已取消', cls: 'status-cancel' }
        };
        const orders = list.slice(0, 5).map(o => {
          const s = STATUS_MAP[o.status] || { text: o.status, cls: '' };
          return {
            orderId: o.id,
            orderNo: o.orderNo || '-',
            totalAmount: parseFloat(o.totalAmount || 0).toFixed(2),
            createTimeStr: (o.createTime || '').substring(0, 16),
            statusText: s.text,
            statusClass: s.cls
          };
        });
        this.setData({ todayOrders: orders });
      }
    } catch (e) {}
  },

  goProxyOrder() {
    wx.navigateTo({ url: '/pages/guide/proxy-order?staffId=' + this.data.staffId });
  },

  showPayCode() {
    wx.showToast({ title: '收款码功能即将上线', icon: 'none' });
  },

  goStockQuery() {
    wx.navigateTo({ url: '/pages/guide/stock-query?staffId=' + this.data.staffId });
  },

  goShareProduct() {
    wx.navigateTo({ url: '/pages/guide/share-product?staffId=' + this.data.staffId });
  },

  goMyOrders() {
    wx.navigateTo({ url: '/pages/order/list' });
  },

  goOrderDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: '/pages/order/detail?id=' + id });
  },

  goPerformance() {
    wx.navigateTo({ url: '/pages/guide/performance?staffId=' + this.data.staffId });
  }
});

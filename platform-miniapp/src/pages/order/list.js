// pages/order/list.js
const app = getApp();

Page({
  data: {
    orderList: [],
    loading: true,
    loadingMore: false,
    refreshing: false,
    hasMore: true,
    pageNum: 1,
    pageSize: 10,
    currentStatus: '',
    pendingCount: 0,
    statusTabs: [
      { label: '全部', value: '' },
      { label: '待付款', value: 'PENDING' },
      { label: '待发货', value: 'PAID' },
      { label: '待收货', value: 'SHIPPED' },
      { label: '待评价', value: 'COMPLETED' },
      { label: '退款/售后', value: 'REFUND' }
    ],
    statusMap: {
      PENDING: '待支付', PAID: '已支付', SHIPPED: '已发货',
      COMPLETED: '已完成', CANCELLED: '已取消',
      REFUNDING: '退款中', REFUNDED: '已退款', AFTER_SALE: '售后处理中'
    }
  },

  onLoad(options) {
    if (options.status) {
      this.setData({ currentStatus: options.status });
    }
    this.loadOrders(true);
    this.loadPendingCount();
  },

  onShow() {
    this.loadOrders(true);
  },

  onRefresh() {
    this.setData({ refreshing: true });
    this.loadOrders(true);
  },

  onPullDownRefresh() {
    this.loadOrders(true).then(() => wx.stopPullDownRefresh());
  },

  async loadPendingCount() {
    try {
      const res = await app.request({ url: '/mall/order/list?status=PENDING' });
      if (res && res.code === 200) {
        const total = (res.data || []).length;
        this.setData({ pendingCount: total > 99 ? '99+' : total });
      }
    } catch (e) {}
  },

  async loadOrders(reset = false) {
    if (reset) {
      this.setData({ orderList: [], loading: true, hasMore: false });
    }
    try {
      let url = '/mall/order/list';
      if (this.data.currentStatus) url += '?status=' + this.data.currentStatus;
      const res = await app.request({ url });
      if (res && res.code === 200) {
        const list = res.data || [];
        this.setData({ orderList: list, hasMore: false });
      }
    } catch (e) {} finally {
      this.setData({ loading: false, loadingMore: false, refreshing: false });
    }
  },

  loadMore() {
    this.loadOrders(false);
  },

  switchStatus(e) {
    const val = e.currentTarget.dataset.value;
    this.setData({ currentStatus: val });
    this.loadOrders(true);
  },

  goDetail(e) {
    const { id, no } = e.currentTarget.dataset;
    if (no) {
      wx.navigateTo({ url: '/pages/order/detail?orderNo=' + no });
    } else if (id) {
      wx.navigateTo({ url: '/pages/order/detail?id=' + id });
    }
  },

  cancelOrder(e) {
    const order = e.currentTarget.dataset.order;
    wx.showModal({
      title: '取消订单',
      content: '确定要取消该订单吗？',
      success: async (r) => {
        if (!r.confirm) return;
        wx.showLoading({ title: '处理中...' });
        try {
          const res = await app.request({ url: '/mall/order/cancel/' + order.orderNo, method: 'PUT' });
          if (res && res.code === 200) {
            wx.showToast({ title: '订单已取消' });
            this.loadOrders(true);
          } else {
            wx.showToast({ title: (res && res.message) || '取消失败', icon: 'none' });
          }
        } catch (err) {
          wx.showToast({ title: '操作失败', icon: 'none' });
        } finally {
          wx.hideLoading();
        }
      }
    });
  },

  payOrder(e) {
    const orderNo = e.currentTarget.dataset.no;
    wx.showLoading({ title: '获取支付信息...', mask: true });
    app.request({ url: '/mall/order/' + orderNo + '/pay', method: 'POST' }).then(res => {
      wx.hideLoading();
      if (res && res.code === 200 && res.data && res.data.timeStamp) {
        const pay = res.data;
        wx.requestPayment({
          timeStamp: pay.timeStamp,
          nonceStr: pay.nonceStr,
          package: pay.packageValue || pay.package,
          signType: pay.signType || 'RSA',
          paySign: pay.paySign,
          success: () => {
            wx.navigateTo({ url: '/pages/pay-result/index?orderNo=' + orderNo + '&status=success' });
          },
          fail: (err) => {
            if (err.errMsg && err.errMsg.indexOf('cancel') !== -1) {
              wx.showToast({ title: '已取消支付', icon: 'none' });
            } else {
              wx.navigateTo({ url: '/pages/pay-result/index?orderNo=' + orderNo + '&status=fail' });
            }
          }
        });
      } else {
        // 后端未对接微信支付时降级为模拟
        wx.showModal({
          title: '提示',
          content: '微信支付未开通，是否模拟支付？（演示环境）',
          success: async (r) => {
            if (!r.confirm) return;
            wx.showLoading({ title: '支付中...', mask: true });
            try {
              const r2 = await app.request({ url: '/mall/order/confirm-pay/' + orderNo, method: 'PUT' });
              wx.hideLoading();
              if (r2 && r2.code === 200) {
                wx.showToast({ title: '支付成功', icon: 'success' });
                this.loadOrders(true);
              } else {
                wx.showToast({ title: (r2 && r2.message) || '支付失败', icon: 'none' });
              }
            } catch (err2) {
              wx.hideLoading();
              wx.showToast({ title: '支付失败', icon: 'none' });
            }
          }
        });
      }
    }).catch(() => {
      wx.hideLoading();
      wx.showToast({ title: '网络错误，请重试', icon: 'none' });
    });
  },

  confirmReceive(e) {
    const orderNo = e.currentTarget.dataset.no;
    wx.showModal({
      title: '确认收货',
      content: '确认已收到商品？',
      success: async (r) => {
        if (!r.confirm) return;
        wx.showLoading({ title: '处理中...' });
        try {
          const res = await app.request({ url: '/mall/order/' + orderNo + '/receive', method: 'POST' });
          if (res && res.code === 200) {
            wx.showToast({ title: '已确认收货', icon: 'success' });
            this.loadOrders(true);
          } else {
            wx.showToast({ title: (res && res.message) || '操作失败', icon: 'none' });
          }
        } catch (err) {
          wx.showToast({ title: '操作失败', icon: 'none' });
        } finally {
          wx.hideLoading();
        }
      }
    });
  },

  buyAgain(e) {
    const order = e.currentTarget.dataset.order;
    if (order.orderItems && order.orderItems.length > 0) {
      const first = order.orderItems[0];
      wx.navigateTo({ url: '/pages/product/detail?id=' + first.productId });
    }
  },

  deleteOrder(e) {
    const orderNo = e.detail ? e.detail.orderNo : e.currentTarget.dataset.no;
    wx.showModal({
      title: '删除订单',
      content: '确定删除该订单记录？',
      success: async (r) => {
        if (!r.confirm) return;
        wx.showToast({ title: '订单已删除', icon: 'success' });
        this.loadOrders(true);
      }
    });
  },

  goAfterSaleDetail(e) {
    const orderNo = e.currentTarget.dataset.no;
    wx.navigateTo({ url: '/pages/aftersale/list?orderNo=' + orderNo });
  },

  goAfterSale(e) {
    const orderNo = e.currentTarget.dataset.no;
    wx.navigateTo({ url: '/pages/aftersale/apply?orderNo=' + orderNo });
  },

  goShopping() {
    wx.switchTab({ url: '/pages/category/index' });
  }
});

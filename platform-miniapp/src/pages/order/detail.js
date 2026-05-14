// pages/order/detail.js
const app = getApp();
const tracker = require('../../utils/behaviorTracker');

Page({
  data: {
    order: null,
    loading: true,
    orderNo: '',
    orderId: '',
    showAfterSale: false,
    statusMap: {
      PENDING: '待支付',
      PAID: '已支付',
      SHIPPED: '已发货',
      PICKUP: '待取货',
      COMPLETED: '已完成',
      CANCELLED: '已取消'
    }
  },

  onLoad(options) {
    this.orderNo = options.orderNo || '';
    this.orderId = options.id || '';
    wx.setNavigationBarTitle({ title: '订单详情' });
    this.loadOrder();
  },

  async loadOrder() {
    this.setData({ loading: true });
    try {
      let res;
      if (this.orderNo) {
        res = await app.request({ url: '/mall/order/detail/' + this.orderNo });
      } else if (this.orderId) {
        res = await app.request({ url: '/mall/order/' + this.orderId });
      } else {
        this.setData({ loading: false }); return;
      }
      if (res && res.code === 200 && res.data) {
        const orderData = res.data.order || res.data;
        const items = res.data.items || orderData.orderItems || [];
        orderData.orderItems = items;
        this.setData({ order: orderData });
        if (orderData.orderNo) {
          wx.setNavigationBarTitle({ title: '订单 ' + orderData.orderNo.slice(-6) });
        }
      }
    } catch (e) {}
    finally { this.setData({ loading: false }); }
  },

  copyOrderNo() {
    if (!this.data.order) return;
    wx.setClipboardData({ data: this.data.order.orderNo, success: () => wx.showToast({ title: '已复制' }) });
  },

  copyLogisticsNo(e) {
    const no = e.currentTarget.dataset.no;
    if (!no) return;
    wx.setClipboardData({ data: no, success: () => wx.showToast({ title: '已复制' }) });
  },

  cancelOrder() {
    wx.showModal({
      title: '取消订单',
      content: '确定要取消该订单吗？',
      success: async (r) => {
        if (!r.confirm) return;
        wx.showLoading({ title: '处理中...' });
        try {
          const res = await app.request({ url: '/mall/order/cancel/' + this.data.order.orderNo, method: 'PUT' });
          if (res && res.code === 200) {
            wx.showToast({ title: '订单已取消', icon: 'success' });
            setTimeout(() => this.loadOrder(), 800);
          } else {
            wx.showToast({ title: (res && res.message) || '取消失败', icon: 'none' });
          }
        } catch (e) {
          wx.showToast({ title: '操作失败', icon: 'none' });
        } finally { wx.hideLoading(); }
      }
    });
  },

  payOrder() {
    const orderNo = this.data.order && this.data.order.orderNo;
    if (!orderNo) return;
    wx.showLoading({ title: '获取支付信息...', mask: true });
    app.request({ url: '/mall/order/pay/' + orderNo, method: 'POST' }).then(res => {
      wx.hideLoading();
      if (res && res.code === 200 && res.data) {
        const pay = res.data;
        wx.requestPayment({
          timeStamp: pay.timeStamp,
          nonceStr: pay.nonceStr,
          package: pay.packageValue || pay.package,
          signType: pay.signType || 'MD5',
          paySign: pay.paySign,
          success: () => {
            // Track pay order
            const order = this.data.order;
            tracker.payOrder(order ? order.id : null, order ? (order.payAmount || order.totalAmount) : null);
            wx.showToast({ title: '支付成功', icon: 'success' });
            setTimeout(() => this.loadOrder(), 1000);
          },
          fail: (err) => {
            if (err.errMsg && err.errMsg.indexOf('cancel') !== -1) {
              wx.showToast({ title: '已取消支付', icon: 'none' });
            } else {
              wx.showToast({ title: '支付失败，请重试', icon: 'none' });
            }
          }
        });
      } else {
        // 降级模拟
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
                setTimeout(() => this.loadOrder(), 1000);
              } else {
                wx.showToast({ title: (r2 && r2.message) || '支付失败', icon: 'none' });
              }
            } catch (e) {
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

  confirmReceive() {
    wx.showModal({
      title: '确认收货',
      content: '确认已收到商品？',
      success: async (r) => {
        if (!r.confirm) return;
        wx.showLoading({ title: '处理中...' });
        try {
          const res = await app.request({ url: '/mall/order/complete/' + this.data.order.orderNo, method: 'PUT' });
          if (res && res.code === 200) {
            wx.showToast({ title: '已确认收货', icon: 'success' });
            setTimeout(() => this.loadOrder(), 800);
          } else {
            wx.showToast({ title: (res && res.message) || '操作失败', icon: 'none' });
          }
        } catch (e) {
          wx.showToast({ title: '操作失败', icon: 'none' });
        } finally { wx.hideLoading(); }
      }
    });
  },

  urgeShipping() {
    wx.showModal({
      title: '催发货',
      content: '确认向商家发送催发货提醒吗？',
      success: async (r) => {
        if (!r.confirm) return;
        wx.showLoading({ title: '发送中...' });
        try {
          await app.request({ url: '/mall/order/urge/' + this.data.order.orderNo, method: 'POST' });
        } catch (e) {}
        wx.hideLoading();
        wx.showToast({ title: '已提醒商家尽快发货', icon: 'success' });
      }
    });
  },

  confirmPickup() {
    wx.showModal({
      title: '确认提货',
      content: '请向店员出示提货码，确认提货后将完成订单',
      success: async (r) => {
        if (!r.confirm) return;
        wx.showLoading({ title: '处理中...' });
        try {
          const res = await app.request({ url: '/mall/order/complete/' + this.data.order.orderNo, method: 'PUT' });
          if (res && res.code === 200) {
            wx.showToast({ title: '提货成功', icon: 'success' });
            setTimeout(() => this.loadOrder(), 800);
          } else {
            wx.showToast({ title: (res && res.message) || '操作失败', icon: 'none' });
          }
        } catch (e) {
          wx.showToast({ title: '操作失败', icon: 'none' });
        } finally { wx.hideLoading(); }
      }
    });
  },

  changePickupStore() {
    wx.showModal({
      title: '更换提货门店',
      content: '确认要更换提货门店吗？请联系客服协助处理',
      confirmText: '联系客服',
      success: (r) => {
        if (r.confirm) {
          wx.openCustomerServiceChat({
            extInfo: { url: '' },
            corpId: '',
            fail: () => {
              wx.showToast({ title: '请联系门店客服', icon: 'none' });
            }
          });
        }
      }
    });
  },

  buyAgain() {
    const order = this.data.order;
    if (order && order.orderItems && order.orderItems.length > 0) {
      wx.navigateTo({ url: '/pages/product/detail?id=' + order.orderItems[0].productId });
    }
  },

  goReview() {
    const order = this.data.order;
    if (!order) return;
    const item = order.orderItems && order.orderItems[0];
    const params = [
      'productId=' + (item ? item.productId : ''),
      'orderId=' + order.id,
      'orderItemId=' + (item ? item.id : ''),
      'productName=' + encodeURIComponent((item && item.productName) || ''),
      'productImage=' + encodeURIComponent((item && item.productImage) || '')
    ].join('&');
    wx.navigateTo({ url: '/pages/review/index?' + params });
  },

  showAfterSaleMenu() {
    this.setData({ showAfterSale: true });
  },

  hideAfterSaleMenu() {
    this.setData({ showAfterSale: false });
  },

  goAfterSale(e) {
    const type = e.currentTarget.dataset.type;
    this.setData({ showAfterSale: false });
    wx.navigateTo({ url: '/pages/aftersale/apply?orderNo=' + this.data.order.orderNo + '&type=' + type });
  },

  applyInvoice() {
    const order = this.data.order;
    if (!order) return;
    wx.navigateTo({
      url: '/pages/member/invoice-apply?orderNo=' + order.orderNo +
           '&amount=' + (order.payAmount || order.totalAmount || '0')
    });
  }
});

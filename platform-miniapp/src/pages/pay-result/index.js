// pages/pay-result/index.js
const app = getApp();

Page({
  data: {
    status: 'success', // success | fail | pending
    orderNo: '',
    orderAmount: '',
    payTime: '',
    productName: '',
    countdown: 5
  },

  _timer: null,

  onLoad(options) {
    const { status = 'success', orderNo = '', amount = '', productName = '' } = options;
    const now = new Date();
    const payTime = `${now.getFullYear()}-${String(now.getMonth()+1).padStart(2,'0')}-${String(now.getDate()).padStart(2,'0')} ${String(now.getHours()).padStart(2,'0')}:${String(now.getMinutes()).padStart(2,'0')}:${String(now.getSeconds()).padStart(2,'0')}`;
    this.setData({ status, orderNo, orderAmount: amount, payTime, productName: decodeURIComponent(productName) });
    // 成功时5秒后自动跳转到订单页
    if (status === 'success') {
      this._startCountdown();
    }
  },

  onUnload() {
    if (this._timer) clearInterval(this._timer);
  },

  _startCountdown() {
    this._timer = setInterval(() => {
      const c = this.data.countdown - 1;
      if (c <= 0) {
        clearInterval(this._timer);
        this.goOrderList();
      } else {
        this.setData({ countdown: c });
      }
    }, 1000);
  },

  goOrderList() {
    if (this._timer) clearInterval(this._timer);
    wx.switchTab({ url: '/pages/member/index' });
  },

  goOrderDetail() {
    if (this._timer) clearInterval(this._timer);
    if (!this.data.orderNo) {
      wx.switchTab({ url: '/pages/member/index' });
      return;
    }
    wx.navigateTo({ url: `/pages/order/detail?orderNo=${this.data.orderNo}` });
  },

  goHome() {
    if (this._timer) clearInterval(this._timer);
    wx.switchTab({ url: '/pages/index/index' });
  },

  retryPay() {
    if (!this.data.orderNo) {
      wx.showToast({ title: '订单号不存在', icon: 'none' });
      return;
    }
    wx.navigateTo({ url: `/pages/order/detail?orderNo=${this.data.orderNo}` });
  }
});

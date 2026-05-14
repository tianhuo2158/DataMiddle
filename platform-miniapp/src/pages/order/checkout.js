// pages/order/checkout.js
const app = getApp();
const tracker = require('../../utils/behaviorTracker');

Page({
  data: {
    cartItems: [],
    cartIds: '',
    productId: '',
    quantity: 1,
    addresses: [],
    selectedAddr: null,
    availableCoupons: [],
    selectedCoupon: null,
    showCoupon: false,
    usePoints: false,
    memberPoints: 0,
    pointsToUse: 0,
    pointsDiscount: '0.00',
    couponDiscount: '0.00',
    remark: '',
    submitting: false,
    summary: { totalAmount: '0.00', discountAmount: '0.00', actualAmount: '0.00' },
    deliveryType: 'express',  // 'express' | 'local' | 'pickup'
    selectedDeliveryTime: '',
    selectedDeliveryDate: '',
    selectedDeliverySlot: '',
    showTimePick: false,
    dateOptions: ['今天', '明天'],
    slotOptions: ['10:00 - 11:00', '11:00 - 12:00', '14:00 - 15:00', '15:00 - 16:00', '16:00 - 17:00', '17:00 - 18:00'],
    selectedDateIdx: -1,
    selectedSlotIdx: -1,
    // 送礼模式
    orderMode: 'self',   // 'self' | 'gift'
    giftMessage: '',     // 礼物留言
  },

  onLoad(options) {
    tracker.setPage('/pages/order/checkout');
    this.setData({
      cartIds: options.cartIds || '',
      productId: options.productId || '',
      quantity: Number(options.quantity) || 1
    });
    this.loadAll();
  },

  onShow() {
    // 从地址选择页返回时刷新地址
    this.loadAddresses();
  },

  async loadAll() {
    await Promise.all([
      this.loadAddresses(),
      this.loadCartItems(),
      this.loadMemberPoints()
    ]);
  },

  async loadAddresses() {
    try {
      const res = await app.request({ url: '/mall/member/address/list' });
      if (res && res.code === 200) {
        const list = res.data || [];
        const def = list.find(a => a.isDefault) || list[0] || null;
        this.setData({ addresses: list, selectedAddr: def });
        this.calcSummary();
        this.loadAvailableCoupons();
      }
    } catch (e) {}
  },

  async loadCartItems() {
    if (this.data.cartIds) {
      try {
        const res = await app.request({ url: '/mall/cart/list' });
        if (res && res.code === 200) {
          const all = res.data || [];
          const ids = this.data.cartIds.split(',').map(Number);
          const items = all.filter(c => ids.includes(c.id));
          this.setData({ cartItems: items });
          this.calcSummary();
        }
      } catch (e) {}
    } else if (this.data.productId) {
      try {
        const res = await app.request({ url: '/masterdata/product/' + this.data.productId });
        if (res && res.code === 200) {
          const p = res.data;
          this.setData({
            cartItems: [{
              id: 0,
              productId: p.id,
              productName: p.productName,
              productImage: p.imageUrl,
              productPrice: p.salePrice,
              quantity: this.data.quantity
            }]
          });
          this.calcSummary();
        }
      } catch (e) {}
    }
  },

  async loadMemberPoints() {
    try {
      const res = await app.request({ url: '/mall/member/info' });
      if (res && res.code === 200) {
        const pts = (res.data && res.data.availablePoints) || 0;
        this.setData({ memberPoints: pts });
      }
    } catch (e) {}
  },

  async loadAvailableCoupons() {
    const total = parseFloat(this.data.summary.totalAmount);
    if (!total) return;
    try {
      const res = await app.request({ url: '/mall/my-coupon/available-for-order?totalAmount=' + total });
      if (res && res.code === 200) {
        this.setData({ availableCoupons: res.data || [] });
      }
    } catch (e) {}
  },

  calcSummary() {
    const items = this.data.cartItems;
    let total = 0;
    items.forEach(item => {
      total += parseFloat(item.productPrice || 0) * (item.quantity || 1);
    });
    let discount = 0;
    if (this.data.selectedCoupon) {
      discount += parseFloat(this.data.couponDiscount || 0);
    }
    if (this.data.usePoints) {
      discount += parseFloat(this.data.pointsDiscount || 0);
    }
    const actual = Math.max(0, total - discount).toFixed(2);
    this.setData({
      summary: {
        totalAmount: total.toFixed(2),
        discountAmount: discount.toFixed(2),
        actualAmount: actual
      }
    });
  },

  selectAddress() {
    wx.navigateTo({ url: '/pages/member/address?select=1' });
  },

  setDeliveryType(e) {
    const type = e.currentTarget.dataset.type;
    this.setData({ deliveryType: type, selectedDeliveryTime: '' });
  },

  showTimePicker() {
    this.setData({ showTimePick: true });
  },

  hideTimePicker() {
    this.setData({ showTimePick: false });
  },

  selectDate(e) {
    const idx = e.currentTarget.dataset.idx;
    this.setData({ selectedDateIdx: idx, selectedSlotIdx: -1, selectedDeliveryDate: this.data.dateOptions[idx], selectedDeliveryTime: '' });
  },

  selectSlot(e) {
    const idx = e.currentTarget.dataset.idx;
    const date = this.data.selectedDeliveryDate;
    const slot = this.data.slotOptions[idx];
    this.setData({ selectedSlotIdx: idx, selectedDeliverySlot: slot, selectedDeliveryTime: date + ' ' + slot, showTimePick: false });
  },

  selectTime(e) {
    const time = e.currentTarget.dataset.time;
    this.setData({ selectedDeliveryTime: time, showTimePick: false });
  },

  showCouponPicker() {
    this.setData({ showCoupon: true });
  },

  hideCouponPicker() {
    this.setData({ showCoupon: false });
  },

  selectCoupon(e) {
    const coupon = e.currentTarget.dataset.coupon;
    const discountVal = parseFloat(coupon.discountAmount || coupon.couponAmount || 0);
    this.setData({
      selectedCoupon: coupon,
      couponDiscount: discountVal.toFixed(2),
      showCoupon: false
    });
    this.calcSummary();
  },

  noCoupon() {
    this.setData({ selectedCoupon: null, couponDiscount: '0.00', showCoupon: false });
    this.calcSummary();
  },

  onPointsToggle(e) {
    const use = e.detail.value;
    if (use && this.data.memberPoints > 0) {
      // 100积分 = 1元
      const maxDiscount = parseFloat(this.data.summary.totalAmount) * 0.2; // 最多抵扣20%
      const pointsVal = Math.min(this.data.memberPoints / 100, maxDiscount);
      const actualPts = Math.min(this.data.memberPoints, Math.floor(pointsVal * 100));
      this.setData({
        usePoints: true,
        pointsToUse: actualPts,
        pointsDiscount: (actualPts / 100).toFixed(2)
      });
    } else {
      this.setData({ usePoints: false, pointsToUse: 0, pointsDiscount: '0.00' });
    }
    this.calcSummary();
  },

  onRemarkInput(e) {
    this.setData({ remark: e.detail.value });
  },

  switchOrderMode(e) {
    const mode = e.currentTarget.dataset.mode;
    this.setData({ orderMode: mode });
    if (mode === 'gift') {
      wx.showToast({ title: '送礼模式：收礼人填写地址后发货', icon: 'none', duration: 2000 });
    }
  },

  onGiftMessageInput(e) {
    this.setData({ giftMessage: e.detail.value });
  },

  async submitOrder() {
    if (this.data.submitting) return;
    // 送礼模式：跳转到送礼页
    if (this.data.orderMode === 'gift') {
      const item = this.data.cartItems[0];
      if (!item) { wx.showToast({ title: '商品信息加载中', icon: 'none' }); return; }
      const msg = encodeURIComponent(this.data.giftMessage || '');
      wx.navigateTo({
        url: '/pages/gift/send?productId=' + (item.productId || this.data.productId) +
             '&quantity=' + (item.quantity || this.data.quantity) +
             '&message=' + msg
      });
      return;
    }
    if (!this.data.selectedAddr) {
      wx.showToast({ title: '请选择收货地址', icon: 'none' }); return;
    }
    if (this.data.cartItems.length === 0) {
      wx.showToast({ title: '商品信息加载中', icon: 'none' }); return;
    }
    this.setData({ submitting: true });
    wx.showLoading({ title: '提交中...' });
    try {
      const addr = this.data.selectedAddr;
      const body = {
        addressInfo: {
          receiverName: addr.receiverName,
          receiverPhone: addr.receiverPhone,
          province: addr.province,
          city: addr.city,
          district: addr.district,
          detailAddress: addr.address || addr.detailAddress || ''
        },
        remark: this.data.remark || ''
      };
      if (this.data.cartIds) {
        body.cartItemIds = this.data.cartIds.split(',').map(Number);
      } else if (this.data.productId) {
        body.productId = Number(this.data.productId);
        body.quantity = this.data.quantity;
      }
      if (this.data.selectedCoupon) {
        body.userCouponId = this.data.selectedCoupon.id;
      }
      if (this.data.usePoints && this.data.pointsToUse > 0) {
        body.usePoints = this.data.pointsToUse;
      }
      const res = await app.request({ url: '/mall/order/create', method: 'POST', data: body });
      if (res && res.code === 200) {
        // Track order creation
        tracker.createOrder(res.data, this.data.summary.actualAmount);
        const orderNo = res.data && (res.data.orderNo || res.data.id);
        // 拉起微信支付
        this._doPay(orderNo);
      } else {
        wx.showToast({ title: (res && res.message) || '下单失败', icon: 'none' });
      }
    } catch (e) {
      wx.showToast({ title: '下单失败，请重试', icon: 'none' });
    } finally {
      wx.hideLoading();
      this.setData({ submitting: false });
    }
  },

  async _doPay(orderNo) {
    if (!orderNo) {
      wx.redirectTo({ url: '/pages/order/list' });
      return;
    }
    wx.showLoading({ title: '拉起支付...' });
    try {
      const payRes = await app.request({ url: '/mall/order/' + orderNo + '/pay', method: 'POST' });
      wx.hideLoading();
      if (payRes && payRes.code === 200 && payRes.data && payRes.data.timeStamp) {
        const p = payRes.data;
        wx.requestPayment({
          timeStamp: p.timeStamp,
          nonceStr: p.nonceStr,
          package: p.package,
          signType: p.signType || 'RSA',
          paySign: p.paySign,
          success: () => {
            wx.redirectTo({ url: '/pages/pay-result/index?orderNo=' + orderNo + '&status=success' });
          },
          fail: (err) => {
            if (err.errMsg && err.errMsg.includes('cancel')) {
              wx.redirectTo({ url: '/pages/order/list' });
            } else {
              wx.redirectTo({ url: '/pages/pay-result/index?orderNo=' + orderNo + '&status=fail' });
            }
          }
        });
      } else {
        // 无支付参数（测试环境）直接跳转支付结果页
        wx.redirectTo({ url: '/pages/pay-result/index?orderNo=' + orderNo + '&status=success' });
      }
    } catch (e) {
      wx.hideLoading();
      wx.redirectTo({ url: '/pages/order/list' });
    }
  }
});

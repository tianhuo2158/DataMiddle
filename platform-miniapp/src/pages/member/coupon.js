// pages/member/coupon.js
const app = getApp();
const tracker = require('../../utils/behaviorTracker');

Page({
  data: {
    coupons: [],
    status: 1,
    loading: true,
    refreshing: false,
    hasMore: true,
    pageNum: 1,
    pageSize: 10,
    tabs: [
      { label: '未使用', value: 1 },
      { label: '已使用', value: 2 },
      { label: '已过期', value: 3 }
    ],
    couponTypeMap: {
      DISCOUNT: '折扣券', AMOUNT: '满减券', FULL_REDUCTION: '满减券',
      FREE_SHIPPING: '免运费券', GIFT: '兑换券'
    }
  },

  onLoad() {
    tracker.setPage('/pages/member/coupon');
    this.loadCoupons(true);
  },

  onRefresh() {
    this.setData({ refreshing: true });
    this.loadCoupons(true).then(() => this.setData({ refreshing: false }));
  },

  switchTab(e) {
    const val = e.currentTarget.dataset.value;
    this.setData({ status: val });
    this.loadCoupons(true);
  },

  async loadCoupons(reset = false) {
    if (reset) {
      this.setData({ pageNum: 1, hasMore: true, coupons: [], loading: true });
    } else {
      if (!this.data.hasMore) return;
    }
    try {
      const res = await app.request({
        url: `/mall/my-coupon/list?status=${this.data.status}&pageNum=${this.data.pageNum}&pageSize=${this.data.pageSize}`
      });
      if (res && res.code === 200) {
        const records = (res.data && res.data.records) || res.data || [];
        const total = (res.data && res.data.total) || records.length;
        const list = reset ? records : [...this.data.coupons, ...records];
        this.setData({
          coupons: list,
          pageNum: this.data.pageNum + 1,
          hasMore: list.length < total
        });
      }
    } catch (e) {} finally {
      this.setData({ loading: false });
    }
  },

  loadMore() {
    this.loadCoupons(false);
  },

  goShop() {
    wx.switchTab({ url: '/pages/product/list' });
  },

  goUse(e) {
    const couponId = e.currentTarget.dataset.id;
    wx.switchTab({ url: '/pages/product/list' });
    // 将优惠券ID存入全局，结算时自动带入
    const app = getApp();
    if (app.globalData) {
      app.globalData.pendingCouponId = couponId;
    }
  },

  goExchange() {
    wx.navigateTo({ url: '/pages/exchange/index' });
  }
});

// pages/member/points.js
const app = getApp();

Page({
  data: {
    memberInfo: {},
    records: [],
    loading: true,
    loadingMore: false,
    refreshing: false,
    hasMore: true,
    current: 1,
    pageSize: 15,
    typeMap: {
      SIGN: '每日签到',
      ORDER: '订单奖励',
      EXCHANGE: '积分兑换',
      EXPIRE: '积分过期',
      REFUND: '退款返还',
      ADMIN: '管理员调整',
      REGISTER: '注册奖励',
      BIRTHDAY: '生日福利'
    }
  },

  onLoad() {
    this.loadAll();
  },

  onRefresh() {
    this.setData({ refreshing: true });
    this.loadAll().then(() => this.setData({ refreshing: false }));
  },

  async loadAll() {
    await Promise.all([this.loadMemberInfo(), this.loadRecords(true)]);
  },

  async loadMemberInfo() {
    try {
      const res = await app.request({ url: '/mall/member/info' });
      if (res && res.code === 200) {
        this.setData({ memberInfo: res.data || {} });
      }
    } catch (e) {}
  },

  async loadRecords(reset = false) {
    if (reset) {
      this.setData({ current: 1, hasMore: true, records: [], loading: true });
    } else {
      if (!this.data.hasMore || this.data.loadingMore) return;
      this.setData({ loadingMore: true });
    }
    try {
      const res = await app.request({
        url: `/mall/member/points/history?current=${this.data.current}&size=${this.data.pageSize}`
      });
      if (res && res.code === 200) {
        const records = (res.data && res.data.records) || res.data || [];
        const total = (res.data && res.data.total) || records.length;
        const list = reset ? records : [...this.data.records, ...records];
        this.setData({
          records: list,
          current: this.data.current + 1,
          hasMore: list.length < total
        });
      }
    } catch (e) {} finally {
      this.setData({ loading: false, loadingMore: false });
    }
  },

  loadMore() {
    this.loadRecords(false);
  },

  goSign() {
    wx.navigateTo({ url: '/pages/member/sign' });
  },

  goExchange() {
    wx.navigateTo({ url: '/pages/exchange/index' });
  }
});

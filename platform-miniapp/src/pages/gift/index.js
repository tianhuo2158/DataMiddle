// pages/gift/index.js
const app = getApp();

Page({
  data: {
    activeTab: 0,
    tabs: [
      { label: '赠品专区', value: 'FREE' },
      { label: '礼品定制', value: 'CUSTOM' },
      { label: '套装礼盒', value: 'BOX' }
    ],
    gifts: [],
    loading: true,
    refreshing: false,
    hasMore: true,
    current: 1,
    pageSize: 12
  },

  onLoad() {
    this.loadGifts(true);
  },

  onRefresh() {
    this.setData({ refreshing: true });
    this.loadGifts(true).finally(() => this.setData({ refreshing: false }));
  },

  onReachBottom() {
    this.loadGifts(false);
  },

  onShareAppMessage() {
    return { title: '精选礼品，送礼优选', path: '/pages/gift/index' };
  },

  async loadGifts(reset) {
    if (!reset && (!this.data.hasMore || this.data.loading)) return;
    if (reset) {
      this.setData({ current: 1, hasMore: true, gifts: [], loading: true });
    }
    const giftType = this.data.tabs[this.data.activeTab].value;
    try {
      const res = await app.request({
        url: `/mall/gift/page?current=${this.data.current}&size=${this.data.pageSize}&giftType=${giftType}`,
        showLoading: false
      });
      if (res && res.code === 200) {
        const list = (res.data && res.data.records) || res.data || [];
        const total = (res.data && res.data.total) || list.length;
        const gifts = reset ? list : [...this.data.gifts, ...list];
        this.setData({ gifts, hasMore: gifts.length < total, current: this.data.current + 1 });
      }
    } catch (e) {
      if (reset) this.setData({ gifts: this._mockData(giftType) });
    } finally {
      this.setData({ loading: false });
    }
  },

  _mockData(type) {
    const base = [
      { id: 101, productName: '精选坚果礼盒', salePrice: '0', originalPrice: '88.00', image: '', tag: '活动赠品', stock: 50, condition: '消费满299赠' },
      { id: 102, productName: '有机茶叶礼盒', salePrice: '0', originalPrice: '128.00', image: '', tag: '活动赠品', stock: 30, condition: '消费满399赠' },
      { id: 103, productName: '进口橄榄油礼盒', salePrice: '168.00', originalPrice: '228.00', image: '', tag: '特惠礼盒', stock: 20, condition: '' },
      { id: 104, productName: '精品水果礼盒', salePrice: '0', originalPrice: '66.00', image: '', tag: '赠品', stock: 100, condition: '会员专属' }
    ];
    if (type === 'CUSTOM') {
      return base.map(g => ({ ...g, tag: '可定制', condition: '起订量50件' }));
    }
    if (type === 'BOX') {
      return base.map(g => ({ ...g, tag: '套装礼盒', salePrice: g.originalPrice }));
    }
    return base;
  },

  switchTab(e) {
    const idx = e.currentTarget.dataset.idx;
    if (idx === this.data.activeTab) return;
    this.setData({ activeTab: idx });
    this.loadGifts(true);
  },

  addToCart(e) {
    const { id, name } = e.currentTarget.dataset;
    wx.navigateTo({ url: '/pages/product/detail?id=' + id });
  },

  goDetail(e) {
    const { id } = e.currentTarget.dataset;
    wx.navigateTo({ url: '/pages/product/detail?id=' + id });
  },

  // 送礼功能入口
  sendAsGift(e) {
    const { id } = e.currentTarget.dataset;
    wx.navigateTo({ url: '/pages/gift/send?productId=' + id });
  }
});

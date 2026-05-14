// pages/exchange/index.js
const app = getApp();

Page({
  data: {
    products: [],
    memberPoints: 0,
    loading: true,
    refreshing: false,
    activeType: '',
    showConfirm: false,
    confirmItem: null,
    confirmQty: 1,
    exchanging: false
  },

  onLoad() {
    this.loadMemberPoints();
    this.loadProducts();
  },

  onShow() {
    this.loadMemberPoints();
  },

  onRefresh() {
    this.setData({ refreshing: true });
    Promise.all([this.loadMemberPoints(), this.loadProducts()])
      .then(() => this.setData({ refreshing: false }));
  },

  async loadMemberPoints() {
    try {
      const res = await app.request({ url: '/mall/member/info' });
      if (res && res.code === 200) {
        this.setData({ memberPoints: (res.data && res.data.availablePoints) || 0 });
      }
    } catch (e) {}
  },

  async loadProducts() {
    this.setData({ loading: true });
    try {
      let url = '/mall/points/exchange/products';
      if (this.data.activeType) url += '?type=' + this.data.activeType;
      const res = await app.request({ url });
      if (res && res.code === 200) {
        this.setData({ products: res.data || [] });
      }
    } catch (e) {} finally {
      this.setData({ loading: false });
    }
  },

  setType(e) {
    const type = e.currentTarget.dataset.type;
    this.setData({ activeType: type });
    this.loadProducts();
  },

  showExchangeConfirm(e) {
    const item = e.currentTarget.dataset.item;
    if (!item || item.stock <= 0 || this.data.memberPoints < item.requiredPoints) return;
    this.setData({ showConfirm: true, confirmItem: item, confirmQty: 1 });
  },

  hideConfirm() {
    this.setData({ showConfirm: false, confirmItem: null });
  },

  increaseQty() {
    const max = Math.min(
      this.data.confirmItem.stock || 99,
      Math.floor(this.data.memberPoints / this.data.confirmItem.requiredPoints)
    );
    if (this.data.confirmQty < max) {
      this.setData({ confirmQty: this.data.confirmQty + 1 });
    }
  },

  decreaseQty() {
    if (this.data.confirmQty > 1) {
      this.setData({ confirmQty: this.data.confirmQty - 1 });
    }
  },

  async doExchange() {
    if (this.data.exchanging || !this.data.confirmItem) return;
    this.setData({ exchanging: true });
    wx.showLoading({ title: '兑换中...' });
    try {
      const res = await app.request({
        url: '/mall/points/exchange',
        method: 'POST',
        data: { productId: this.data.confirmItem.id, quantity: this.data.confirmQty }
      });
      if (res && res.code === 200) {
        wx.showToast({ title: '兑换成功', icon: 'success' });
        this.setData({ showConfirm: false, confirmItem: null });
        this.loadMemberPoints();
        this.loadProducts();
      } else {
        wx.showToast({ title: (res && res.message) || '兑换失败', icon: 'none' });
      }
    } catch (e) {
      wx.showToast({ title: '兑换失败，请重试', icon: 'none' });
    } finally {
      wx.hideLoading();
      this.setData({ exchanging: false });
    }
  },

  goSign() {
    wx.navigateTo({ url: '/pages/member/sign' });
  },

  goRecords() {
    wx.navigateTo({ url: '/pages/exchange/records' });
  }
});

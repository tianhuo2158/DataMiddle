const app = getApp();
const tracker = require('../../utils/behaviorTracker');

Page({
  data: {
    banners: [
      { id: 1, imageUrl: '', title: '优质供应链', desc: 'QUALITY SUPPLY CHAIN' },
      { id: 2, imageUrl: '', title: '全国发货', desc: 'NATIONWIDE DELIVERY' }
    ],
    hotProducts: [],
    cartCount: 0,
    loadingProducts: false,
    fenceLoaded: true
  },

  onFenceError() {
    this.setData({ fenceLoaded: false });
  },

  onLoad() {
    tracker.setPage('/pages/index/index');
    this.loadHotProducts();
  },

  onHide() {
    tracker.leavePage();
  },

  onShow() {
    this.loadCartCount();
  },

  onPullDownRefresh() {
    this.loadHotProducts().then(() => wx.stopPullDownRefresh());
  },

  async loadHotProducts() {
    this.setData({ loadingProducts: true });
    try {
      const res = await app.request({ url: '/masterdata/product/page?current=1&size=6&status=1', silent: true });
      if (res && res.code === 200) {
        const list = (res.data && res.data.records) || [];
        this.setData({ hotProducts: list });
      }
    } catch (e) {
      console.error('load products error', e);
    } finally {
      this.setData({ loadingProducts: false });
    }
  },

  async loadCartCount() {
    const token = wx.getStorageSync('token');
    if (!token) return;
    try {
      const res = await app.request({ url: '/mall/cart/count', silent: true });
      if (res && res.code === 200) {
        this.setData({ cartCount: res.data || 0 });
      }
    } catch (e) {}
  },

  async addToCart(e) {
    const token = wx.getStorageSync('token');
    if (!token) { wx.navigateTo({ url: '/pages/login/login' }); return; }
    const id = e.currentTarget.dataset.id;
    try {
      const res = await app.request({ url: '/mall/cart/add', method: 'POST', data: { productId: id, quantity: 1 } });
      if (res && res.code === 200) {
        wx.showToast({ title: '已加入购物车', icon: 'success' });
        this.loadCartCount();
        // Track add-to-cart from home page
        const item = (this.data.hotProducts || []).find(p => String(p.id) === String(id));
        tracker.addCart(id, item ? item.productName : '', item ? item.productType : '');
      } else {
        wx.showToast({ title: (res && res.message) || '加购失败', icon: 'none' });
      }
    } catch (e) {}
  },

  goSearch() { wx.navigateTo({ url: '/pages/search/index' }); },
  goCart() { wx.switchTab({ url: '/pages/cart/index' }); },
  goProduct(e) { wx.navigateTo({ url: '/pages/product/detail?id=' + e.currentTarget.dataset.id }); },
  goProductList() { wx.switchTab({ url: '/pages/product/list' }); },
  // 首页功能区/配送区跳转到分类页（PDF问题：首页功能区点击应进入分类）
  goCategory() { wx.switchTab({ url: '/pages/category/index' }); },
  goCategoryNational() { wx.switchTab({ url: '/pages/category/index' }); },
  goCategoryLocal() { wx.switchTab({ url: '/pages/category/index' }); },
  goOrderList() { wx.navigateTo({ url: '/pages/order/list' }); },
  goExchange() { wx.navigateTo({ url: '/pages/exchange/index' }); },
  goPresale() { wx.navigateTo({ url: '/pages/presale/list' }); },
  goSeckill() { wx.navigateTo({ url: '/pages/seckill/index' }); }
});

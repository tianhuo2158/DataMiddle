// pages/store/index.js - Store homepage
const app = getApp();

Page({
  data: {
    storeInfo: null,       // store basic info
    activities: [],        // current activities
    loading: true,
    themeColor: '#52b26b'
  },

  onLoad() {
    const cfg = app.globalData.storeConfig || {};
    this.setData({ themeColor: cfg.theme || '#52b26b' });
    this.loadStoreInfo();
    this.loadActivities();
  },

  onPullDownRefresh() {
    Promise.all([this.loadStoreInfo(), this.loadActivities()])
      .finally(() => wx.stopPullDownRefresh());
  },

  async loadStoreInfo() {
    const cfg = app.globalData.storeConfig || {};
    // Use globalData directly so it works offline / in simulator
    this.setData({
      storeInfo: {
        storeName: cfg.storeName || 'Store',
        logoUrl: cfg.logo || '',
        themeColor: cfg.theme || '#52b26b',
        storeCode: cfg.storeCode || ''
      },
      loading: false
    });

    // Try to fetch fresh data from backend
    try {
      const storeId = cfg.storeId || 1;
      const res = await app.request({ url: '/mall/store/' + storeId, silent: true });
      if (res && res.code === 200 && res.data) {
        this.setData({ storeInfo: res.data });
      }
    } catch (e) {
      console.warn('loadStoreInfo from API failed, using localconfig', e);
    }
  },

  async loadActivities() {
    try {
      const res = await app.request({ url: '/mall/activity/list?status=1&pageSize=5', silent: true });
      if (res && res.code === 200) {
        const list = (res.data && res.data.records) || res.data || [];
        this.setData({ activities: Array.isArray(list) ? list : [] });
      }
    } catch (e) {
      console.warn('loadActivities failed', e);
    }
  },

  goProductList() {
    const storeId = (this.data.storeInfo && this.data.storeInfo.id) || '';
    wx.switchTab({ url: '/pages/product/list' });
    // 存入全局供商品列表筛选
    const app = getApp();
    if (app.globalData && storeId) {
      app.globalData.filterStoreId = storeId;
    }
  },

  goActivity() {
    wx.navigateTo({ url: '/pages/activity/index' });
  },

  goActivityDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: '/pages/activity/index?id=' + id });
  },

  callPhone(e) {
    const phone = e.currentTarget.dataset.phone;
    if (phone) {
      wx.makePhoneCall({ phoneNumber: phone });
    }
  },

  openMap(e) {
    const { lat, lng, name, address } = e.currentTarget.dataset;
    if (lat && lng) {
      wx.openLocation({
        latitude: parseFloat(lat),
        longitude: parseFloat(lng),
        name: name || '',
        address: address || ''
      });
    }
  }
});

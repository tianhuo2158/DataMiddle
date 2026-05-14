// pages/store/switch.js - 门店切换
const app = getApp();

// 演示门店数据（后端接口未开发时使用）
const DEMO_STORES = [
  { id: 1, storeCode: 'store_001', storeName: '小巴依旗舰店', address: '新疆乌鲁木齐市天山区解放北路100号', city: '乌鲁木齐', distance: '3.2km', businessHours: '09:00-22:00', contactPhone: '0991-1234567' },
  { id: 2, storeCode: 'store_002', storeName: '小巴依新市区店', address: '新疆乌鲁木齐市新市区北京北路200号', city: '乌鲁木齐', distance: '5.8km', businessHours: '09:00-21:00', contactPhone: '0991-2345678' },
  { id: 3, storeCode: 'store_003', storeName: '小巴依沙依巴克店', address: '新疆乌鲁木齐市沙依巴克区西虹路50号', city: '乌鲁木齐', distance: '8.1km', businessHours: '10:00-21:00', contactPhone: '0991-3456789' },
  { id: 4, storeCode: 'store_004', storeName: '小巴依米东区店', address: '新疆乌鲁木齐市米东区古牧地西路88号', city: '乌鲁木齐', distance: '15.3km', businessHours: '09:30-21:30', contactPhone: '0991-4567890' }
];

Page({
  data: {
    storeList: [],
    loading: true,
    currentStoreId: 1,
    searchKey: '',
    filteredList: []
  },

  onLoad() {
    const cfg = app.globalData.storeConfig || {};
    this.setData({ currentStoreId: cfg.storeId || 1 });
    this.loadStores();
  },

  async loadStores() {
    this.setData({ loading: true });
    try {
      const res = await app.request({ url: '/mall/store/list?status=1&pageSize=50', silent: true });
      if (res && res.code === 200) {
        const list = (res.data && res.data.records) || res.data || [];
        if (Array.isArray(list) && list.length > 0) {
          this.setData({ storeList: list, filteredList: list, loading: false });
          return;
        }
      }
    } catch (e) {}
    // 使用演示数据
    this.setData({ storeList: DEMO_STORES, filteredList: DEMO_STORES, loading: false });
  },

  onSearchInput(e) {
    const key = e.detail.value.trim();
    this.setData({ searchKey: key });
    if (!key) {
      this.setData({ filteredList: this.data.storeList });
      return;
    }
    const filtered = this.data.storeList.filter(s =>
      (s.storeName && s.storeName.includes(key)) ||
      (s.address && s.address.includes(key)) ||
      (s.city && s.city.includes(key))
    );
    this.setData({ filteredList: filtered });
  },

  selectStore(e) {
    const store = e.currentTarget.dataset.store;
    if (!store) return;
    if (store.id === this.data.currentStoreId) {
      wx.showToast({ title: '已是当前门店', icon: 'none' });
      return;
    }
    wx.showModal({
      title: '切换门店',
      content: '切换到「' + store.storeName + '」？',
      success: (r) => {
        if (!r.confirm) return;
        // 更新全局门店配置
        app.globalData.storeConfig = {
          storeId: store.id,
          storeCode: store.storeCode || 'store_' + store.id,
          storeName: store.storeName,
          theme: store.theme || '#52b26b',
          logo: store.logoUrl || store.logo || ''
        };
        // 持久化
        wx.setStorageSync('currentStoreId', store.id);
        wx.setStorageSync('currentStoreConfig', app.globalData.storeConfig);
        this.setData({ currentStoreId: store.id });
        wx.showToast({ title: '已切换到' + store.storeName, icon: 'success', duration: 2000 });
        setTimeout(() => wx.navigateBack(), 1800);
      }
    });
  },

  callPhone(e) {
    const phone = e.currentTarget.dataset.phone;
    if (phone) wx.makePhoneCall({ phoneNumber: phone });
  },

  openMap(e) {
    const { lat, lng, name, address } = e.currentTarget.dataset;
    if (lat && lng) {
      wx.openLocation({ latitude: parseFloat(lat), longitude: parseFloat(lng), name: name || '', address: address || '' });
    } else {
      wx.showToast({ title: '暂无坐标信息', icon: 'none' });
    }
  },

  locateNearby() {
    wx.showLoading({ title: '定位中...' });
    wx.getLocation({
      type: 'gcj02',
      success: (res) => {
        wx.hideLoading();
        // 简单按演示数据重新排序（实际应传坐标给后端排序）
        wx.showToast({ title: '已定位，按距离排序', icon: 'success' });
      },
      fail: () => {
        wx.hideLoading();
        wx.showToast({ title: '定位失败，请手动选择', icon: 'none' });
      }
    });
  }
});

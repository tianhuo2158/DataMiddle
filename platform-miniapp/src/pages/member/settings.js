// pages/member/settings.js
const app = getApp();

Page({
  data: {
    notifyOrder: true,
    notifyPromo: true,
    notifySystem: true,
    cacheSize: '计算中...',
    version: '1.0.0'
  },

  onLoad() {
    this._loadNotifySettings();
    this._calcCacheSize();
  },

  _loadNotifySettings() {
    const n = wx.getStorageSync('notify_settings') || {};
    this.setData({
      notifyOrder: n.notifyOrder !== false,
      notifyPromo: n.notifyPromo !== false,
      notifySystem: n.notifySystem !== false
    });
  },

  _saveNotifySettings() {
    wx.setStorageSync('notify_settings', {
      notifyOrder: this.data.notifyOrder,
      notifyPromo: this.data.notifyPromo,
      notifySystem: this.data.notifySystem
    });
  },

  _calcCacheSize() {
    wx.getStorageInfo({
      success: (res) => {
        const kb = res.currentSize || 0;
        const size = kb < 1024 ? kb + ' KB' : (kb / 1024).toFixed(1) + ' MB';
        this.setData({ cacheSize: size });
      },
      fail: () => {
        this.setData({ cacheSize: '未知' });
      }
    });
  },

  onNotifyOrderChange(e) {
    this.setData({ notifyOrder: e.detail.value });
    this._saveNotifySettings();
  },

  onNotifyPromoChange(e) {
    this.setData({ notifyPromo: e.detail.value });
    this._saveNotifySettings();
  },

  onNotifySystemChange(e) {
    this.setData({ notifySystem: e.detail.value });
    this._saveNotifySettings();
  },

  goAccount() {
    wx.navigateTo({ url: '/pages/member/account' });
  },

  goPrivacy() {
    wx.showModal({
      title: '隐私政策',
      content: '我们重视您的隐私，您的个人信息仅用于提供会员服务，不会向第三方共享。',
      showCancel: false,
      confirmText: '我知道了'
    });
  },

  goAbout() {
    wx.showModal({
      title: '关于我们',
      content: '供应链数据中心小程序商城\n版本：' + this.data.version + '\n\n如有问题请联系客服。',
      showCancel: false,
      confirmText: '确认'
    });
  },

  clearCache() {
    wx.showModal({
      title: '清除缓存',
      content: '确定要清除本地缓存数据吗？',
      success: (res) => {
        if (!res.confirm) return;
        const keep = ['token', 'userId', 'notify_settings'];
        const keepVals = {};
        keep.forEach(k => { keepVals[k] = wx.getStorageSync(k); });
        wx.clearStorageSync();
        keep.forEach(k => { if (keepVals[k]) wx.setStorageSync(k, keepVals[k]); });
        wx.showToast({ title: '缓存已清除', icon: 'success' });
        this.setData({ cacheSize: '0 KB' });
      }
    });
  },

  logout() {
    wx.showModal({
      title: '确认退出',
      content: '退出后需要重新登录',
      confirmColor: '#e84026',
      success: (res) => {
        if (!res.confirm) return;
        wx.removeStorageSync('token');
        wx.removeStorageSync('userId');
        wx.reLaunch({ url: '/pages/login/login' });
      }
    });
  }
});

// app.js - Multi-store mini program
// Each store has an independent AppID. On launch, the current store is identified
// by matching the runtime appId against the STORE_CONFIG table.
//
// To add a new store: edit config/stores.js and add an entry for the new AppID.
//
// API base URL:
//   Simulator: localhost
//   LAN real device: uncomment the 192.168.x.x line (run ipconfig to find your PC IP)
//   Public real device / preview: uncomment the 8.145.45.40 line

// const BASE_URL = 'http://localhost:8080/api';
const tracker  = require('./utils/behaviorTracker');
// const BASE_URL = 'http://192.168.3.44:8080/api';
// const BASE_URL = 'http://8.145.45.40:8080/api';
const BASE_URL = 'https://api.qijieyuan.top/api';

// ============================================================
// Multi-store config is maintained in config/stores.js
// ============================================================
const { resolveStore, DEFAULT_STORE } = require('./config/stores');

App({
  globalData: {
    baseUrl: BASE_URL,
    token: '',
    userId: null,
    userInfo: null,
    storeConfig: DEFAULT_STORE   // populated in onLaunch
  },

  onLaunch() {
    // ── Identify current store by AppID (delegates to config/stores.js) ──
    this.globalData.storeConfig = resolveStore();
    // ── Restore manually-switched store (overrides AppID-based config) ──
    try {
      const savedStore = wx.getStorageSync('currentStoreConfig');
      if (savedStore && savedStore.storeId) {
        this.globalData.storeConfig = savedStore;
      }
    } catch (e) {}

    // ── Check for updates ────────────────────────────────────
    if (wx.canIUse('getUpdateManager')) {
      const updateManager = wx.getUpdateManager();
      updateManager.onCheckForUpdate(function(res) {
        if (res.hasUpdate) {
          updateManager.onUpdateReady(function() {
            wx.showModal({
              title: '发现新版本',
              content: '新版本已准备好，是否立即重启更新？',
              showCancel: false,
              success: function() {
                updateManager.applyUpdate();
              }
            });
          });
          updateManager.onUpdateFailed(function() {
            wx.showToast({ title: '更新失败，请手动重启小程序', icon: 'none', duration: 3000 });
          });
        }
      });
    }

    // ── Restore session ───────────────────────────────────────
    const token  = wx.getStorageSync('token');
    const userId = wx.getStorageSync('userId');
    if (token) {
      this.globalData.token  = token;
      this.globalData.userId = userId;
    }

    // ── Init behavior tracker ─────────────────────────────────
    tracker.init();
  },

  onHide() {
    // Flush cached behavior events when app goes to background
    tracker.flushCache();
  },

  // ── Unified request helper ─────────────────────────────────
  // Automatically appends:
  //   Authorization: Bearer <token>
  //   X-Store-Id: <storeId>   (required by backend StoreContext interceptor)
  request(options) {
    const token   = wx.getStorageSync('token');
    const storeId = (this.globalData.storeConfig && this.globalData.storeConfig.storeId)
                    ? String(this.globalData.storeConfig.storeId)
                    : '1';

    return new Promise((resolve, reject) => {
      wx.request({
        url: BASE_URL + options.url,
        method: options.method || 'GET',
        data: options.data || {},
        header: {
          'Content-Type': 'application/json',
          'Authorization': token ? 'Bearer ' + token : '',
          'X-Store-Id': storeId
        },
        success: (res) => {
          if (res.statusCode === 401) {
            const hadToken = !!wx.getStorageSync('token');
            wx.removeStorageSync('token');
            wx.removeStorageSync('userId');
            if (hadToken) {
              wx.showToast({ title: '登录已过期，请重新登录', icon: 'none', duration: 2000 });
              setTimeout(() => wx.reLaunch({ url: '/pages/login/login' }), 1500);
            }
            reject(new Error('Unauthorized'));
            return;
          }
          resolve(res.data);
        },
        fail: (err) => {
          if (!options.silent) {
            wx.showToast({ title: '网络请求失败，请稍后重试', icon: 'none' });
          }
          reject(err);
        }
      });
    });
  }
});

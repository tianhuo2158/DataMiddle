/**
 * Multi-store configuration
 *
 * One mini-program AppID maps to one store.
 * When publishing a new store, add an entry below and re-package with the corresponding AppID.
 *
 * Fields:
 *   storeId    - tb_store primary key (backend database id)
 *   storeCode  - unique store code string
 *   storeName  - display name shown in the mini-program
 *   theme      - primary color hex (used for buttons, highlights, etc.)
 *   logo       - optional CDN URL for the store logo image
 */
const STORE_CONFIG = {
  // ---- 小巴依旗舰店（默认/开发模拟器）----
  'wxcef4801fc4742631': {
    storeId:   1,
    storeCode: 'store_001',
    storeName: '小巴依商城',
    theme:     '#52b26b',
    logo:      ''
  }

  // ---- Add more stores here ----
  // Example: East Fresh Xinjiang (Urumqi):
  // 'wx_appid_002': {
  //   storeId:   2,
  //   storeCode: 'store_002',
  //   storeName: 'East Fresh - Xinjiang',
  //   theme:     '#2E7D32',
  //   logo:      'https://cdn.example.com/stores/002/logo.png'
  // },
  //
  // Example: Chengdu franchise store:
  // 'wx_appid_003': {
  //   storeId:   3,
  //   storeCode: 'store_003',
  //   storeName: 'Xiaobaiyi - Chengdu',
  //   theme:     '#FF6B35',
  //   logo:      'https://cdn.example.com/stores/003/logo.png'
  // }
};

/**
 * Default / fallback store used in WeChat DevTools simulator
 * (simulator appId is always a placeholder, not a real AppID)
 */
const DEFAULT_STORE = {
  storeId:   1,
  storeCode: 'store_001',
  storeName: '小巴依商城',
  theme:     '#52b26b',
  logo:      ''
};

/**
 * Resolve the current store config based on the real AppID reported by the runtime.
 * Falls back to DEFAULT_STORE when running in DevTools or when the AppID is unrecognised.
 *
 * Usage (in app.js onLaunch):
 *   const { resolveStore } = require('./config/stores');
 *   this.globalData.storeConfig = resolveStore();
 *
 * @returns {{ storeId: number, storeCode: string, storeName: string, theme: string, logo: string }}
 */
function resolveStore() {
  try {
    const info  = wx.getAccountInfoSync();
    const appId = info && info.miniProgram && info.miniProgram.appId;
    if (appId && STORE_CONFIG[appId]) {
      return STORE_CONFIG[appId];
    }
  } catch (e) {
    // DevTools or wx.getAccountInfoSync not available in some environments
  }
  return DEFAULT_STORE;
}

module.exports = { STORE_CONFIG, DEFAULT_STORE, resolveStore };

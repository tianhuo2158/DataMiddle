/**
 * behaviorTracker.js - Mini Program Behavior Tracking SDK
 *
 * Usage:
 *   const tracker = require('../../utils/behaviorTracker');
 *   tracker.track('VIEW_PRODUCT', { targetType:'PRODUCT', targetId:101, targetName:'Fresh Lamb' });
 *   tracker.flushCache();   // upload cached events in batch
 *
 * Design:
 *   - Critical events (ADD_CART, CREATE_ORDER, PAY_ORDER) are reported immediately.
 *   - Low-priority events (VIEW_PRODUCT, SEARCH) are cached locally and flushed
 *     in batch when: cache >= 20, or on App hide, or after 30s idle.
 *   - If the network is unavailable the cache is kept and retried later.
 */

const app = getApp();

// ─── Constants ────────────────────────────────────────────────────────────────
const CACHE_KEY = '__behavior_cache__';
const MAX_CACHE  = 50;    // max events before forced flush
const BATCH_SIZE = 20;    // flush threshold (normal)
const FLUSH_INTERVAL_MS = 30000;  // auto-flush every 30 s

// Events that must be reported immediately (not cached)
const IMMEDIATE_EVENTS = new Set([
  'ADD_CART',
  'REMOVE_CART',
  'CREATE_ORDER',
  'PAY_ORDER',
  'CANCEL_ORDER',
  'COUPON_USE',
  'COUPON_RECEIVE',
  'SIGN_IN',
]);

// ─── Internal state ───────────────────────────────────────────────────────────
let _flushTimer = null;
let _pagePath   = '';      // current page path (updated by tracker.setPage)
let _refPage    = '';      // previous page path
let _pageEnterTime = 0;    // timestamp when current page was entered

// ─── Helpers ─────────────────────────────────────────────────────────────────
function _getDeviceId() {
  let id = wx.getStorageSync('__device_id__');
  if (!id) {
    id = 'D' + Date.now() + Math.random().toString(36).slice(2, 8).toUpperCase();
    wx.setStorageSync('__device_id__', id);
  }
  return id;
}

function _getMemberId() {
  return app.globalData && app.globalData.userId ? app.globalData.userId : null;
}

function _getStoreId() {
  return app.globalData && app.globalData.storeConfig
    ? app.globalData.storeConfig.storeId
    : 1;
}

function _buildEvent(behaviorType, extra) {
  return {
    memberId:        _getMemberId(),
    behaviorType,
    targetType:      extra.targetType   || null,
    targetId:        extra.targetId     || null,
    targetName:      extra.targetName   || null,
    pagePath:        extra.pagePath     || _pagePath,
    refPage:         extra.refPage      || _refPage,
    staySeconds:     extra.staySeconds  || null,
    amount:          extra.amount       || null,
    productCategory: extra.productCategory || null,
    deviceId:        _getDeviceId(),
    channel:         'MINIAPP',
    storeId:         _getStoreId(),
    extData:         extra.extData ? JSON.stringify(extra.extData) : null,
    behaviorTime:    new Date().toISOString().replace('T', ' ').slice(0, 19),
  };
}

function _getCache() {
  try {
    return wx.getStorageSync(CACHE_KEY) || [];
  } catch (e) {
    return [];
  }
}

function _setCache(list) {
  try {
    wx.setStorageSync(CACHE_KEY, list);
  } catch (e) { /* storage full – discard oldest */ }
}

function _addToCache(event) {
  const list = _getCache();
  list.push(event);
  // If cache is too large, drop oldest events
  if (list.length > MAX_CACHE) list.splice(0, list.length - MAX_CACHE);
  _setCache(list);
}

function _clearCache() {
  wx.removeStorageSync(CACHE_KEY);
}

// ─── Upload ───────────────────────────────────────────────────────────────────
function _reportImmediate(event) {
  const baseUrl = (app.globalData && app.globalData.baseUrl) || 'http://localhost:8080/api';
  const token   = wx.getStorageSync('token') || '';
  const storeId = String(_getStoreId());
  wx.request({
    url:    baseUrl + '/mall/behavior/report',
    method: 'POST',
    data:   event,
    header: {
      'Content-Type': 'application/json',
      'Authorization': token ? 'Bearer ' + token : '',
      'X-Store-Id':   storeId,
    },
    fail() { /* network error – silently ignore for tracking */ }
  });
}

function flushCache() {
  const list = _getCache();
  if (list.length === 0) return;

  const baseUrl = (app.globalData && app.globalData.baseUrl) || 'http://localhost:8080/api';
  const token   = wx.getStorageSync('token') || '';
  const storeId = String(_getStoreId());

  // Take up to 100 events per flush
  const batch = list.splice(0, 100);
  _setCache(list);  // put the rest back first

  wx.request({
    url:    baseUrl + '/mall/behavior/batch-report',
    method: 'POST',
    data:   batch,
    header: {
      'Content-Type': 'application/json',
      'Authorization': token ? 'Bearer ' + token : '',
      'X-Store-Id':   storeId,
    },
    fail() {
      // Put failed batch back to front of cache
      const remaining = _getCache();
      _setCache(batch.concat(remaining));
    }
  });
}

// ─── Auto-flush timer ─────────────────────────────────────────────────────────
function _scheduleFlush() {
  if (_flushTimer) return;
  _flushTimer = setTimeout(() => {
    _flushTimer = null;
    const cache = _getCache();
    if (cache.length > 0) flushCache();
    _scheduleFlush();
  }, FLUSH_INTERVAL_MS);
}

// ─── Public API ──────────────────────────────────────────────────────────────
const tracker = {

  /**
   * Initialize: call once in app.js onLaunch()
   */
  init() {
    _scheduleFlush();
  },

  /**
   * Called by each page in onLoad / onShow to update page path.
   * @param {string} path - current page path, e.g. '/pages/product/detail'
   * @param {string} [ref]  - referring page path
   */
  setPage(path, ref) {
    _refPage         = _pagePath || ref || '';
    _pagePath        = path;
    _pageEnterTime   = Date.now();
  },

  /**
   * Record page leave with stay duration.
   * Call in onHide / onUnload.
   */
  leavePage() {
    if (!_pagePath || !_pageEnterTime) return;
    const stay = Math.round((Date.now() - _pageEnterTime) / 1000);
    if (stay > 1) {
      this.track('VIEW_PAGE', {
        pagePath:    _pagePath,
        staySeconds: stay,
        targetType:  'PAGE',
        targetName:  _pagePath,
      });
    }
    _pageEnterTime = 0;
  },

  /**
   * Main tracking method.
   * @param {string} behaviorType - event name, e.g. 'VIEW_PRODUCT'
   * @param {Object} extra        - additional fields
   */
  track(behaviorType, extra = {}) {
    const event = _buildEvent(behaviorType, extra);

    if (IMMEDIATE_EVENTS.has(behaviorType)) {
      _reportImmediate(event);
    } else {
      _addToCache(event);
      const cache = _getCache();
      if (cache.length >= BATCH_SIZE) {
        flushCache();
      }
    }
  },

  /**
   * Flush cached events (call in app.js onHide)
   */
  flushCache,

  // ── Shortcut methods ──────────────────────────────────────────────────────

  viewProduct(productId, productName, category) {
    this.track('VIEW_PRODUCT', {
      targetType:      'PRODUCT',
      targetId:        productId,
      targetName:      productName,
      productCategory: category || '',
    });
  },

  viewCategory(categoryId, categoryName) {
    this.track('VIEW_CATEGORY', {
      targetType: 'CATEGORY',
      targetId:   categoryId,
      targetName: categoryName,
    });
  },

  search(keyword) {
    this.track('SEARCH', {
      targetType: 'KEYWORD',
      targetName: keyword,
    });
  },

  addCart(productId, productName, category) {
    this.track('ADD_CART', {
      targetType:      'PRODUCT',
      targetId:        productId,
      targetName:      productName,
      productCategory: category || '',
    });
  },

  removeCart(productId, productName) {
    this.track('REMOVE_CART', {
      targetType: 'PRODUCT',
      targetId:   productId,
      targetName: productName,
    });
  },

  createOrder(orderId, amount) {
    this.track('CREATE_ORDER', {
      targetType: 'ORDER',
      targetId:   orderId,
      amount,
    });
  },

  payOrder(orderId, amount) {
    this.track('PAY_ORDER', {
      targetType: 'ORDER',
      targetId:   orderId,
      amount,
    });
  },

  cancelOrder(orderId) {
    this.track('CANCEL_ORDER', {
      targetType: 'ORDER',
      targetId:   orderId,
    });
  },

  shareProduct(productId, productName) {
    this.track('SHARE_PRODUCT', {
      targetType: 'PRODUCT',
      targetId:   productId,
      targetName: productName,
    });
  },

  review(productId, productName) {
    this.track('REVIEW', {
      targetType: 'PRODUCT',
      targetId:   productId,
      targetName: productName,
    });
  },

  signIn() {
    this.track('SIGN_IN', { targetType: 'ACTIVITY' });
  },

  receiveCoupon(couponId, couponName) {
    this.track('COUPON_RECEIVE', {
      targetType: 'COUPON',
      targetId:   couponId,
      targetName: couponName,
    });
  },

  useCoupon(couponId, couponName, amount) {
    this.track('COUPON_USE', {
      targetType: 'COUPON',
      targetId:   couponId,
      targetName: couponName,
      amount,
    });
  },
};

module.exports = tracker;

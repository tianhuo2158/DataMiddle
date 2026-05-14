const app = getApp();

Page({
  data: {
    isLogin: false,
    userInfo: {},
    levelInfo: {},
    pointsInfo: {},
    couponCount: 0,
    lockerCount: 0,
    balance: '0.00',
    storeName: '',
    storeTheme: '#52b26b',
    orderStats: { pending: 0, paid: 0, shipped: 0 },
    isGuide: false,
    guideInfo: {}
  },

  onShow() {
    const token = wx.getStorageSync('token');
    this.setData({ isLogin: !!token });
    const cfg = app.globalData.storeConfig || {};
    this.setData({ storeName: cfg.storeName || '', storeTheme: cfg.theme || '#52b26b' });
    if (token) {
      this.loadUserInfo();
      this.loadPoints();
      this.loadCouponCount();
      this.loadOrderStats();
      this.loadLockerCount();
      this.checkGuideIdentity();  // 快速从缓存恢复，loadUserInfo完成后再验证
    }
  },

  async loadUserInfo() {
    try {
      const res = await app.request({ url: '/mall/member/info' });
      if (res && res.code === 200) {
        const info = res.data || {};
        this.setData({ userInfo: info });
        if (info.totalPoints !== undefined) {
          const pts = info.totalPoints || 0;
          const lr = await app.request({ url: '/mall/member-level/by-points/' + pts, showLoading: false });
          if (lr && lr.code === 200) this.setData({ levelInfo: lr.data || {} });
        }
        // 用户信息加载完成后再检查导购身份（依赖phone字段）
        this.checkGuideIdentityWithPhone(info.phone || info.mobile || '');
      }
    } catch (e) {}
  },

  async loadPoints() {
    try {
      const res = await app.request({ url: '/mall/member/info', silent: true });
      if (res && res.code === 200) {
        const info = res.data || {};
        this.setData({
          pointsInfo: {
            availablePoints: info.availablePoints || 0,
            totalPoints: info.totalPoints || 0
          },
          balance: info.balance != null ? parseFloat(info.balance).toFixed(2) : '0.00'
        });
      }
    } catch (e) {}
  },

  async loadCouponCount() {
    try {
      const res = await app.request({ url: '/mall/my-coupon/list?status=1&pageNum=1&pageSize=100', silent: true });
      if (res && res.code === 200) {
        const list = (res.data && res.data.records) || res.data || [];
        const count = Array.isArray(list) ? list.length : ((res.data && res.data.total) || 0);
        this.setData({ couponCount: count });
      }
    } catch (e) {}
  },

  async loadLockerCount() {
    try {
      const res = await app.request({ url: '/mall/locker/my-count', silent: true });
      if (res && res.code === 200) {
        this.setData({ lockerCount: res.data || 0 });
      }
    } catch (e) {
      this.setData({ lockerCount: 0 });
    }
  },

  async checkGuideIdentity() {
    // 【开发调试】模拟器中强制显示导购工作台入口，上线前删除此段
    if (typeof __wxConfig !== 'undefined' && __wxConfig.envVersion === 'develop') {
      const mockGuide = wx.getStorageSync('guideInfo') || {
        staffId: 1, staffName: '测试导购', storeId: 1, storeName: '测试门店'
      };
      wx.setStorageSync('guideInfo', mockGuide);
      this.setData({ isGuide: true, guideInfo: mockGuide });
      return;
    }
    // 先从缓存中读取，避免每次都请求接口
    const cached = wx.getStorageSync('guideInfo');
    if (cached && cached.staffId) {
      this.setData({ isGuide: true, guideInfo: cached });
    }
    // 不重复发起接口，等 loadUserInfo 完成后由 checkGuideIdentityWithPhone 更新
  },

  async checkGuideIdentityWithPhone(phone) {
    try {
      // 先从缓存中读取，避免每次都请求接口
      const cached = wx.getStorageSync('guideInfo');
      if (cached && cached.staffId) {
        this.setData({ isGuide: true, guideInfo: cached });
        return;
      }
      if (!phone) return;
      const res = await app.request({
        url: '/mall/guide-staff/check-identity?phone=' + phone,
        showLoading: false,
        silent: true
      });
      if (res && res.code === 200 && res.data && res.data.isGuide) {
        const guideInfo = {
          staffId: res.data.staffId,
          staffName: res.data.staffName || '',
          storeId: res.data.storeId || null,
          storeName: res.data.storeName || ''
        };
        wx.setStorageSync('guideInfo', guideInfo);
        this.setData({ isGuide: true, guideInfo });
      } else {
        wx.removeStorageSync('guideInfo');
        this.setData({ isGuide: false });
      }
    } catch (e) {}
  },

  async loadOrderStats() {
    try {
      const [r1, r2, r3] = await Promise.allSettled([
        app.request({ url: '/mall/order/list?status=PENDING', silent: true }),
        app.request({ url: '/mall/order/list?status=PAID', silent: true }),
        app.request({ url: '/mall/order/list?status=SHIPPED', silent: true })
      ]);
      const count = (r) => (r.status === 'fulfilled' && r.value && r.value.code === 200)
        ? ((r.value.data || []).length || 0) : 0;
      this.setData({ orderStats: { pending: count(r1), paid: count(r2), shipped: count(r3) } });
    } catch (e) {}
  },

  showQrCode() { wx.navigateTo({ url: '/pages/member/qrcode' }); },
  goEditProfile() { wx.navigateTo({ url: '/pages/member/edit-profile' }); },
  goLogin() { wx.navigateTo({ url: '/pages/login/login' }); },
  goOrderList() { wx.navigateTo({ url: '/pages/order/list' }); },
  goOrder(e) { wx.navigateTo({ url: '/pages/order/list?status=' + e.currentTarget.dataset.status }); },
  goAfterSaleList() { wx.navigateTo({ url: '/pages/aftersale/list' }); },
  goPoints() { wx.navigateTo({ url: '/pages/member/points' }); },
  goCoupon() { wx.navigateTo({ url: '/pages/member/coupon' }); },
  goBalance() { wx.navigateTo({ url: '/pages/member/balance' }); },
  goAddress() { wx.navigateTo({ url: '/pages/member/address' }); },
  goSign() { wx.navigateTo({ url: '/pages/member/sign' }); },
  goExchange() { wx.navigateTo({ url: '/pages/exchange/index' }); },
  goMessage() { wx.navigateTo({ url: '/pages/member/message' }); },
  goInvoice() { wx.navigateTo({ url: '/pages/member/invoice' }); },
  goSettings() { wx.navigateTo({ url: '/pages/member/settings' }); },
  goActivity() { wx.navigateTo({ url: '/pages/activity/index' }); },
  goPointsTransfer() { wx.navigateTo({ url: '/pages/member/points-transfer' }); },
  goPointsLog() { wx.navigateTo({ url: '/pages/member/points-log' }); },
  goPostalApply() { wx.navigateTo({ url: '/pages/member/postal-apply' }); },
  goSendGift() { wx.navigateTo({ url: '/pages/gift/send' }); },
  goStoreHome() { wx.navigateTo({ url: '/pages/store/index' }); },
  goSwitchStore() { wx.navigateTo({ url: '/pages/store/switch' }); },

  // 新增功能跳转
  goLocker() { wx.navigateTo({ url: '/pages/member/locker' }); },
  goStoreDelivery() { wx.navigateTo({ url: '/pages/member/store-delivery' }); },
  goGiftCard() { wx.navigateTo({ url: '/pages/member/gift-card' }); },
  goMemberDay() { wx.navigateTo({ url: '/pages/member/member-day' }); },
  goBirthday() { wx.navigateTo({ url: '/pages/member/birthday' }); },
  goECard() { wx.navigateTo({ url: '/pages/member/e-card' }); },
  goWorkbench() { wx.navigateTo({ url: '/pages/guide/workbench' }); },

  logout() {
    wx.showModal({
      title: '确认退出',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          wx.removeStorageSync('token');
          wx.removeStorageSync('userId');
          this.setData({ isLogin: false, userInfo: {}, levelInfo: {}, pointsInfo: {}, balance: '0.00', lockerCount: 0 });
        }
      }
    });
  }
});

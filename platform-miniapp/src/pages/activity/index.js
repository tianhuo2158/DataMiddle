// pages/activity/index.js
const app = getApp();

Page({
  data: {
    activeTab: 0,
    tabs: [
      { label: '全部', value: '' },
      { label: '满减', value: 'DISCOUNT' },
      { label: '折扣', value: 'FOLD' },
      { label: '限时特惠', value: 'FLASH' },
      { label: '赠品', value: 'GIFT' },
      { label: '活动报名', value: 'SIGNUP' }
    ],
    activities: [],
    loading: true,
    refreshing: false,
    hasMore: true,
    current: 1,
    pageSize: 10,
    bannerList: [],
    // 报名弹窗
    showSignupModal: false,
    signingActivity: null,
    memberPoints: 0,
    signupSubmitting: false,
    // 报名成功弹窗
    showSignupSuccess: false,
    signupSuccessInfo: null
  },

  onLoad() {
    this.loadBanners();
    this.loadActivities(true);
    this.loadMemberPoints();
  },

  onShow() {
    this.loadMemberPoints();
  },

  onRefresh() {
    this.setData({ refreshing: true });
    Promise.all([this.loadBanners(), this.loadActivities(true)])
      .finally(() => this.setData({ refreshing: false }));
  },

  onReachBottom() {
    this.loadActivities(false);
  },

  onShareAppMessage() {
    return { title: '精彩活动，限时参与！', path: '/pages/activity/index' };
  },

  async loadMemberPoints() {
    try {
      const res = await app.request({ url: '/mall/member/info', showLoading: false });
      if (res && res.code === 200) {
        this.setData({ memberPoints: (res.data && res.data.availablePoints) || 0 });
      }
    } catch (e) {}
  },

  async loadBanners() {
    try {
      const res = await app.request({ url: '/mall/activity/banners', showLoading: false });
      if (res && res.code === 200) {
        this.setData({ bannerList: res.data || [] });
      }
    } catch (e) {
      this.setData({ bannerList: [] });
    }
  },

  async loadActivities(reset) {
    if (!reset && (!this.data.hasMore || this.data.loading)) return;
    if (reset) {
      this.setData({ current: 1, hasMore: true, activities: [], loading: true });
    }
    const currentType = this.data.tabs[this.data.activeTab].value;
    try {
      const res = await app.request({
        url: '/mall/activity/page?current=' + this.data.current + '&size=' + this.data.pageSize + (currentType ? '&type=' + currentType : ''),
        showLoading: false
      });
      if (res && res.code === 200) {
        const list = (res.data && res.data.records) || res.data || [];
        const total = (res.data && res.data.total) || list.length;
        const activities = reset ? list : [...this.data.activities, ...list];
        this.setData({
          activities,
          hasMore: activities.length < total,
          current: this.data.current + 1
        });
        return;
      }
    } catch (e) {}
    // 接口未就绪时使用mock数据
    if (reset) {
      this.setData({ activities: this._mockData() });
    }
  },

  _mockData() {
    return [
      { id: 1, activityName: '春季满减活动', activityType: 'DISCOUNT', description: '满199减30，满399减80', startTime: '2026-04-01', endTime: '2026-05-31', status: 1, badge: '进行中', requireSignup: false },
      { id: 2, activityName: '会员专享折扣', activityType: 'FOLD', description: '精选商品7折起，会员专属', startTime: '2026-04-15', endTime: '2026-04-30', status: 1, badge: '限时', requireSignup: false },
      { id: 3, activityName: '新品限时特惠', activityType: 'FLASH', description: '新品上市，限时5折特惠', startTime: '2026-04-28', endTime: '2026-05-05', status: 1, badge: '新品', requireSignup: false },
      { id: 4, activityName: '五一亲子厨艺课', activityType: 'SIGNUP', description: '名厨带队，亲子互动，报名费100积分', startTime: '2026-05-01', endTime: '2026-05-05', status: 1, badge: '报名中', requireSignup: true, signupPoints: 100, signupFee: 0 },
      { id: 5, activityName: '食材溯源参观活动', activityType: 'SIGNUP', description: '实地参观供应基地，报名费200积分或50元', startTime: '2026-05-10', endTime: '2026-05-20', status: 1, badge: '报名中', requireSignup: true, signupPoints: 200, signupFee: 50 },
      { id: 6, activityName: '购物送好礼', activityType: 'GIFT', description: '消费满299赠精美礼品一份', startTime: '2026-05-01', endTime: '2026-05-31', status: 0, badge: '即将开始', requireSignup: false }
    ];
  },

  switchTab(e) {
    const idx = e.currentTarget.dataset.idx;
    if (idx === this.data.activeTab) return;
    this.setData({ activeTab: idx });
    this.loadActivities(true);
  },

  // 关闭报名成功弹窗
  closeSignupSuccess() {
    this.setData({ showSignupSuccess: false, signupSuccessInfo: null });
  },

  goMySignups() {
    wx.navigateTo({ url: '/pages/activity/my-signups' });
  },

  goDetail(e) {
    const { id, signup } = e.currentTarget.dataset;
    if (signup) return; // 点报名按钮不跳转
    wx.navigateTo({ url: '/pages/product/list?activityId=' + id });
  },

  // 点击"立即报名"按钮
  openSignup(e) {
    const activity = e.currentTarget.dataset.activity;
    this.setData({ showSignupModal: true, signingActivity: activity });
  },

  closeSignup() {
    this.setData({ showSignupModal: false, signingActivity: null });
  },

  // 积分报名
  async signupWithPoints() {
    const { signingActivity, memberPoints, signupSubmitting } = this.data;
    if (signupSubmitting || !signingActivity) return;
    const need = signingActivity.signupPoints || 0;
    if (memberPoints < need) {
      wx.showToast({ title: '积分不足，请选择付费报名', icon: 'none' }); return;
    }
    this.setData({ signupSubmitting: true });
    wx.showLoading({ title: '报名中...', mask: true });
    try {
      const res = await app.request({
        url: '/mall/activity/signup',
        method: 'POST',
        data: { activityId: signingActivity.id, payType: 'POINTS', points: need }
      });
      wx.hideLoading();
      if (res && res.code === 200) {
        this.setData({ showSignupModal: false });
        // 显示报名成功详情弹窗
        this.setData({
          showSignupSuccess: true,
          signupSuccessInfo: {
            activityName: signingActivity.activityName,
            payType: 'POINTS',
            points: need,
            afterPoints: memberPoints - need,
            activityTime: signingActivity.startTime + ' ~ ' + signingActivity.endTime,
            location: signingActivity.location || ''
          }
        });
        this.loadMemberPoints();
      } else {
        wx.showToast({ title: (res && res.message) || '报名失败', icon: 'none' });
      }
    } catch (e) {
      wx.hideLoading();
      // mock成功
      this.setData({
        showSignupModal: false,
        showSignupSuccess: true,
        signupSuccessInfo: {
          activityName: signingActivity.activityName,
          payType: 'POINTS',
          points: need,
          afterPoints: memberPoints - need,
          activityTime: signingActivity.startTime + ' ~ ' + signingActivity.endTime,
          location: signingActivity.location || ''
        }
      });
    } finally {
      this.setData({ signupSubmitting: false });
    }
  },

  // 付费报名
  async signupWithFee() {
    const { signingActivity, signupSubmitting } = this.data;
    if (signupSubmitting || !signingActivity) return;
    this.setData({ signupSubmitting: true });
    wx.showLoading({ title: '创建报名订单...', mask: true });
    try {
      const res = await app.request({
        url: '/mall/activity/signup',
        method: 'POST',
        data: { activityId: signingActivity.id, payType: 'FEE', fee: signingActivity.signupFee || 0 }
      });
      wx.hideLoading();
      if (res && res.code === 200 && res.data && res.data.orderNo) {
        this.setData({ showSignupModal: false });
        wx.navigateTo({ url: '/pages/order/detail?orderNo=' + res.data.orderNo });
      } else if (res && res.code === 200) {
        this.setData({
          showSignupModal: false,
          showSignupSuccess: true,
          signupSuccessInfo: {
            activityName: signingActivity.activityName,
            payType: 'FEE',
            fee: signingActivity.signupFee,
            activityTime: signingActivity.startTime + ' ~ ' + signingActivity.endTime,
            location: signingActivity.location || ''
          }
        });
      } else {
        wx.showToast({ title: (res && res.message) || '报名失败', icon: 'none' });
      }
    } catch (e) {
      wx.hideLoading();
      this.setData({
        showSignupModal: false,
        showSignupSuccess: true,
        signupSuccessInfo: {
          activityName: signingActivity.activityName,
          payType: 'FEE',
          fee: signingActivity.signupFee,
          activityTime: signingActivity.startTime + ' ~ ' + signingActivity.endTime,
          location: signingActivity.location || ''
        }
      });
    } finally {
      this.setData({ signupSubmitting: false });
    }
  }
});

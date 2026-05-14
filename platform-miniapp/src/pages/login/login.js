const app = getApp();

Page({
  data: {
    // 登录模式: 'phone'(正式微信授权) / 'dev'(开发测试)
    loginMode: 'phone',
    userId: '1',
    loading: false,
    // 微信手机号授权提示
    phoneAuthTip: '点击下方按钮，通过微信授权手机号一键登录',
  },

  onLoad() {
    // 如果已有token，直接跳转
    const token = wx.getStorageSync('token');
    if (token) {
      this._navBack();
    }
  },

  // 微信手机号授权登录（生产环境）
  async onGetPhoneNumber(e) {
    if (e.detail.errMsg !== 'getPhoneNumber:ok') {
      wx.showToast({ title: '已取消授权', icon: 'none' });
      return;
    }
    this.setData({ loading: true });
    try {
      // 先获取 code
      const loginRes = await new Promise((resolve, reject) => {
        wx.login({
          success: resolve,
          fail: reject
        });
      });
      const res = await app.request({
        url: '/mall/auth/phone-login',
        method: 'POST',
        data: {
          code: loginRes.code,
          encryptedData: e.detail.encryptedData,
          iv: e.detail.iv,
          phoneCode: e.detail.code
        }
      });
      if (res && res.code === 200 && res.data && res.data.accessToken) {
        this._saveToken(res.data);
        wx.showToast({ title: '登录成功', icon: 'success' });
        setTimeout(() => this._navBack(), 800);
      } else {
        wx.showToast({ title: (res && res.message) || '登录失败', icon: 'none', duration: 3000 });
      }
    } catch (e) {
      console.error('Phone login error:', e);
      wx.showToast({ title: '授权失败，请重试', icon: 'none', duration: 2000 });
    } finally {
      this.setData({ loading: false });
    }
  },

  // 切换到微信快捷登录模式
  switchToDevMode() {
    this.setData({ loginMode: 'dev' });
  },

  // 微信快捷登录（用wx.login code自动创建/登录用户，无需手机号授权）
  async doDevLogin() {
    this.setData({ loading: true });
    try {
      const loginRes = await new Promise((resolve, reject) => {
        wx.login({ success: resolve, fail: reject });
      });
      const res = await app.request({
        url: '/mall/auth/wx-login',
        method: 'POST',
        data: { code: loginRes.code }
      });
      if (res && res.code === 200 && res.data && res.data.accessToken) {
        this._saveToken(res.data);
        wx.showToast({ title: '登录成功', icon: 'success' });
        setTimeout(() => this._navBack(), 800);
      } else {
        wx.showToast({ title: (res && res.message) || '登录失败', icon: 'none', duration: 3000 });
      }
    } catch (err) {
      console.error('WxLogin error:', err);
      wx.showToast({ title: '登录失败，请稍后重试', icon: 'none', duration: 3000 });
    } finally {
      this.setData({ loading: false });
    }
  },

  onUserIdInput(e) { this.setData({ userId: e.detail.value }); },

  _saveToken(data) {
    const token = data.accessToken;
    const uid = data.userId;
    wx.setStorageSync('token', token);
    if (uid) wx.setStorageSync('userId', uid);
    app.globalData.token = token;
    app.globalData.userId = uid;
  },

  _navBack() {
    const pages = getCurrentPages();
    if (pages.length > 1) wx.navigateBack();
    else wx.switchTab({ url: '/pages/index/index' });
  }
});

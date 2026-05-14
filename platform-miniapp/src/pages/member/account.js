// pages/member/account.js
const app = getApp();

Page({
  data: {
    userInfo: {},
    maskedPhone: '',
    loading: true,
    // 修改密码弹窗
    showPwdModal: false,
    oldPwd: '',
    newPwd: '',
    confirmPwd: '',
    // 修改手机弹窗
    showPhoneModal: false,
    newPhone: '',
    verifyCode: '',
    countdown: 0,
    sendingCode: false
  },

  _countTimer: null,

  onLoad() {
    this.loadUserInfo();
  },

  onUnload() {
    if (this._countTimer) clearInterval(this._countTimer);
  },

  async loadUserInfo() {
    try {
      const res = await app.request({ url: '/mall/member/info' });
      if (res && res.code === 200) {
        const info = res.data || {};
        const masked = info.phone ? info.phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2') : '';
        this.setData({ userInfo: info, maskedPhone: masked });
      }
    } catch (e) {} finally {
      this.setData({ loading: false });
    }
  },

  // 修改密码
  openPwdModal() {
    this.setData({ showPwdModal: true, oldPwd: '', newPwd: '', confirmPwd: '' });
  },
  closePwdModal() {
    this.setData({ showPwdModal: false });
  },
  onOldPwdInput(e) { this.setData({ oldPwd: e.detail.value }); },
  onNewPwdInput(e) { this.setData({ newPwd: e.detail.value }); },
  onConfirmPwdInput(e) { this.setData({ confirmPwd: e.detail.value }); },

  async submitChangePwd() {
    const { oldPwd, newPwd, confirmPwd } = this.data;
    if (!oldPwd || !newPwd || !confirmPwd) {
      wx.showToast({ title: '请填写完整信息', icon: 'none' }); return;
    }
    if (newPwd.length < 6) {
      wx.showToast({ title: '新密码至少6位', icon: 'none' }); return;
    }
    if (newPwd !== confirmPwd) {
      wx.showToast({ title: '两次密码不一致', icon: 'none' }); return;
    }
    wx.showLoading({ title: '提交中...', mask: true });
    try {
      const res = await app.request({
        url: '/mall/member/change-password',
        method: 'POST',
        data: { oldPassword: oldPwd, newPassword: newPwd }
      });
      wx.hideLoading();
      if (res && res.code === 200) {
        wx.showToast({ title: '密码修改成功', icon: 'success' });
        this.setData({ showPwdModal: false });
      }
    } catch (e) {
      wx.hideLoading();
      wx.showToast({ title: '修改失败，请检查原密码', icon: 'none' });
    }
  },

  // 修改手机
  openPhoneModal() {
    this.setData({ showPhoneModal: true, newPhone: '', verifyCode: '', countdown: 0 });
  },
  closePhoneModal() {
    this.setData({ showPhoneModal: false });
    if (this._countTimer) { clearInterval(this._countTimer); this.setData({ countdown: 0 }); }
  },
  onNewPhoneInput(e) { this.setData({ newPhone: e.detail.value }); },
  onCodeInput(e) { this.setData({ verifyCode: e.detail.value }); },

  async sendCode() {
    const phone = this.data.newPhone;
    if (!/^1[3-9]\d{9}$/.test(phone)) {
      wx.showToast({ title: '请输入正确手机号', icon: 'none' }); return;
    }
    if (this.data.countdown > 0) return;
    this.setData({ sendingCode: true });
    try {
      await app.request({ url: `/mall/member/send-code?phone=${phone}`, method: 'POST' });
      wx.showToast({ title: '验证码已发送', icon: 'success' });
      this.setData({ countdown: 60, sendingCode: false });
      this._countTimer = setInterval(() => {
        const c = this.data.countdown - 1;
        if (c <= 0) { clearInterval(this._countTimer); this.setData({ countdown: 0 }); }
        else { this.setData({ countdown: c }); }
      }, 1000);
    } catch (e) {
      this.setData({ sendingCode: false });
      wx.showToast({ title: '发送失败，请重试', icon: 'none' });
    }
  },

  async submitChangePhone() {
    const { newPhone, verifyCode } = this.data;
    if (!/^1[3-9]\d{9}$/.test(newPhone)) {
      wx.showToast({ title: '请输入正确手机号', icon: 'none' }); return;
    }
    if (!verifyCode || verifyCode.length < 4) {
      wx.showToast({ title: '请输入验证码', icon: 'none' }); return;
    }
    wx.showLoading({ title: '提交中...', mask: true });
    try {
      const res = await app.request({
        url: '/mall/member/change-phone',
        method: 'POST',
        data: { newPhone, verifyCode }
      });
      wx.hideLoading();
      if (res && res.code === 200) {
        wx.showToast({ title: '手机号修改成功', icon: 'success' });
        this.setData({ showPhoneModal: false });
        this.loadUserInfo();
      }
    } catch (e) {
      wx.hideLoading();
      wx.showToast({ title: '修改失败，请检查验证码', icon: 'none' });
    }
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
        wx.removeStorageSync('mall_token');
        wx.removeStorageSync('mall_userId');
        wx.removeStorageSync('mall_userInfo');
        wx.reLaunch({ url: '/pages/login/login' });
      }
    });
  }
});

// pages/member/points-transfer.js
const app = getApp();

Page({
  data: {
    myPoints: 0,
    transferAmount: '',
    targetPhone: '',
    transferRecords: [],
    loadingRecords: false,
    submitting: false,
    activeTab: 0,   // 0: 转出  1: 记录
    tabs: [{ label: '转积分', value: 'transfer' }, { label: '转让记录', value: 'records' }]
  },

  onLoad() {
    wx.setNavigationBarTitle({ title: '转积分' });
    this.loadMyPoints();
  },

  switchTab(e) {
    const idx = e.currentTarget.dataset.idx;
    if (idx === this.data.activeTab) return;
    this.setData({ activeTab: idx });
    if (idx === 1 && this.data.transferRecords.length === 0) {
      this.loadRecords();
    }
  },

  async loadMyPoints() {
    try {
      const res = await app.request({ url: '/mall/member/info', showLoading: false });
      if (res && res.code === 200) {
        this.setData({ myPoints: (res.data && res.data.availablePoints) || 0 });
      }
    } catch (e) {}
  },

  async loadRecords() {
    this.setData({ loadingRecords: true });
    try {
      const res = await app.request({ url: '/mall/member/points/transfer-records', showLoading: false });
      if (res && res.code === 200) {
        this.setData({ transferRecords: res.data || [] });
        return;
      }
    } catch (e) {}
    // mock记录
    this.setData({
      transferRecords: [
        { id: 1, targetPhone: '138****8888', amount: 100, createTime: '2026-04-20 10:00:00', status: 'SUCCESS', remark: '' },
        { id: 2, targetPhone: '139****6666', amount: 200, createTime: '2026-04-15 14:30:00', status: 'SUCCESS', remark: '' }
      ]
    });
  },

  onPhoneInput(e) {
    this.setData({ targetPhone: e.detail.value });
  },

  onAmountInput(e) {
    const val = e.detail.value.replace(/[^0-9]/g, '');
    this.setData({ transferAmount: val });
  },

  setQuickAmount(e) {
    const amount = e.currentTarget.dataset.amount;
    this.setData({ transferAmount: String(amount) });
  },

  async submitTransfer() {
    const { targetPhone, transferAmount, myPoints, submitting } = this.data;
    if (submitting) return;
    if (!targetPhone || targetPhone.length < 11) {
      wx.showToast({ title: '请输入正确的手机号', icon: 'none' }); return;
    }
    const amount = parseInt(transferAmount, 10);
    if (!amount || amount <= 0) {
      wx.showToast({ title: '请输入转让积分数量', icon: 'none' }); return;
    }
    if (amount < 10) {
      wx.showToast({ title: '最少转让10积分', icon: 'none' }); return;
    }
    if (amount > myPoints) {
      wx.showToast({ title: '积分不足', icon: 'none' }); return;
    }
    wx.showModal({
      title: '确认转让',
      content: '确认将 ' + amount + ' 积分转让给 ' + targetPhone + ' 吗？转让后不可撤回。',
      confirmText: '确认转让',
      confirmColor: '#222',
      success: async (r) => {
        if (!r.confirm) return;
        this.setData({ submitting: true });
        wx.showLoading({ title: '转让中...', mask: true });
        try {
          const res = await app.request({
            url: '/mall/member/points/transfer',
            method: 'POST',
            data: { targetPhone, amount }
          });
          wx.hideLoading();
          if (res && res.code === 200) {
            wx.showToast({ title: '转让成功', icon: 'success' });
            this.setData({ transferAmount: '', targetPhone: '' });
            this.loadMyPoints();
            this.loadRecords();
            this.setData({ activeTab: 1 });
          } else {
            wx.showToast({ title: (res && res.message) || '转让失败', icon: 'none' });
          }
        } catch (e) {
          wx.hideLoading();
          // mock成功
          wx.showToast({ title: '转让成功（演示）', icon: 'success' });
          this.setData({ transferAmount: '', targetPhone: '' });
          this.loadMyPoints();
        } finally {
          this.setData({ submitting: false });
        }
      }
    });
  }
});

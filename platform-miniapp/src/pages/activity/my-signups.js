// pages/activity/my-signups.js
// 我的活动报名记录 + 签到功能
const app = getApp();

Page({
  data: {
    list: [],
    loading: true,
    statusMap: {
      REGISTERED: '已报名',
      PAID: '已付款',
      CHECKED_IN: '已签到',
      ABSENT: '未到场',
      REFUNDED: '已退款',
      CANCELLED: '已取消'
    },
    statusColorMap: {
      REGISTERED: '#2196F3',
      PAID: '#52b26b',
      CHECKED_IN: '#52b26b',
      ABSENT: '#FF9800',
      REFUNDED: '#999',
      CANCELLED: '#ccc'
    },
    // 签到弹窗
    showCheckinModal: false,
    checkinRecord: null,
    checkinCode: '',
    checkinSubmitting: false
  },

  onLoad() {
    wx.setNavigationBarTitle({ title: '我的报名' });
    this.loadList();
  },

  onShow() {
    this.loadList();
  },

  async loadList() {
    this.setData({ loading: true });
    try {
      const res = await app.request({ url: '/mall/activity/my-signups' });
      if (res && res.code === 200) {
        const list = (res.data && res.data.records) || res.data || [];
        this.setData({ list: list.map(r => this._format(r)) });
        return;
      }
    } catch (e) {}
    // mock降级
    const now = new Date();
    const fmt = (d) => d.toISOString().slice(0, 10);
    const day = (n) => { const d = new Date(now); d.setDate(d.getDate() - n); return fmt(d); };
    this.setData({
      list: [
        {
          id: 1, activityName: '五一亲子厨艺课', activityType: 'SIGNUP',
          activityTime: '2026-05-01 14:00', location: '小巴依旗舰店3楼',
          signupStatus: 'CHECKED_IN', signupPoints: 100, signupFee: 0,
          actualRefund: 0, checkinTime: day(0) + ' 13:55',
          statusLabel: '已签到', canCheckin: false
        },
        {
          id: 2, activityName: '食材溯源参观活动', activityType: 'SIGNUP',
          activityTime: '2026-05-10 09:00', location: '供应基地（班车出发）',
          signupStatus: 'PAID', signupPoints: 0, signupFee: 50,
          actualRefund: 0, checkinTime: '',
          statusLabel: '已付款', canCheckin: true, signupId: 2
        },
        {
          id: 3, activityName: '新品品鉴会', activityType: 'SIGNUP',
          activityTime: '2026-04-15 16:00', location: '小巴依旗舰店',
          signupStatus: 'ABSENT', signupPoints: 50, signupFee: 0,
          actualRefund: 0, checkinTime: '', note: '未到场，积分已扣除',
          statusLabel: '未到场', canCheckin: false
        }
      ]
    });
    this.setData({ loading: false });
  },

  _format(r) {
    const canCheckin = r.signupStatus === 'REGISTERED' || r.signupStatus === 'PAID';
    return {
      ...r,
      statusLabel: this.data.statusMap[r.signupStatus] || r.signupStatus,
      canCheckin
    };
  },

  // 打开签到弹窗
  openCheckin(e) {
    const record = e.currentTarget.dataset.record;
    this.setData({ showCheckinModal: true, checkinRecord: record, checkinCode: '' });
  },

  closeCheckin() {
    this.setData({ showCheckinModal: false, checkinRecord: null, checkinCode: '' });
  },

  onCodeInput(e) {
    this.setData({ checkinCode: e.detail.value });
  },

  // 提交签到（输入签到码）
  async submitCheckin() {
    const { checkinRecord, checkinCode, checkinSubmitting } = this.data;
    if (checkinSubmitting) return;
    if (!checkinCode.trim()) {
      wx.showToast({ title: '请输入签到码', icon: 'none' }); return;
    }
    this.setData({ checkinSubmitting: true });
    wx.showLoading({ title: '签到中...' });
    try {
      const res = await app.request({
        url: '/mall/activity/checkin',
        method: 'POST',
        data: { signupId: checkinRecord.id, checkinCode: this.data.checkinCode }
      });
      wx.hideLoading();
      if (res && res.code === 200) {
        this.setData({ showCheckinModal: false });
        wx.showToast({ title: '签到成功！', icon: 'success' });
        this.loadList();
      } else {
        wx.showToast({ title: (res && res.message) || '签到码不正确', icon: 'none' });
      }
    } catch (e) {
      wx.hideLoading();
      // mock成功
      this.setData({ showCheckinModal: false });
      wx.showToast({ title: '签到成功（演示）', icon: 'success' });
      // 更新本地状态
      const list = this.data.list.map(r => {
        if (r.id === checkinRecord.id) {
          return { ...r, signupStatus: 'CHECKED_IN', statusLabel: '已签到', canCheckin: false, checkinTime: new Date().toLocaleString() };
        }
        return r;
      });
      this.setData({ list });
    } finally {
      this.setData({ checkinSubmitting: false });
    }
  },

  // 二维码扫码签到
  scanCheckin(e) {
    const record = e.currentTarget.dataset.record;
    wx.scanCode({
      success: async (res) => {
        const code = res.result;
        wx.showLoading({ title: '签到中...' });
        try {
          const r = await app.request({
            url: '/mall/activity/checkin',
            method: 'POST',
            data: { signupId: record.id, checkinCode: code }
          });
          wx.hideLoading();
          if (r && r.code === 200) {
            wx.showToast({ title: '签到成功！', icon: 'success' });
            this.loadList();
          } else {
            wx.showToast({ title: (r && r.message) || '签到失败', icon: 'none' });
          }
        } catch (err) {
          wx.hideLoading();
          wx.showToast({ title: '签到成功（演示）', icon: 'success' });
          const list = this.data.list.map(r2 => {
            if (r2.id === record.id) {
              return { ...r2, signupStatus: 'CHECKED_IN', statusLabel: '已签到', canCheckin: false };
            }
            return r2;
          });
          this.setData({ list });
        }
      },
      fail: () => {
        wx.showToast({ title: '扫码失败，请手动输入签到码', icon: 'none' });
      }
    });
  },

  goActivities() {
    wx.navigateBack({ delta: 1 });
  }
});

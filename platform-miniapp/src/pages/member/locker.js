const app = getApp();
Page({
  data: { lockerList: [], historyCount: 0, loading: false },
  onLoad() { this.loadLockerList(); },
  onShow() { this.loadLockerList(); },
  async loadLockerList() {
    this.setData({ loading: true });
    try {
      const res = await app.request({ url: '/mall/locker/my-list', method: 'GET' });
      if (res && res.code === 200) {
        const list = res.data || [];
        const history = list.filter(i => i.status === 'PICKED').length;
        this.setData({ lockerList: list.filter(i => i.status === 'STORED'), historyCount: history });
      }
    } catch (e) {
      this.setData({ lockerList: [] });
    } finally {
      this.setData({ loading: false });
    }
  },
  applyLocker() {
    wx.showModal({
      title: '申请寄存',
      content: '请携带商品到店，由店员协助办理寄存手续。\n\n如需了解详情，可联系门店客服。',
      confirmText: '联系客服',
      cancelText: '知道了',
      success: (res) => {
        if (res.confirm) {
          wx.makePhoneCall({
            phoneNumber: '',
            fail: () => {
              wx.showToast({ title: '请到店咨询店员', icon: 'none' });
            }
          });
        }
      }
    });
  }
});

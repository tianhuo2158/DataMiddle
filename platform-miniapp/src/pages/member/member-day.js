const app = getApp();
Page({
  data: { currentGift: {}, historyList: [], loading: false },
  onLoad() { this.loadMemberDay(); },
  async loadMemberDay() {
    this.setData({ loading: true });
    try {
      const [r1, r2] = await Promise.allSettled([
        app.request({ url: '/mall/member-day/current' }),
        app.request({ url: '/mall/member-day/history' })
      ]);
      if (r1.status === 'fulfilled' && r1.value && r1.value.code === 200) {
        this.setData({ currentGift: r1.value.data || {} });
      }
      if (r2.status === 'fulfilled' && r2.value && r2.value.code === 200) {
        this.setData({ historyList: r2.value.data || [] });
      }
    } catch (e) {}
    finally { this.setData({ loading: false }); }
  },
  async receiveGift() {
    if (this.data.currentGift.received) return;
    try {
      const res = await app.request({ url: '/mall/member-day/receive', method: 'POST', data: { giftId: this.data.currentGift.id } });
      if (res && res.code === 200) {
        wx.showToast({ title: '领取成功', icon: 'success' });
        this.setData({ currentGift: Object.assign({}, this.data.currentGift, { received: true }) });
      } else {
        wx.showToast({ title: (res && res.message) || '领取失败', icon: 'none' });
      }
    } catch (e) { wx.showToast({ title: '操作失败', icon: 'none' }); }
  }
});

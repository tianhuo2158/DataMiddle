const app = getApp();
Page({
  data: { cardInfo: {}, loading: false },
  onLoad() { this.loadCardInfo(); },
  onShow() { this.loadCardInfo(); },
  async loadCardInfo() {
    this.setData({ loading: true });
    try {
      const res = await app.request({ url: '/mall/e-card/my-card' });
      if (res && res.code === 200 && res.data) {
        const d = res.data;
        // 脱敏卡号：前4位+****+后4位
        if (d.cardNo) {
          d.cardNoMasked = d.cardNo.slice(0, 4) + ' **** **** ' + d.cardNo.slice(-4);
        }
        this.setData({ cardInfo: d });
      }
    } catch (e) {
      this.setData({ cardInfo: {} });
    } finally {
      this.setData({ loading: false });
    }
  },
  goRecharge() {
    wx.navigateTo({ url: '/pages/member/balance' });
  },
  goConsumption() {
    wx.navigateTo({ url: '/pages/member/points-log' });
  }
});

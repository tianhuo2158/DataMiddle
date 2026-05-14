const app = getApp();
Page({
  data: { cardNo: '', cardPwd: '', cardList: [], loading: false },
  onLoad() { this.loadMyCards(); },
  onCardNoInput(e) { this.setData({ cardNo: e.detail.value }); },
  onCardPwdInput(e) { this.setData({ cardPwd: e.detail.value }); },
  async loadMyCards() {
    this.setData({ loading: true });
    try {
      const res = await app.request({ url: '/mall/gift-card/my-list', method: 'GET' });
      if (res && res.code === 200) this.setData({ cardList: res.data || [] });
    } catch (e) { this.setData({ cardList: [] }); }
    finally { this.setData({ loading: false }); }
  },
  async redeemCard() {
    const { cardNo, cardPwd } = this.data;
    if (!cardNo.trim()) { wx.showToast({ title: '请输入礼品卡号', icon: 'none' }); return; }
    if (!cardPwd.trim()) { wx.showToast({ title: '请输入兑换密码', icon: 'none' }); return; }
    try {
      const res = await app.request({ url: '/mall/gift-card/redeem', method: 'POST', data: { cardNo, cardPwd } });
      if (res && res.code === 200) {
        wx.showToast({ title: '兑换成功', icon: 'success' });
        this.setData({ cardNo: '', cardPwd: '' });
        this.loadMyCards();
      } else {
        wx.showToast({ title: (res && res.message) || '兑换失败', icon: 'none' });
      }
    } catch (e) { wx.showToast({ title: '兑换失败，请重试', icon: 'none' }); }
  }
});

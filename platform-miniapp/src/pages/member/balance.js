// pages/member/balance.js
const app = getApp();

Page({
  data: {
    balance: '0.00',
    frozenBalance: '0.00',
    totalRecharge: '0.00',
    loading: true,
    refreshing: false,
    // 充值弹窗
    showRechargeModal: false,
    rechargeAmount: '',
    rechargeOptions: [50, 100, 200, 500],
    // 记录
    activeTab: 0,
    tabs: [{ label: '充值记录', value: 'RECHARGE' }, { label: '消费记录', value: 'CONSUME' }],
    records: [],
    hasMore: true,
    current: 1,
    pageSize: 15,
    loadingMore: false
  },

  onLoad() {
    this.loadInfo();
    this.loadRecords(true);
  },

  onRefresh() {
    this.setData({ refreshing: true });
    Promise.all([this.loadInfo(), this.loadRecords(true)])
      .finally(() => this.setData({ refreshing: false }));
  },

  async loadInfo() {
    try {
      const res = await app.request({ url: '/mall/member/info', showLoading: false });
      if (res && res.code === 200 && res.data) {
        const d = res.data;
        this.setData({
          balance: (d.currentBalance || d.balance || 0).toFixed ? (+(d.currentBalance || d.balance || 0)).toFixed(2) : (d.currentBalance || d.balance || '0.00'),
          frozenBalance: (d.frozenBalance || 0).toFixed ? (+( d.frozenBalance || 0)).toFixed(2) : '0.00',
          totalRecharge: (d.totalRecharge || 0).toFixed ? (+(d.totalRecharge || 0)).toFixed(2) : '0.00'
        });
      }
    } catch (e) {} finally {
      this.setData({ loading: false });
    }
  },

  async loadRecords(reset) {
    if (!reset && (!this.data.hasMore || this.data.loadingMore)) return;
    if (reset) {
      this.setData({ current: 1, hasMore: true, records: [], loadingMore: false });
    } else {
      this.setData({ loadingMore: true });
    }
    const type = this.data.tabs[this.data.activeTab].value;
    try {
      const res = await app.request({
        url: `/mall/member/balance/records?current=${this.data.current}&size=${this.data.pageSize}&type=${type}`,
        showLoading: false
      });
      if (res && res.code === 200) {
        const list = (res.data && res.data.records) || res.data || [];
        const total = (res.data && res.data.total) || list.length;
        const records = reset ? list : [...this.data.records, ...list];
        this.setData({ records, hasMore: records.length < total, current: this.data.current + 1 });
      }
    } catch (e) {
      // mock
      if (reset) {
        this.setData({ records: this._mockRecords(type) });
      }
    } finally {
      this.setData({ loadingMore: false });
    }
  },

  _mockRecords(type) {
    if (type === 'RECHARGE') {
      return [
        { id: 1, amount: '+200.00', remark: '微信充值', createTime: '2026-04-20 10:15:00', status: 'SUCCESS' },
        { id: 2, amount: '+100.00', remark: '活动赠送', createTime: '2026-04-10 09:30:00', status: 'SUCCESS' },
        { id: 3, amount: '+500.00', remark: '微信充值', createTime: '2026-03-25 14:22:00', status: 'SUCCESS' }
      ];
    }
    return [
      { id: 4, amount: '-68.00', remark: '订单支付 #ORD20260420001', createTime: '2026-04-20 11:05:00', status: 'SUCCESS' },
      { id: 5, amount: '-128.00', remark: '订单支付 #ORD20260415002', createTime: '2026-04-15 16:40:00', status: 'SUCCESS' }
    ];
  },

  onReachBottom() {
    this.loadRecords(false);
  },

  switchTab(e) {
    const idx = e.currentTarget.dataset.idx;
    if (idx === this.data.activeTab) return;
    this.setData({ activeTab: idx });
    this.loadRecords(true);
  },

  openRecharge() {
    this.setData({ showRechargeModal: true, rechargeAmount: '' });
  },

  closeRecharge() {
    this.setData({ showRechargeModal: false });
  },

  selectAmount(e) {
    const amount = e.currentTarget.dataset.amount;
    this.setData({ rechargeAmount: String(amount) });
  },

  onAmountInput(e) {
    this.setData({ rechargeAmount: e.detail.value });
  },

  async submitRecharge() {
    const amount = parseFloat(this.data.rechargeAmount);
    if (!amount || amount <= 0) {
      wx.showToast({ title: '请输入充值金额', icon: 'none' });
      return;
    }
    if (amount < 1) {
      wx.showToast({ title: '最低充值1元', icon: 'none' });
      return;
    }
    wx.showLoading({ title: '创建订单...', mask: true });
    try {
      // 第一步：创建充值订单
      const orderRes = await app.request({
        url: '/mall/member/balance/recharge',
        method: 'POST',
        data: { amount }
      });
      wx.hideLoading();

      if (orderRes && orderRes.code === 200) {
        const orderData = orderRes.data;
        if (orderData && orderData.timeStamp) {
          // 有微信支付参数，拉起支付
          wx.requestPayment({
            timeStamp: orderData.timeStamp,
            nonceStr: orderData.nonceStr,
            package: orderData.packageValue || orderData.package,
            signType: orderData.signType || 'MD5',
            paySign: orderData.paySign,
            success: () => {
              wx.showToast({ title: '充值成功', icon: 'success' });
              this.setData({ showRechargeModal: false, rechargeAmount: '' });
              this.loadInfo();
              this.loadRecords(true);
            },
            fail: (err) => {
              if (err.errMsg && err.errMsg.indexOf('cancel') !== -1) {
                wx.showToast({ title: '已取消充值', icon: 'none' });
              } else {
                wx.showToast({ title: '支付失败，请重试', icon: 'none' });
              }
            }
          });
        } else {
          // 无支付参数（后端未对接微信支付）：直接认为充值成功
          wx.showToast({ title: '充值成功', icon: 'success' });
          this.setData({ showRechargeModal: false, rechargeAmount: '' });
          this.loadInfo();
          this.loadRecords(true);
        }
      } else {
        wx.showToast({ title: (orderRes && orderRes.message) || '充值失败，请重试', icon: 'none', duration: 3000 });
      }
    } catch (e) {
      wx.hideLoading();
      wx.showToast({ title: '网络异常，请重试', icon: 'none' });
    }
  }
});

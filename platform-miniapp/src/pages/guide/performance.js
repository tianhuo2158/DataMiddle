const app = getApp();

Page({
  data: {
    staffId: null,
    staffName: '',
    storeName: '',
    // 汇总数据
    totalOrders: 0,
    totalAmount: '0.00',
    todayOrders: 0,
    todayAmount: '0.00',
    weekOrders: 0,
    weekAmount: '0.00',
    monthOrders: 0,
    monthAmount: '0.00',
    // 趋势选项：month / week
    trendTab: 'month',
    // 趋势图数据（预处理）
    trendBars: [],        // [{label, amount, amountStr, barH, orders}]
    trendMaxAmount: 0,
    // 商品排行
    productRank: [],      // [{productName, saleCount, saleAmountStr, rank}]
    // 近期订单
    recentOrders: [],     // [{orderNo, orderAmountStr, createTimeStr, statusText, statusClass}]
    loading: true
  },

  onLoad(options) {
    const guideInfo = wx.getStorageSync('guideInfo') || {};
    const staffId = options.staffId || guideInfo.staffId;
    if (!staffId) {
      wx.showToast({ title: '身份信息缺失', icon: 'none' });
      wx.navigateBack();
      return;
    }
    this.setData({
      staffId: staffId,
      staffName: guideInfo.staffName || '',
      storeName: guideInfo.storeName || ''
    });
    this.loadPerformance();
  },

  async loadPerformance() {
    this.setData({ loading: true });
    try {
      const res = await app.request({
        url: '/mall/guide-staff/performance/' + this.data.staffId
      });
      if (res && res.code === 200) {
        const d = res.data || {};
        const toAmt = v => parseFloat(v || 0).toFixed(2);
        this.setData({
          totalOrders: d.totalOrders || 0,
          totalAmount: toAmt(d.totalAmount),
          todayOrders: d.todayOrders || 0,
          todayAmount: toAmt(d.todayAmount),
          weekOrders: d.weekOrders || 0,
          weekAmount: toAmt(d.weekAmount),
          monthOrders: d.monthOrders || 0,
          monthAmount: toAmt(d.monthAmount),
          staffName: d.staffName || this.data.staffName,
          storeName: d.storeName || this.data.storeName
        });
        this._rawMonthly = d.monthlyTrend || [];
        this._rawWeekly = d.weeklyTrend || [];
        this._processTrend(this.data.trendTab);
        this._processProductRank(d.productRank || []);
        this._processRecentOrders(d.recentOrders || []);
      }
    } catch (e) {
      wx.showToast({ title: '加载失败', icon: 'none' });
    }
    this.setData({ loading: false });
  },

  _processTrend(tab) {
    const raw = tab === 'month' ? (this._rawMonthly || []) : (this._rawWeekly || []);
    if (!raw.length) {
      this.setData({ trendBars: [], trendMaxAmount: 0 });
      return;
    }
    const amounts = raw.map(r => parseFloat(r.amount || 0));
    const maxAmt = Math.max(...amounts, 1);
    const bars = raw.map((r, i) => {
      const amt = parseFloat(r.amount || 0);
      const h = Math.round((amt / maxAmt) * 160); // 最高160rpx
      let label = '';
      if (tab === 'month') {
        label = (r.month || '').substring(5); // 取MM部分
      } else {
        const ws = r.weekStart || '';
        label = ws ? ws.substring(5, 10).replace('-', '/') : (i + 1) + 'W';
      }
      return {
        label: label,
        amount: amt,
        amountStr: amt.toFixed(0),
        barH: h < 4 ? 4 : h,
        orders: r.orders || 0,
        isLast: i === raw.length - 1
      };
    });
    this.setData({ trendBars: bars, trendMaxAmount: maxAmt });
  },

  _processProductRank(list) {
    const ranks = list.map((r, i) => ({
      rank: i + 1,
      productName: r.productName || r.productCode || '-',
      saleCount: r.saleCount || 0,
      saleAmountStr: parseFloat(r.saleAmount || 0).toFixed(2),
      isTop3: i < 3
    }));
    this.setData({ productRank: ranks });
  },

  _processRecentOrders(list) {
    const STATUS_MAP = {
      'PENDING': { text: '待付款', cls: 'st-pending' },
      'PAID': { text: '已付款', cls: 'st-paid' },
      'SHIPPED': { text: '已发货', cls: 'st-shipped' },
      'COMPLETED': { text: '已完成', cls: 'st-done' },
      'CANCELLED': { text: '已取消', cls: 'st-cancel' }
    };
    const orders = list.map(o => {
      const s = STATUS_MAP[o.status] || { text: o.status || '-', cls: '' };
      return {
        orderNo: o.orderNo || '-',
        orderAmountStr: parseFloat(o.orderAmount || 0).toFixed(2),
        createTimeStr: (o.createTime || '').substring(0, 16),
        statusText: s.text,
        statusClass: s.cls
      };
    });
    this.setData({ recentOrders: orders });
  },

  switchTrendTab(e) {
    const tab = e.currentTarget.dataset.tab;
    if (tab === this.data.trendTab) return;
    this.setData({ trendTab: tab });
    this._processTrend(tab);
  },

  onPullDownRefresh() {
    this.loadPerformance().then(() => {
      wx.stopPullDownRefresh();
    });
  }
});

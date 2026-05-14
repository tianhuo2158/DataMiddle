// pages/member/points-log.js
const app = getApp();

Page({
  data: {
    list: [],
    loading: true,
    loadingMore: false,
    hasMore: true,
    pageNum: 1,
    pageSize: 20,
    availablePoints: 0,
    totalPoints: 0,
    activeType: '',  // '' = 全部, 'EARN' = 收入, 'SPEND' = 支出
    typeTabs: [
      { label: '全部', value: '' },
      { label: '获得', value: 'EARN' },
      { label: '消费', value: 'SPEND' }
    ],
    typeTagMap: {
      ORDER: '消费返积分',
      SIGN: '每日签到',
      ACTIVITY: '活动奖励',
      TRANSFER_IN: '转入',
      EXCHANGE: '积分兑换',
      REFUND: '退款返还',
      EXPIRED: '积分过期',
      TRANSFER_OUT: '转出',
      DEDUCT: '积分抵扣',
      ADMIN: '管理员调整'
    }
  },

  onLoad() {
    wx.setNavigationBarTitle({ title: '积分明细' });
    this.loadPoints();
    this.loadList(true);
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loadingMore) {
      this.loadList(false);
    }
  },

  onPullDownRefresh() {
    this.loadList(true).then(() => wx.stopPullDownRefresh());
  },

  async loadPoints() {
    try {
      const res = await app.request({ url: '/mall/member/info' });
      if (res && res.code === 200 && res.data) {
        this.setData({
          availablePoints: res.data.availablePoints || 0,
          totalPoints: res.data.totalPoints || 0
        });
      }
    } catch (e) {}
  },

  async loadList(reset = false) {
    if (reset) {
      this.setData({ list: [], pageNum: 1, hasMore: true, loading: true });
    } else {
      if (!this.data.hasMore) return;
      this.setData({ loadingMore: true });
    }
    try {
      const pageNum = reset ? 1 : this.data.pageNum;
      let url = '/mall/member/points-log?pageNum=' + pageNum + '&pageSize=' + this.data.pageSize;
      if (this.data.activeType) url += '&changeType=' + this.data.activeType;
      const res = await app.request({ url });
      if (res && res.code === 200) {
        const records = (res.data && res.data.records) || res.data || [];
        const total = (res.data && res.data.total) || records.length;
        const formatted = records.map(r => this._format(r));
        const newList = reset ? formatted : this.data.list.concat(formatted);
        const hasMore = newList.length < total;
        this.setData({ list: newList, pageNum: pageNum + 1, hasMore });
        return;
      }
    } catch (e) {}
    // mock数据降级
    if (reset) {
      const mock = this._mockData();
      this.setData({ list: mock, hasMore: false, loading: false, loadingMore: false });
    } else {
      this.setData({ hasMore: false });
    }
    if (reset) return;
    this.setData({ loading: false, loadingMore: false });
  },

  _format(r) {
    const isEarn = r.changePoints > 0;
    return {
      ...r,
      pointsStr: (isEarn ? '+' : '') + r.changePoints,
      isEarn,
      typeLabel: this.data.typeTagMap[r.changeType] || r.changeType || '积分变动',
      dateStr: (r.createTime || '').slice(0, 10)
    };
  },

  _mockData() {
    const now = new Date();
    const fmt = (d) => d.toISOString().slice(0, 10);
    const day = (n) => { const d = new Date(now); d.setDate(d.getDate() - n); return fmt(d); };
    return [
      { id: 1, changeType: 'ORDER', changePoints: 128, beforePoints: 872, afterPoints: 1000, remark: '订单NO.20260420001 消费返积分', createTime: day(0), pointsStr: '+128', isEarn: true, typeLabel: '消费返积分', dateStr: day(0) },
      { id: 2, changeType: 'SIGN', changePoints: 10, beforePoints: 862, afterPoints: 872, remark: '每日签到', createTime: day(1), pointsStr: '+10', isEarn: true, typeLabel: '每日签到', dateStr: day(1) },
      { id: 3, changeType: 'DEDUCT', changePoints: -200, beforePoints: 1062, afterPoints: 862, remark: '积分抵扣 订单NO.20260419002', createTime: day(2), pointsStr: '-200', isEarn: false, typeLabel: '积分抵扣', dateStr: day(2) },
      { id: 4, changeType: 'ACTIVITY', changePoints: 500, beforePoints: 562, afterPoints: 1062, remark: '参与春季活动奖励', createTime: day(5), pointsStr: '+500', isEarn: true, typeLabel: '活动奖励', dateStr: day(5) },
      { id: 5, changeType: 'SIGN', changePoints: 10, beforePoints: 552, afterPoints: 562, remark: '每日签到', createTime: day(6), pointsStr: '+10', isEarn: true, typeLabel: '每日签到', dateStr: day(6) },
      { id: 6, changeType: 'EXCHANGE', changePoints: -300, beforePoints: 852, afterPoints: 552, remark: '兑换商品: 羊肉礼盒', createTime: day(8), pointsStr: '-300', isEarn: false, typeLabel: '积分兑换', dateStr: day(8) },
      { id: 7, changeType: 'TRANSFER_OUT', changePoints: -100, beforePoints: 952, afterPoints: 852, remark: '转积分给13888888888', createTime: day(10), pointsStr: '-100', isEarn: false, typeLabel: '转出', dateStr: day(10) },
      { id: 8, changeType: 'ORDER', changePoints: 256, beforePoints: 696, afterPoints: 952, remark: '订单NO.20260410001 消费返积分', createTime: day(12), pointsStr: '+256', isEarn: true, typeLabel: '消费返积分', dateStr: day(12) },
      { id: 9, changeType: 'REFUND', changePoints: 50, beforePoints: 646, afterPoints: 696, remark: '退款返还积分', createTime: day(15), pointsStr: '+50', isEarn: true, typeLabel: '退款返还', dateStr: day(15) },
      { id: 10, changeType: 'TRANSFER_IN', changePoints: 100, beforePoints: 546, afterPoints: 646, remark: '收到积分转让', createTime: day(20), pointsStr: '+100', isEarn: true, typeLabel: '转入', dateStr: day(20) }
    ];
  },

  switchType(e) {
    const val = e.currentTarget.dataset.val;
    if (val === this.data.activeType) return;
    this.setData({ activeType: val });
    this.loadList(true);
  }
});

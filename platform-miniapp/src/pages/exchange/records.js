// pages/exchange/records.js
const app = getApp();

Page({
  data: {
    records: [],
    activeStatus: -1,
    loading: true,
    loadingMore: false,
    refreshing: false,
    hasMore: true,
    pageNum: 1,
    pageSize: 10,
    tabs: [
      { label: '全部', value: -1 },
      { label: '待发货', value: 0 },
      { label: '已完成', value: 1 },
      { label: '已取消', value: 2 }
    ],
    statusMap: {
      0: '待发货', 1: '已完成', 2: '已取消',
      PENDING: '待发货', DELIVERED: '已完成', CANCELLED: '已取消'
    }
  },

  onLoad() {
    this.loadRecords(true);
  },

  onRefresh() {
    this.setData({ refreshing: true });
    this.loadRecords(true).then(() => this.setData({ refreshing: false }));
  },

  switchTab(e) {
    this.setData({ activeStatus: e.currentTarget.dataset.value });
    this.loadRecords(true);
  },

  async loadRecords(reset = false) {
    if (reset) {
      this.setData({ pageNum: 1, hasMore: true, records: [], loading: true });
    } else {
      if (!this.data.hasMore || this.data.loadingMore) return;
      this.setData({ loadingMore: true });
    }
    try {
      let url = `/mall/points/exchange/my?current=${this.data.pageNum}&size=${this.data.pageSize}`;
      if (this.data.activeStatus >= 0) url += '&status=' + this.data.activeStatus;
      const res = await app.request({ url });
      if (res && res.code === 200) {
        const records = (res.data && res.data.records) || res.data || [];
        const total = (res.data && res.data.total) || records.length;
        const list = reset ? records : [...this.data.records, ...records];
        this.setData({ records: list, pageNum: this.data.pageNum + 1, hasMore: list.length < total });
      }
    } catch (e) {} finally {
      this.setData({ loading: false, loadingMore: false });
    }
  },

  loadMore() {
    this.loadRecords(false);
  },

  goExchange() {
    wx.navigateBack();
  }
});

// pages/aftersale/list.js
const app = getApp();

Page({
  data: {
    records: [],
    activeStatus: '',
    loading: true,
    loadingMore: false,
    refreshing: false,
    hasMore: true,
    current: 1,
    pageSize: 10,
    tabs: [
      { label: '全部', value: '' },
      { label: '待审核', value: 0 },
      { label: '已通过', value: 1 },
      { label: '处理中', value: 3 },
      { label: '已完成', value: 4 },
      { label: '已拒绝', value: 2 }
    ],
    typeMap: { RETURN: '退货退款', REFUND: '仅退款', EXCHANGE: '换货' },
    statusMap: {
      PENDING: '待处理', APPROVED: '已批准', PROCESSING: '处理中',
      COMPLETED: '已完成', REJECTED: '已拒绝', CANCELLED: '已撤销'
    }
  },

  onLoad() {
    this.loadRecords(true);
  },

  onShow() {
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
      this.setData({ current: 1, hasMore: true, records: [], loading: true });
    } else {
      if (!this.data.hasMore || this.data.loadingMore) return;
      this.setData({ loadingMore: true });
    }
    try {
      const userId = wx.getStorageSync('userId') || '';
      let url = '/mall/after-sale/page?current=' + this.data.current + '&size=' + this.data.pageSize + '&userId=' + userId;
      if (this.data.activeStatus !== '') url += '&serviceStatus=' + this.data.activeStatus;
      const res = await app.request({ url });
      if (res && res.code === 200) {
        const records = (res.data && res.data.records) || res.data || [];
        const total = (res.data && res.data.total) || records.length;
        const list = reset ? records : [...this.data.records, ...records];
        this.setData({ records: list, current: this.data.current + 1, hasMore: list.length < total });
      }
    } catch (e) {} finally {
      this.setData({ loading: false, loadingMore: false });
    }
  },

  loadMore() {
    this.loadRecords(false);
  },

  cancelApply(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '撤销申请',
      content: '确定撤销该售后申请吗？',
      success: async (r) => {
        if (!r.confirm) return;
        wx.showLoading({ title: '处理中...' });
        try {
          const res = await app.request({ url: '/mall/after-sale/cancel/' + id + '?userId=' + (wx.getStorageSync('userId') || ''), method: 'PUT' });
          if (res && res.code === 200) {
            wx.showToast({ title: '已撤销', icon: 'success' });
            this.loadRecords(true);
          } else {
            wx.showToast({ title: (res && res.message) || '操作失败', icon: 'none' });
          }
        } catch (err) {
          wx.showToast({ title: '操作失败', icon: 'none' });
        } finally {
          wx.hideLoading();
        }
      }
    });
  },

  goOrders() {
    wx.navigateTo({ url: '/pages/order/list' });
  },

  goDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: '/pages/aftersale/detail?id=' + id });
  }
});

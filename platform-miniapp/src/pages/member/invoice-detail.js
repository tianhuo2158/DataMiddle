// pages/member/invoice-detail.js
const app = getApp();

Page({
  data: {
    recordId: '',
    record: null,
    loading: true,
    activeTab: 0,
    tabs: [
      { label: '发票详情' },
      { label: '抵税金额' },
      { label: '开发发票' }
    ],
    // 换开/人工弹窗
    showChangeModal: false,
    changeType: 'REISSUE',  // REISSUE | MANUAL
    changeReason: '',
    submittingChange: false
  },

  onLoad(options) {
    this.setData({ recordId: options.id || '' });
    if (options.record) {
      try {
        const rec = JSON.parse(decodeURIComponent(options.record));
        this.setData({ record: rec, loading: false });
      } catch (e) {
        this.loadRecord();
      }
    } else {
      this.loadRecord();
    }
  },

  async loadRecord() {
    this.setData({ loading: true });
    try {
      const res = await app.request({ url: '/mall/invoice/record/' + this.data.recordId });
      if (res && res.code === 200 && res.data) {
        this.setData({ record: res.data, loading: false });
        return;
      }
    } catch (e) {}
    // mock
    this.setData({
      record: {
        id: this.data.recordId || '1',
        invoiceNo: 'INV2025100001',
        invoiceType: '增值税普通发票',
        titleName: '北京某公司有限公司',
        titleType: 1,
        taxNo: '91110108MA01XXX',
        amount: '1998.00',
        taxAmount: '176.46',
        status: 'ISSUED',
        createTime: '2025-09-23 13:12:19',
        orderNo: 'ORD2025092300001',
        items: [
          { name: '乳燕羊·全羊', quantity: 1, unit: '件', price: '999.00', amount: '999.00' },
          { name: '乳燕羊·半羊', quantity: 1, unit: '件', price: '999.00', amount: '999.00' }
        ]
      },
      loading: false
    });
  },

  switchTab(e) {
    this.setData({ activeTab: e.currentTarget.dataset.idx });
  },

  downloadInvoice() {
    wx.showLoading({ title: '生成图片...' });
    setTimeout(() => {
      wx.hideLoading();
      wx.showToast({ title: '暂不支持下载，请联系客服', icon: 'none' });
    }, 1000);
  },

  openReissue() {
    this.setData({ showChangeModal: true, changeType: 'REISSUE', changeReason: '' });
  },

  openManual() {
    this.setData({ showChangeModal: true, changeType: 'MANUAL', changeReason: '' });
  },

  closeChangeModal() {
    this.setData({ showChangeModal: false });
  },

  onChangeReasonInput(e) {
    this.setData({ changeReason: e.detail.value });
  },

  async submitChangeRequest() {
    if (!this.data.changeReason.trim()) {
      wx.showToast({ title: '请填写原因说明', icon: 'none' }); return;
    }
    if (this.data.submittingChange) return;
    this.setData({ submittingChange: true });
    wx.showLoading({ title: '提交中...' });
    try {
      const res = await app.request({
        url: '/mall/invoice/change-request',
        method: 'POST',
        data: {
          recordId: this.data.record.id,
          changeType: this.data.changeType,
          reason: this.data.changeReason
        }
      });
      wx.hideLoading();
      if (res && res.code === 200) {
        wx.showToast({ title: '申请已提交', icon: 'success' });
        this.setData({ showChangeModal: false });
      } else {
        wx.showToast({ title: (res && res.message) || '提交失败', icon: 'none' });
      }
    } catch (e) {
      wx.hideLoading();
      wx.showToast({ title: '申请已提交（演示）', icon: 'success' });
      this.setData({ showChangeModal: false });
    } finally {
      this.setData({ submittingChange: false });
    }
  }
});

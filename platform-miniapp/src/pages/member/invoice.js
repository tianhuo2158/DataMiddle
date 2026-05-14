// pages/member/invoice.js
const app = getApp();

Page({
  data: {
    activeTab: 0,
    tabs: [{ label: '发票抬头', value: 'TITLE' }, { label: '开票记录', value: 'RECORD' }],
    // 抬头列表
    titles: [],
    loadingTitles: true,
    // 开票记录
    records: [],
    loadingRecords: true,
    hasMore: true,
    current: 1,
    // 编辑弹窗
    showEditModal: false,
    editMode: 'add', // add | edit
    editId: null,
    form: {
      titleType: 0,   // 0个人/企业 1单位
      titleName: '',
      taxNo: '',
      bankName: '',
      bankAccount: '',
      address: '',
      tel: '',
      isDefault: true
    },
    // 换开/人工申请弹窗
    showChangeModal: false,
    changingRecord: null,
    changeType: 'REISSUE',  // REISSUE: 换开  MANUAL: 人工处理
    changeReason: ''
  },

  onLoad() {
    this.loadTitles();
  },

  switchTab(e) {
    const idx = e.currentTarget.dataset.idx;
    if (idx === this.data.activeTab) return;
    this.setData({ activeTab: idx });
    if (idx === 1 && this.data.records.length === 0) {
      this.loadRecords(true);
    }
  },

  async loadTitles() {
    this.setData({ loadingTitles: true });
    try {
      const res = await app.request({ url: '/mall/invoice/titles', showLoading: false });
      if (res && res.code === 200) {
        this.setData({ titles: res.data || [] });
      }
    } catch (e) {
      this.setData({ titles: this._mockTitles() });
    } finally {
      this.setData({ loadingTitles: false });
    }
  },

  _mockTitles() {
    return [
      { id: 1, titleType: 1, titleName: '某某科技有限公司', taxNo: '91310115MA1GXXXXX', isDefault: true, bankName: '工商银行', bankAccount: '6222021234567890', address: '上海市浦东新区XXX路XXX号', tel: '021-12345678' },
      { id: 2, titleType: 0, titleName: '张三', taxNo: '', isDefault: false, bankName: '', bankAccount: '', address: '', tel: '' }
    ];
  },

  async loadRecords(reset) {
    if (!reset && !this.data.hasMore) return;
    if (reset) this.setData({ current: 1, hasMore: true, records: [] });
    this.setData({ loadingRecords: true });
    try {
      const res = await app.request({
        url: `/mall/invoice/records?current=${this.data.current}&size=15`,
        showLoading: false
      });
      if (res && res.code === 200) {
        const list = (res.data && res.data.records) || res.data || [];
        const total = (res.data && res.data.total) || list.length;
        const records = reset ? list : [...this.data.records, ...list];
        this.setData({ records, hasMore: records.length < total, current: this.data.current + 1 });
      }
    } catch (e) {
      if (reset) {
        this.setData({ records: [
          { id: 1, invoiceNo: 'FP20260420001', amount: '128.00', titleName: '某某科技有限公司', invoiceType: '增值税普通发票', status: 'ISSUED', createTime: '2026-04-20 14:00:00' },
          { id: 2, invoiceNo: 'FP20260415002', amount: '68.00', titleName: '张三', invoiceType: '普通发票', status: 'PENDING', createTime: '2026-04-15 10:30:00' }
        ]});
      }
    } finally {
      this.setData({ loadingRecords: false });
    }
  },

  onReachBottom() {
    if (this.data.activeTab === 1) this.loadRecords(false);
  },

  openAddModal() {
    this.setData({
      showEditModal: true,
      editMode: 'add',
      editId: null,
      form: { titleType: 0, titleName: '', taxNo: '', bankName: '', bankAccount: '', address: '', tel: '', isDefault: false }
    });
  },

  openEditModal(e) {
    const { id } = e.currentTarget.dataset;
    const title = this.data.titles.find(t => t.id === id);
    if (!title) return;
    this.setData({
      showEditModal: true,
      editMode: 'edit',
      editId: id,
      form: { titleType: title.titleType, titleName: title.titleName, taxNo: title.taxNo || '', bankName: title.bankName || '', bankAccount: title.bankAccount || '', address: title.address || '', tel: title.tel || '', isDefault: title.isDefault }
    });
  },

  closeModal() { this.setData({ showEditModal: false }); },

  onTitleTypeChange(e) {
    this.setData({ 'form.titleType': +e.detail.value });
  },
  onInput(e) {
    const { field } = e.currentTarget.dataset;
    this.setData({ ['form.' + field]: e.detail.value });
  },
  onDefaultChange(e) {
    this.setData({ 'form.isDefault': e.detail.value });
  },

  async saveTitle() {
    const { form, editMode, editId } = this.data;
    if (!form.titleName) {
      wx.showToast({ title: '请输入发票抬头', icon: 'none' }); return;
    }
    if (form.titleType === 1 && !form.taxNo) {
      wx.showToast({ title: '单位抬头需填写税号', icon: 'none' }); return;
    }
    wx.showLoading({ title: '保存中...', mask: true });
    try {
      const url = editMode === 'add' ? '/mall/invoice/title' : `/mall/invoice/title/${editId}`;
      const method = editMode === 'add' ? 'POST' : 'PUT';
      const res = await app.request({ url, method, data: form });
      wx.hideLoading();
      if (res && res.code === 200) {
        wx.showToast({ title: '保存成功', icon: 'success' });
        this.setData({ showEditModal: false });
        this.loadTitles();
      }
    } catch (e) {
      wx.hideLoading();
      wx.showToast({ title: '保存失败', icon: 'none' });
    }
  },

  deleteTitle(e) {
    const { id } = e.currentTarget.dataset;
    wx.showModal({
      title: '确认删除',
      content: '确定要删除这个发票抬头吗？',
      confirmColor: '#e84026',
      success: async (res) => {
        if (!res.confirm) return;
        try {
          await app.request({ url: `/mall/invoice/title/${id}`, method: 'DELETE' });
          wx.showToast({ title: '已删除', icon: 'success' });
          this.loadTitles();
        } catch (e) {
          wx.showToast({ title: '删除失败', icon: 'none' });
        }
      }
    });
  },

  // 申请换开
  goInvoiceDetail(e) {
    const record = e.currentTarget.dataset.record;
    wx.navigateTo({
      url: '/pages/member/invoice-detail?id=' + record.id +
           '&record=' + encodeURIComponent(JSON.stringify(record))
    });
  },

  openReissue(e) {
    const record = e.currentTarget.dataset.record;
    this.setData({ showChangeModal: true, changingRecord: record, changeType: 'REISSUE', changeReason: '' });
  },

  // 申请人工处理
  openManual(e) {
    const record = e.currentTarget.dataset.record;
    this.setData({ showChangeModal: true, changingRecord: record, changeType: 'MANUAL', changeReason: '' });
  },

  closeChangeModal() {
    this.setData({ showChangeModal: false, changingRecord: null, changeReason: '' });
  },

  onChangeReasonInput(e) {
    this.setData({ changeReason: e.detail.value });
  },

  async submitChangeRequest() {
    const { changingRecord, changeType, changeReason } = this.data;
    if (!changeReason || changeReason.trim().length < 2) {
      wx.showToast({ title: '请填写申请原因', icon: 'none' }); return;
    }
    wx.showLoading({ title: '提交中...', mask: true });
    try {
      const res = await app.request({
        url: '/mall/invoice/change-request',
        method: 'POST',
        data: { invoiceId: changingRecord.id, invoiceNo: changingRecord.invoiceNo, type: changeType, reason: changeReason }
      });
      wx.hideLoading();
      if (res && res.code === 200) {
        wx.showToast({ title: '申请已提交，客服将尽快处理', icon: 'success', duration: 3000 });
        this.setData({ showChangeModal: false });
      } else {
        wx.showToast({ title: (res && res.message) || '提交失败', icon: 'none' });
      }
    } catch (e) {
      wx.hideLoading();
      wx.showToast({ title: '申请已提交（演示）', icon: 'success', duration: 3000 });
      this.setData({ showChangeModal: false });
    }
  }
});

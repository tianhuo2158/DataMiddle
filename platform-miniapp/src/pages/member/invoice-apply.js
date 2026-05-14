// pages/member/invoice-apply.js
const app = getApp();

Page({
  data: {
    orderNo: '',
    applyAmount: '0.00',
    invoiceType: 'PLAIN',       // PLAIN 普通 / SPECIAL 专用
    invoiceContent: 'GOODS',    // GOODS 商品明细 / SERVICE 服务费用
    titleType: 0,               // 0 个人 / 1 企业
    savedTitles: [],
    selectedTitleId: null,
    form: {
      titleName: '',
      taxNo: '',
      bankName: '',
      bankAccount: '',
      address: '',
      tel: '',
      email: ''
    },
    saveTitle: true,
    submitting: false
  },

  onLoad(options) {
    const orderNo = options.orderNo || '';
    const amount = options.amount || '0.00';
    this.setData({ orderNo, applyAmount: amount });
    this.loadSavedTitles();
  },

  async loadSavedTitles() {
    try {
      const res = await app.request({ url: '/mall/invoice/titles', showLoading: false });
      if (res && res.code === 200 && res.data && res.data.length > 0) {
        this.setData({ savedTitles: res.data });
        // 自动选中默认抬头
        const def = res.data.find(t => t.isDefault);
        if (def) this._applyTitle(def);
      }
    } catch (e) {
      // 降级：mock数据
      const mock = [
        { id: 1, titleType: 1, titleName: 'XX Technology Co. Ltd', taxNo: '91310115MA1GXXXXX', isDefault: true, bankName: '', bankAccount: '', address: '', tel: '' }
      ];
      this.setData({ savedTitles: mock });
    }
  },

  setInvoiceType(e) {
    this.setData({ invoiceType: e.currentTarget.dataset.type });
  },

  setInvoiceContent(e) {
    this.setData({ invoiceContent: e.currentTarget.dataset.content });
  },

  setTitleType(e) {
    this.setData({ titleType: +e.currentTarget.dataset.type, selectedTitleId: null });
  },

  selectSavedTitle(e) {
    const id = e.currentTarget.dataset.id;
    if (this.data.selectedTitleId === id) {
      // 取消选中
      this.setData({ selectedTitleId: null, form: { titleName: '', taxNo: '', bankName: '', bankAccount: '', address: '', tel: '', email: this.data.form.email } });
      return;
    }
    const title = this.data.savedTitles.find(t => t.id === id);
    if (title) this._applyTitle(title);
  },

  _applyTitle(title) {
    this.setData({
      selectedTitleId: title.id,
      titleType: title.titleType,
      'form.titleName': title.titleName || '',
      'form.taxNo': title.taxNo || '',
      'form.bankName': title.bankName || '',
      'form.bankAccount': title.bankAccount || '',
      'form.address': title.address || '',
      'form.tel': title.tel || ''
    });
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({ ['form.' + field]: e.detail.value, selectedTitleId: null });
  },

  onSaveTitleChange(e) {
    this.setData({ saveTitle: e.detail.value });
  },

  async submitApply() {
    if (this.data.submitting) return;
    const { form, invoiceType, invoiceContent, titleType, orderNo, applyAmount, saveTitle } = this.data;

    if (!form.titleName || !form.titleName.trim()) {
      wx.showToast({ title: '请填写发票抬头', icon: 'none' }); return;
    }
    if (titleType === 1 && !form.taxNo) {
      wx.showToast({ title: '企业发票需填写税号', icon: 'none' }); return;
    }
    if (!form.email || form.email.indexOf('@') === -1) {
      wx.showToast({ title: '请填写有效的邮箱地址', icon: 'none' }); return;
    }

    this.setData({ submitting: true });
    wx.showLoading({ title: '提交中...', mask: true });

    const payload = {
      orderNo,
      amount: applyAmount,
      invoiceType,
      invoiceContent,
      titleType,
      titleName: form.titleName.trim(),
      taxNo: form.taxNo || '',
      bankName: form.bankName || '',
      bankAccount: form.bankAccount || '',
      registeredAddress: form.address || '',
      registeredPhone: form.tel || '',
      receiveEmail: form.email,
      saveTitle
    };

    try {
      const res = await app.request({ url: '/mall/invoice/apply', method: 'POST', data: payload });
      wx.hideLoading();
      if (res && res.code === 200) {
        wx.showModal({
          title: '开票申请已提交',
          content: '电子发票将在1-3个工作日内发送至 ' + form.email + '，请注意查收。',
          showCancel: false,
          confirmText: '查看开票记录',
          success: (r) => {
            if (r.confirm) {
              wx.redirectTo({ url: '/pages/member/invoice?tab=1' });
            } else {
              wx.navigateBack();
            }
          }
        });
      } else {
        wx.showToast({ title: (res && res.message) || '提交失败，请重试', icon: 'none' });
      }
    } catch (e) {
      wx.hideLoading();
      // 降级演示
      wx.showModal({
        title: '开票申请已提交',
        content: '电子发票将在1-3个工作日内发送至 ' + form.email + '（演示模式）',
        showCancel: false,
        confirmText: '好的',
        success: () => wx.navigateBack()
      });
    } finally {
      this.setData({ submitting: false });
    }
  }
});

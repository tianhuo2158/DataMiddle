// pages/aftersale/apply.js
const app = getApp();

Page({
  data: {
    orderNo: '',
    orderItems: [],   // 订单商品列表（从API加载）
    selectedCount: 0,
    totalRefundAmount: '0.00',
    form: {
      orderNo: '',
      type: '',       // REFUND_ONLY | REFUND_RETURN | EXCHANGE
      reason: '',
      description: ''
    },
    typeOptions: ['仅退款', '退货退款'],
    typeValues: ['REFUND_ONLY', 'REFUND_RETURN'],
    typeIndex: 0,
    reasonOptions: [
      '商品质量问题',
      '与描述不符',
      '收到损坏商品',
      '发错商品',
      '不想要了',
      '其他原因'
    ],
    reasonIndex: -1,
    submitting: false
  },

  onLoad(options) {
    const orderNo = options.orderNo || '';
    const type = options.type || '';
    if (orderNo) {
      this.setData({
        orderNo,
        'form.orderNo': orderNo,
        'form.type': type
      });
      this.loadOrderItems(orderNo);
    }
  },

  async loadOrderItems(orderNo) {
    try {
      const res = await app.request({ url: '/mall/order/detail/' + orderNo });
      if (res && res.code === 200 && res.data) {
        const orderData = res.data.order || res.data;
        const items = res.data.items || orderData.orderItems || [];
        const enriched = items.map(item => ({
          ...item,
          selected: items.length === 1,  // 单商品默认选中
          refundAmount: (parseFloat(item.productPrice || 0) * (item.quantity || 1)).toFixed(2)
        }));
        this.setData({ orderItems: enriched });
        this.calcRefund();
      }
    } catch (e) {}
  },

  toggleItem(e) {
    const idx = e.currentTarget.dataset.idx;
    const items = this.data.orderItems;
    items[idx].selected = !items[idx].selected;
    this.setData({ orderItems: items });
    this.calcRefund();
  },

  calcRefund() {
    const items = this.data.orderItems;
    let count = 0;
    let total = 0;
    items.forEach(item => {
      if (item.selected) {
        count++;
        total += parseFloat(item.refundAmount || 0);
      }
    });
    this.setData({ selectedCount: count, totalRefundAmount: total.toFixed(2) });
  },

  onTypeChange(e) {
    const idx = Number(e.detail.value);
    this.setData({ typeIndex: idx, 'form.type': this.data.typeValues[idx] });
  },

  onReasonChange(e) {
    const idx = Number(e.detail.value);
    this.setData({ reasonIndex: idx, 'form.reason': this.data.reasonOptions[idx] });
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({ ['form.' + field]: e.detail.value });
  },

  validate() {
    const orderNo = this.data.orderNo || this.data.form.orderNo;
    if (!orderNo) { wx.showToast({ title: '请填写订单号', icon: 'none' }); return false; }
    if (this.data.reasonIndex < 0) { wx.showToast({ title: '请选择申请原因', icon: 'none' }); return false; }
    if (this.data.orderItems.length > 0 && this.data.selectedCount === 0) {
      wx.showToast({ title: '请选择退款商品', icon: 'none' }); return false;
    }
    return true;
  },

  async submit() {
    if (this.data.submitting) return;
    if (!this.validate()) return;
    this.setData({ submitting: true });
    wx.showLoading({ title: '提交中...' });
    try {
      const body = {
        orderNo: this.data.orderNo || this.data.form.orderNo,
        type: this.data.form.type || 'RETURN',
        reason: this.data.reasonOptions[this.data.reasonIndex],
        description: this.data.form.description || ''
      };
      // 如果有选中商品，传入商品ID列表和退款金额
      if (this.data.selectedCount > 0) {
        const selectedItems = this.data.orderItems.filter(i => i.selected);
        body.itemIds = selectedItems.map(i => i.id);
        body.refundAmount = parseFloat(this.data.totalRefundAmount);
      }
      const res = await app.request({ url: '/mall/after-sale/apply', method: 'POST', data: body });
      if (res && res.code === 200) {
        wx.showToast({ title: '申请已提交', icon: 'success' });
        setTimeout(() => { wx.redirectTo({ url: '/pages/aftersale/list' }); }, 1200);
      } else {
        wx.showToast({ title: (res && res.message) || '提交失败', icon: 'none' });
      }
    } catch (e) {
      wx.showToast({ title: '提交失败，请重试', icon: 'none' });
    } finally {
      wx.hideLoading();
      this.setData({ submitting: false });
    }
  }
});

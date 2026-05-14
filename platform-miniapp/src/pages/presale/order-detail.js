// pages/presale/order-detail.js
const app = getApp();

const STATUS_STEPS = {
  PENDING_DEPOSIT:   { label: '待付定金',  step: 0 },
  DEPOSIT_PAID:      { label: '定金已付',  step: 1 },
  PENDING_BALANCE:   { label: '待付尾款',  step: 2 },
  BALANCE_PAID:      { label: '尾款已付',  step: 3 },
  SHIPPING:          { label: '发货中',    step: 4 },
  COMPLETED:         { label: '已完成',    step: 5 },
  CANCELLED:         { label: '已取消',    step: -1 },
  REFUNDING:         { label: '退款中',    step: -2 },
  REFUNDED:          { label: '已退款',    step: -2 },
  DEPOSIT_REFUNDED:  { label: '定金已退',  step: -2 },
};

const STEP_LABELS = ['待付定金', '定金已付', '待付尾款', '尾款已付', '发货中', '已完成'];

Page({
  data: {
    order: null,
    loading: true,
    submitting: false,
    steps: STEP_LABELS.map((label, i) => ({ label, index: i })),
  },

  onLoad(options) {
    const id = options.id;
    if (!id) {
      wx.showToast({ title: '订单不存在', icon: 'none' });
      setTimeout(() => wx.navigateBack(), 1500);
      return;
    }
    this.orderId = id;
    this.loadOrder(id);
  },

  onShow() {
    if (this.orderId) this.loadOrder(this.orderId);
  },

  async loadOrder(id) {
    this.setData({ loading: true });
    try {
      const res = await app.request({ url: `/presale/order/${id}/detail` });
      if (res && res.code === 200 && res.data) {
        const order = this._format(res.data);
        this.setData({ order, loading: false });
        wx.setNavigationBarTitle({ title: '预售订单详情' });
      } else {
        this.setData({ loading: false });
        wx.showToast({ title: '订单不存在', icon: 'none' });
      }
    } catch (e) {
      // 后端未连通时用 mock 数据展示
      this.setData({
        order: this._mockOrder(id),
        loading: false
      });
    }
  },

  _format(o) {
    const statusInfo = STATUS_STEPS[o.status] || { label: o.status, step: 0 };
    const isCancelled = o.status === 'CANCELLED';
    const isRefunding = o.status === 'REFUNDING' || o.status === 'REFUNDED' || o.status === 'DEPOSIT_REFUNDED';
    const currentStep = (isCancelled || isRefunding) ? -1 : statusInfo.step;

    return {
      id:               o.id,
      orderNo:          o.presaleOrderNo || o.orderNo || '',
      activityName:     o.productName || o.activityName || '预售商品',
      coverImage:       o.coverImage  || o.productImage || '',
      specification:    o.specification || '礼盒装',
      quantity:         o.quantity || 1,

      depositAmount:    parseFloat(o.depositAmount  || 0).toFixed(2),
      balanceAmount:    parseFloat(o.balanceAmount  || 0).toFixed(2),
      unitPrice:        parseFloat(o.unitPrice      || 0).toFixed(2),
      totalAmount:      parseFloat(o.totalAmount || (o.unitPrice || 0) * (o.quantity || 1)).toFixed(2),

      receiverName:     o.receiverName    || '',
      receiverPhone:    o.receiverPhone   || '',
      receiverAddress:  [o.receiverProvince, o.receiverCity, o.receiverAddress].filter(Boolean).join(' '),

      balanceDeadline:  o.balanceDeadline  ? o.balanceDeadline.substring(0, 10)  : '',
      depositPayTime:   o.depositPayTime   ? o.depositPayTime.substring(0, 16).replace('T', ' ')  : '',
      balancePayTime:   o.balancePayTime   ? o.balancePayTime.substring(0, 16).replace('T', ' ')  : '',
      createTime:       o.createTime       ? o.createTime.substring(0, 16).replace('T', ' ')      : '',

      logisticsCompany: o.logisticsCompany || '',
      trackingNo:       o.trackingNo       || '',
      estimatedDelivery:o.estimatedDelivery ? o.estimatedDelivery.substring(0, 10) : '',

      status:           o.status,
      statusText:       statusInfo.label,
      currentStep,
      isCancelled,
      isRefunding,
      showPayBalance:   o.status === 'PENDING_BALANCE',
      showCancel:       o.status === 'PENDING_DEPOSIT' || o.status === 'DEPOSIT_PAID',
      cancelReason:     o.cancelReason || '',
      refundRemark:     o.refundRemark  || o.cancelReason || '',
    };
  },

  _mockOrder(id) {
    return {
      id,
      orderNo:          'PS' + id + '20260501',
      activityName:     '新疆阿克苏苹果 20斤礼箱（预售）',
      coverImage:       '',
      specification:    '20斤礼盒装',
      quantity:         2,
      depositAmount:    '29.90',
      balanceAmount:    '59.10',
      unitPrice:        '44.50',
      totalAmount:      '89.00',
      receiverName:     '示例用户',
      receiverPhone:    '138****8888',
      receiverAddress:  '新疆 乌鲁木齐 某街道某号',
      balanceDeadline:  '2026-05-20',
      depositPayTime:   '2026-04-28 10:30',
      balancePayTime:   '',
      createTime:       '2026-04-28 10:28',
      logisticsCompany: '',
      trackingNo:       '',
      estimatedDelivery:'2026-06-01',
      status:           'DEPOSIT_PAID',
      statusText:       '定金已付',
      currentStep:      1,
      isCancelled:      false,
      showPayBalance:   false,
      showCancel:       true,
      cancelReason:     '',
    };
  },

  // 支付尾款
  payBalance() {
    const { order } = this.data;
    if (!order) return;

    wx.showModal({
      title: '支付尾款',
      content: `支付尾款 ¥${order.balanceAmount}（x${order.quantity}）\n完成预售订单`,
      confirmText: '立即支付',
      success: (res) => {
        if (res.confirm) this._doPayBalance();
      }
    });
  },

  async _doPayBalance() {
    if (this.data.submitting) return;
    this.setData({ submitting: true });
    wx.showLoading({ title: '处理中...', mask: true });
    try {
      const r = await app.request({
        url: `/presale/order/${this.orderId}/pay-balance`,
        method: 'POST'
      });
      wx.hideLoading();
      if (r && r.code === 200) {
        // 尝试拉起微信支付
        const payData = r.data;
        if (payData && payData.timeStamp) {
          wx.requestPayment({
            timeStamp: payData.timeStamp,
            nonceStr: payData.nonceStr,
            package: payData.package,
            signType: payData.signType || 'RSA',
            paySign: payData.paySign,
            success: () => {
              wx.showToast({ title: '尾款支付成功！', icon: 'success', duration: 2000 });
              setTimeout(() => this.loadOrder(this.orderId), 2000);
            },
            fail: (err) => {
              if (err.errMsg && err.errMsg.includes('cancel')) {
                wx.showToast({ title: '已取消支付', icon: 'none' });
              } else {
                wx.showToast({ title: '支付失败，请重试', icon: 'none' });
              }
            }
          });
        } else {
          // 无支付参数（测试环境/接口直接扣款）
          wx.showToast({ title: '尾款支付成功！', icon: 'success', duration: 2000 });
          setTimeout(() => this.loadOrder(this.orderId), 2000);
        }
      } else {
        wx.showToast({ title: r.message || '支付失败，请重试', icon: 'none' });
      }
    } catch (e) {
      wx.hideLoading();
      wx.showToast({ title: '网络异常，请重试', icon: 'none' });
    } finally {
      this.setData({ submitting: false });
    }
  },

  // 取消订单
  cancelOrder() {
    wx.showModal({
      title: '取消订单',
      content: '确认取消本次预售订单？定金将在3-5个工作日内退回。',
      confirmText: '确认取消',
      cancelText:  '保留订单',
      success: (res) => {
        if (res.confirm) this._doCancel();
      }
    });
  },

  async _doCancel() {
    if (this.data.submitting) return;
    this.setData({ submitting: true });
    try {
      const r = await app.request({
        url: `/presale/order/${this.orderId}/cancel?reason=User+cancelled`,
        method: 'POST'
      });
      if (r && r.code === 200) {
        wx.showToast({ title: '订单已取消', icon: 'success' });
        setTimeout(() => this.loadOrder(this.orderId), 1500);
      } else {
        wx.showToast({ title: r.message || '取消失败，请重试', icon: 'none' });
      }
    } catch (e) {
      wx.showToast({ title: '网络异常', icon: 'none' });
    } finally {
      this.setData({ submitting: false });
    }
  },

  // 复制单号
  copyOrderNo() {
    const no = this.data.order && this.data.order.orderNo;
    if (!no) return;
    wx.setClipboardData({ data: no, success: () => wx.showToast({ title: '已复制', icon: 'success' }) });
  },

  // 复制快递单号
  copyTrackingNo() {
    const no = this.data.order && this.data.order.trackingNo;
    if (!no) return;
    wx.setClipboardData({ data: no, success: () => wx.showToast({ title: '已复制', icon: 'success' }) });
  },
});

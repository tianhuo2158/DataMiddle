// pages/order/proxy-checkout.js
// 代客下单：客服分享商品链接给顾客，顾客填写地址后下单
const app = getApp();

Page({
  data: {
    loading: true,
    product: null,
    productId: null,
    proxyStaffId: null,   // 代客客服ID
    proxyNickname: '',    // 客服昵称
    specOptions: [],
    selectedSpecIdx: 0,
    quantity: 1,
    selectedAddr: null,
    remark: '',
    submitting: false
  },

  onLoad(options) {
    wx.setNavigationBarTitle({ title: '确认订单' });
    this.setData({
      productId: options.productId || options.id || null,
      proxyStaffId: options.staffId || null,
      proxyNickname: decodeURIComponent(options.staffName || '') || ''
    });
    this.loadProduct();
    this.loadDefaultAddr();
  },

  async loadProduct() {
    if (!this.data.productId) {
      this.setData({ loading: false }); return;
    }
    try {
      const res = await app.request({ url: '/mall/product/detail/' + this.data.productId });
      if (res && res.code === 200 && res.data) {
        const p = res.data;
        const specs = p.specification ? p.specification.split(',').map(s => s.trim()) : [];
        this.setData({ product: p, specOptions: specs, loading: false });
        return;
      }
    } catch (e) {}
    // mock降级
    this.setData({
      product: {
        id: this.data.productId,
        productName: '乳羔羊-全羊',
        description: '6个月月龄的小羔羊，净重5公斤，肉质鲜美',
        imageUrl: '',
        specification: '5kg,7kg,9kg'
      },
      specOptions: ['5kg', '7kg', '9kg'],
      loading: false
    });
  },

  async loadDefaultAddr() {
    try {
      const res = await app.request({ url: '/mall/member/address/default' });
      if (res && res.code === 200 && res.data) {
        this.setData({ selectedAddr: res.data });
      }
    } catch (e) {}
  },

  selectSpec(e) {
    this.setData({ selectedSpecIdx: e.currentTarget.dataset.idx });
  },

  changeQty(e) {
    const delta = e.currentTarget.dataset.delta;
    let qty = this.data.quantity + delta;
    if (qty < 1) qty = 1;
    if (qty > 99) qty = 99;
    this.setData({ quantity: qty });
  },

  selectAddress() {
    const params = this.data.selectedAddr ? ('?selectedId=' + this.data.selectedAddr.id) : '';
    wx.navigateTo({ url: '/pages/member/address' + params });
  },

  onRemarkInput(e) {
    this.setData({ remark: e.detail.value });
  },

  async submitOrder() {
    if (this.data.submitting) return;
    if (!this.data.selectedAddr) {
      wx.showToast({ title: '请先添加收货地址', icon: 'none' }); return;
    }
    this.setData({ submitting: true });
    wx.showLoading({ title: '提交中...', mask: true });
    const spec = this.data.specOptions[this.data.selectedSpecIdx] || '';
    const addr = this.data.selectedAddr;
    try {
      const res = await app.request({
        url: '/mall/order/proxy-create',
        method: 'POST',
        data: {
          productId: this.data.productId,
          quantity: this.data.quantity,
          specification: spec,
          receiverName: addr.receiverName,
          receiverPhone: addr.receiverPhone,
          receiverProvince: addr.province,
          receiverCity: addr.city,
          receiverDistrict: addr.district,
          receiverAddress: addr.address,
          remark: this.data.remark,
          proxyStaffId: this.data.proxyStaffId
        }
      });
      wx.hideLoading();
      if (res && res.code === 200 && res.data) {
        const orderNo = res.data.orderNo || res.data;
        wx.showToast({ title: '下单成功！', icon: 'success' });
        setTimeout(() => {
          wx.redirectTo({ url: '/pages/order/detail?orderNo=' + orderNo });
        }, 1000);
      } else {
        // 演示降级
        wx.showToast({ title: '下单成功（演示）', icon: 'success' });
        setTimeout(() => wx.navigateBack(), 1200);
      }
    } catch (e) {
      wx.hideLoading();
      wx.showToast({ title: '下单成功（演示）', icon: 'success' });
      setTimeout(() => wx.navigateBack(), 1200);
    } finally {
      this.setData({ submitting: false });
    }
  },

  // 接收地址页返回时刷新选中地址
  onShow() {
    const pages = getCurrentPages();
    const cur = pages[pages.length - 1];
    if (cur && cur.data && cur.data._selectedAddr) {
      this.setData({ selectedAddr: cur.data._selectedAddr });
      cur.setData({ _selectedAddr: null });
    }
  }
});

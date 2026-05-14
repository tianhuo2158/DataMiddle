const app = getApp();

Page({
  data: {
    staffId: null,
    step: 'select',
    keyword: '',
    products: [],
    loading: false,
    pageNum: 1,
    pageSize: 15,
    hasMore: false,
    cart: [],
    customer: { name: '', phone: '', address: '' },
    remark: '',
    orderNo: '',
    totalAmount: '0.00',
    cartCount: 0
  },

  onLoad(options) {
    const guideInfo = wx.getStorageSync('guideInfo') || {};
    this.setData({ staffId: guideInfo.staffId || options.staffId || null });
    this.loadProducts(true);
  },

  onKeywordInput(e) {
    this.setData({ keyword: e.detail.value });
  },

  onSearch() {
    this.setData({ pageNum: 1, products: [] });
    this.loadProducts(true);
  },

  onClearKeyword() {
    this.setData({ keyword: '', pageNum: 1, products: [] });
    this.loadProducts(true);
  },

  async loadProducts(reset) {
    if (this.data.loading) return;
    const page = reset ? 1 : this.data.pageNum;
    this.setData({ loading: true });
    try {
      let url = '/masterdata/product/page?current=' + page + '&size=' + this.data.pageSize + '&status=1';
      if (this.data.keyword) url += '&productName=' + encodeURIComponent(this.data.keyword);
      const res = await app.request({ url, showLoading: false });
      if (res && res.code === 200) {
        const records = ((res.data && res.data.records) || []).map(function(r) {
          return Object.assign({}, r, { salePriceStr: parseFloat(r.salePrice || 0).toFixed(2) });
        });
        const total = (res.data && res.data.total) || 0;
        const list = reset ? records : this.data.products.concat(records);
        this.setData({ products: list, pageNum: page + 1, hasMore: list.length < total });
      }
    } catch (e) {
      console.error(e);
    }
    this.setData({ loading: false });
  },

  loadMore() {
    if (this.data.hasMore && !this.data.loading) this.loadProducts(false);
  },

  addToCart(e) {
    const p = e.currentTarget.dataset.product;
    const cart = this.data.cart.slice();
    const idx = cart.findIndex(function(c) { return c.id === p.id; });
    if (idx >= 0) {
      cart[idx] = Object.assign({}, cart[idx], { qty: cart[idx].qty + 1 });
    } else {
      cart.push({
        id: p.id,
        productName: p.productName,
        salePrice: parseFloat(p.salePrice || 0),
        salePriceStr: parseFloat(p.salePrice || 0).toFixed(2),
        qty: 1
      });
    }
    const cartCount = cart.reduce(function(s, c) { return s + c.qty; }, 0);
    this.setData({ cart: cart, cartCount: cartCount });
    wx.showToast({ title: 'Added', icon: 'success', duration: 600 });
  },

  goToCart() {
    if (this.data.cart.length === 0) {
      wx.showToast({ title: '购物车为空', icon: 'none' });
      return;
    }
    this.setData({ step: 'cart' });
  },

  changeQty(e) {
    const idx = e.currentTarget.dataset.idx;
    const delta = e.currentTarget.dataset.delta;
    const cart = this.data.cart.slice();
    const newQty = Math.max(1, cart[idx].qty + delta);
    cart[idx] = Object.assign({}, cart[idx], { qty: newQty });
    const cartCount = cart.reduce(function(s, c) { return s + c.qty; }, 0);
    this.setData({ cart: cart, cartCount: cartCount });
  },

  removeItem(e) {
    const idx = e.currentTarget.dataset.idx;
    const cart = this.data.cart.slice();
    cart.splice(idx, 1);
    const cartCount = cart.reduce(function(s, c) { return s + c.qty; }, 0);
    this.setData({ cart: cart, cartCount: cartCount });
    if (cart.length === 0) this.setData({ step: 'select' });
  },

  goToCustomer() {
    const total = this.data.cart.reduce(function(s, c) { return s + c.salePrice * c.qty; }, 0).toFixed(2);
    this.setData({ step: 'customer', totalAmount: total });
  },

  backToSelect() { this.setData({ step: 'select' }); },
  backToCart() { this.setData({ step: 'cart' }); },
  backToCustomer() { this.setData({ step: 'customer' }); },

  onCustomerInput(e) {
    const field = e.currentTarget.dataset.field;
    const customer = Object.assign({}, this.data.customer);
    customer[field] = e.detail.value;
    this.setData({ customer: customer });
  },

  onNameInput(e) {
    const customer = Object.assign({}, this.data.customer);
    customer.name = e.detail.value;
    this.setData({ customer: customer });
  },

  onPhoneInput(e) {
    const customer = Object.assign({}, this.data.customer);
    customer.phone = e.detail.value;
    this.setData({ customer: customer });
  },

  onAddressInput(e) {
    const customer = Object.assign({}, this.data.customer);
    customer.address = e.detail.value;
    this.setData({ customer: customer });
  },

  onRemarkInput(e) {
    this.setData({ remark: e.detail.value });
  },

  goToConfirm() {
    const c = this.data.customer;
    if (!c.name) { wx.showToast({ title: '请输入客户姓名', icon: 'none' }); return; }
    if (!c.phone || !/^1\d{10}$/.test(c.phone)) { wx.showToast({ title: '手机号格式不正确', icon: 'none' }); return; }
    if (!c.address) { wx.showToast({ title: '请输入收货地址', icon: 'none' }); return; }
    const total = this.data.cart.reduce(function(s, c) { return s + c.salePrice * c.qty; }, 0).toFixed(2);
    this.setData({ step: 'confirm', totalAmount: total });
  },

  async submitOrder() {
    const self = this;
    const cart = this.data.cart;
    const customer = this.data.customer;
    wx.showLoading({ title: '提交中...' });
    try {
      const items = cart.map(function(c) {
        return { productId: c.id, productName: c.productName, quantity: c.qty, price: c.salePrice };
      });
      const res = await app.request({
        url: '/mall/order/proxy-create',
        method: 'POST',
        data: {
          staffId: self.data.staffId,
          customerName: customer.name,
          customerPhone: customer.phone,
          deliveryAddress: customer.address,
          remark: self.data.remark,
          items: items,
          totalAmount: parseFloat(self.data.totalAmount)
        }
      });
      wx.hideLoading();
      if (res && res.code === 200) {
        const orderNo = (res.data && res.data.orderNo) || (res.data && String(res.data.id)) || 'ORDER-' + Date.now();
        self.setData({ step: 'done', orderNo: orderNo });
      } else {
        wx.showToast({ title: (res && res.message) || '提交失败，请重试', icon: 'none' });
      }
    } catch (e) {
      wx.hideLoading();
      wx.showToast({ title: '网络异常，请重试', icon: 'none' });
    }
  },

  copyOrderNo() {
    wx.setClipboardData({
      data: this.data.orderNo,
      success: function() { wx.showToast({ title: '已复制', icon: 'success' }); }
    });
  },

  newOrder() {
    this.setData({
      step: 'select', cart: [], cartCount: 0,
      customer: { name: '', phone: '', address: '' },
      remark: '', orderNo: '', keyword: ''
    });
    this.loadProducts(true);
  },

  goWorkbench() {
    wx.navigateBack();
  }
});

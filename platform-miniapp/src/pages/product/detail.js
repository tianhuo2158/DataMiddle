const app = getApp();
const tracker = require('../../utils/behaviorTracker');

Page({
  data: {
    product: null,
    stock: 0,
    soldCount: 0,
    cartCount: 0,
    loadError: false,
    // 图片轮播
    images: [],
    currentImg: 0,
    // 详情图片
    detailImages: [],
    // 推荐商品
    recommendList: [],
    // SKU
    selectedSpec: '',
    quantity: 1,
    showSpecModal: false,
    // 打理方式（仅冷鲜肉类商品显示）
    needTrimOption: false,
    trimOptions: ['整只/整件（不处理）', '去头去蹄', '剁块（约5cm）', '剁块（约3cm）', '切片', '其他'],
    selectedTrimIdx: -1,
    selectedTrimVal: '',
    showTrimModal: false,
    // 评价
    reviews: [],
    reviewTotal: 0,
    reviewAvg: '5.0',
    loadingReview: false,
    // 详情tab
    activeTab: 0,
    tabs: ['商品详情', '商品评价'],
    // 加购动画
    cartAnim: false,
    // 确认订单弹窗
    showBuySheet: false,
    buySheetMode: 'self',   // 'self' | 'gift'
    buySpecIdx: 0,
    specOptions: ['1kg', '1.5kg', '2kg'],
    buyDelivery: 'express', // 'express'|'local'|'pickup'
    buyPayment: 'wechat',
    defaultAddr: null,
    buyTotalPrice: '0.00',
  },

  onLoad(o) {
    this.productId = o.id;
    tracker.setPage('/pages/product/detail');
    this.loadProduct();
    this.loadCartCount();
  },

  onHide() {
    tracker.leavePage();
  },

  onUnload() {
    tracker.leavePage();
  },

  onShow() {
    this.loadCartCount();
  },

  async loadProduct() {
    this.setData({ loadError: false });
    try {
      const res = await app.request({ url: '/masterdata/product/' + this.productId });
      if (res && res.code === 200 && res.data) {
        const p = res.data;
        // 价格格式化（拆分整数/小数部分）
        const price = parseFloat(p.salePrice || 0);
        const parts = price.toFixed(2).split('.');
        p.priceInt = parts[0];
        p.priceDec = parts[1] || '00';
        // 已售数量
        const soldCount = p.soldCount || p.saleCount || 0;
        // 构建轮播图列表
        const images = [];
        if (p.productImage) images.push(p.productImage);
        if (p.images && Array.isArray(p.images)) images.push(...p.images);
        if (images.length === 0) images.push('');
        // 详情图片
        const detailImages = (p.detailImages && Array.isArray(p.detailImages))
          ? p.detailImages
          : (p.detailImage ? [p.detailImage] : []);
        // 规格选项（若后端有返回则替换默认值）
        const specOptions = (p.specOptions && Array.isArray(p.specOptions) && p.specOptions.length > 0)
          ? p.specOptions
          : this.data.specOptions;
        // 判断是否需要选打理方式（冷鲜肉类，非礼盒）
        const type = (p.productType || '').toLowerCase();
        const name = (p.productName || '').toLowerCase();
        const isGiftBox = type.includes('gift') || name.includes('礼盒') || name.includes('礼包');
        const isFreshMeat = !isGiftBox && (
          type.includes('fresh') || type.includes('chilled') || type.includes('meat') ||
          name.includes('羔羊') || name.includes('羊肉') || name.includes('冷鲜') || name.includes('鲜肉')
        );
        this.setData({ product: p, images, detailImages, soldCount, needTrimOption: isFreshMeat, specOptions });
        this._calcBuyTotal();
        wx.setNavigationBarTitle({ title: p.productName || '商品详情' });
        tracker.viewProduct(this.productId, p.productName, p.productType);
        this.loadStock();
        this.loadReviews();
        this.loadRecommend(p.categoryId || p.category);
      } else {
        this.setData({ loadError: true });
      }
    } catch (e) {
      console.error(e);
      this.setData({ loadError: true });
    }
  },

  async loadStock() {
    try {
      const res = await app.request({ url: '/inventory/stock/query?productId=' + this.productId });
      if (res && res.code === 200 && res.data) {
        this.setData({ stock: res.data.availableQty || 0 });
      }
    } catch (e) {}
  },

  async loadCartCount() {
    const token = wx.getStorageSync('token');
    if (!token) return;
    try {
      const res = await app.request({ url: '/mall/cart/count' });
      if (res && res.code === 200) this.setData({ cartCount: res.data || 0 });
    } catch (e) {}
  },

  async loadReviews() {
    this.setData({ loadingReview: true });
    try {
      const res = await app.request({ url: '/mall/review/product/' + this.productId + '?pageNum=1&pageSize=3' });
      if (res && res.code === 200) {
        const list = (res.data && res.data.records) || res.data || [];
        const total = (res.data && res.data.total) || list.length;
        const avg = this._calcAvg(list);
        this.setData({ reviews: this._formatReviews(list), reviewTotal: total, reviewAvg: avg });
        return;
      }
    } catch (e) {}
    // mock评价
    this.setData({
      reviews: [
        { id: 1, nickname: '会员***', avatar: '', rating: 5, content: '品质非常好，新鲜！包装也很精致', createTime: '2026-04-20', ratingStars: '★★★★★' },
        { id: 2, nickname: '买家***', avatar: '', rating: 5, content: '口感鲜嫩，下次还会购买', createTime: '2026-04-15', ratingStars: '★★★★★' },
        { id: 3, nickname: '顾客***', avatar: '', rating: 4, content: '性价比不错，物流也快', createTime: '2026-04-10', ratingStars: '★★★★☆' },
      ],
      reviewTotal: 86,
      reviewAvg: '4.9',
      loadingReview: false
    });
  },

  _calcAvg(list) {
    if (!list || list.length === 0) return '5.0';
    const sum = list.reduce((s, r) => s + (r.rating || 5), 0);
    return (sum / list.length).toFixed(1);
  },

  _formatReviews(list) {
    return list.map(r => ({
      ...r,
      ratingStars: '★'.repeat(r.rating || 5) + '☆'.repeat(5 - (r.rating || 5))
    }));
  },

  // 图片轮播
  onSwiperChange(e) {
    this.setData({ currentImg: e.detail.current });
  },

  previewImg(e) {
    const idx = e.currentTarget.dataset.idx || 0;
    const urls = this.data.images.filter(Boolean);
    if (urls.length === 0) return;
    wx.previewImage({ current: urls[idx], urls });
  },

  // tab切换
  switchTab(e) {
    const idx = e.currentTarget.dataset.idx;
    this.setData({ activeTab: idx });
  },

  // 数量
  minusQty() {
    if (this.data.quantity <= 1) return;
    const quantity = this.data.quantity - 1;
    this.setData({ quantity });
    this._calcBuyTotal();
  },

  plusQty() {
    if (this.data.quantity >= 99) return;
    const quantity = this.data.quantity + 1;
    this.setData({ quantity });
    this._calcBuyTotal();
  },

  onQtyInput(e) {
    const quantity = Math.max(1, Math.min(99, parseInt(e.detail.value) || 1));
    this.setData({ quantity });
    this._calcBuyTotal();
  },

  // 计算立即购买总价
  _calcBuyTotal() {
    const p = this.data.product;
    if (!p) return;
    const price = parseFloat(p.salePrice || 0);
    const total = (price * this.data.quantity).toFixed(2);
    this.setData({ buyTotalPrice: total });
  },

  // 购物车操作
  async addToCart() {
    const token = wx.getStorageSync('token');
    if (!token) { wx.navigateTo({ url: '/pages/login/login' }); return; }
    // 冷鲜肉类：必须先选打理方式
    if (this.data.needTrimOption && this.data.selectedTrimIdx < 0) {
      this.setData({ showTrimModal: true });
      wx.showToast({ title: '请先选择打理方式', icon: 'none' });
      return;
    }
    wx.showLoading({ title: '加入中...', mask: true });
    try {
      const res = await app.request({
        url: '/mall/cart/add',
        method: 'POST',
        data: {
          productId: this.productId,
          quantity: this.data.quantity,
          remark: this.data.selectedTrimVal || ''
        }
      });
      wx.hideLoading();
      if (res && res.code === 200) {
        this.setData({ cartAnim: true });
        setTimeout(() => this.setData({ cartAnim: false }), 800);
        wx.showToast({ title: '已加入购物车', icon: 'success' });
        this.loadCartCount();
        // Track add-to-cart
        const p = this.data.product;
        tracker.addCart(this.productId, p ? p.productName : '', p ? p.productType : '');
      } else {
        wx.showToast({ title: (res && res.message) || '添加失败', icon: 'none' });
      }
    } catch (e) {
      wx.hideLoading();
      wx.showToast({ title: '操作失败', icon: 'none' });
    }
  },

  buyNow() {
    const token = wx.getStorageSync('token');
    if (!token) { wx.navigateTo({ url: '/pages/login/login' }); return; }
    // 冷鲜肉类：必须先选打理方式
    if (this.data.needTrimOption && this.data.selectedTrimIdx < 0) {
      this.setData({ showTrimModal: true });
      wx.showToast({ title: '请先选择打理方式', icon: 'none' });
      return;
    }
    // 弹出确认订单弹窗
    this.loadDefaultAddr();
    this.setData({ showBuySheet: true });
  },

  hideBuySheet() {
    this.setData({ showBuySheet: false });
  },

  switchBuyMode(e) {
    this.setData({ buySheetMode: e.currentTarget.dataset.mode });
  },

  selectBuySpec(e) {
    this.setData({ buySpecIdx: e.currentTarget.dataset.idx });
  },

  selectBuyDelivery(e) {
    this.setData({ buyDelivery: e.currentTarget.dataset.type });
  },

  selectBuyPayment(e) {
    this.setData({ buyPayment: e.currentTarget.dataset.type });
  },

  async loadDefaultAddr() {
    try {
      const res = await app.request({ url: '/mall/address/default' });
      if (res && res.code === 200 && res.data) {
        this.setData({ defaultAddr: res.data });
      }
    } catch (e) {}
  },

  confirmBuySheet() {
    const trim = this.data.selectedTrimVal ? '&trim=' + encodeURIComponent(this.data.selectedTrimVal) : '';
    const spec = this.data.specOptions[this.data.buySpecIdx] || '';
    const specParam = spec ? '&spec=' + encodeURIComponent(spec) : '';
    const delivery = this.data.buyDelivery;
    this.setData({ showBuySheet: false });
    if (this.data.buySheetMode === 'gift') {
      wx.navigateTo({ url: '/pages/gift/send?productId=' + this.productId + '&quantity=' + this.data.quantity + trim });
    } else {
      wx.navigateTo({ url: '/pages/order/checkout?productId=' + this.productId + '&quantity=' + this.data.quantity + trim + specParam + '&deliveryType=' + delivery });
    }
  },

  // 打理方式弹窗
  showTrimPicker() {
    this.setData({ showTrimModal: true });
  },

  hideTrimPicker() {
    this.setData({ showTrimModal: false });
  },

  selectTrim(e) {
    const idx = e.currentTarget.dataset.idx;
    const val = this.data.trimOptions[idx];
    this.setData({ selectedTrimIdx: idx, selectedTrimVal: val, showTrimModal: false });
  },

  goAllReviews() {
    wx.navigateTo({ url: '/pages/review/index?productId=' + this.productId });
  },

  goBack() { wx.navigateBack(); },
  goHome() { wx.switchTab({ url: '/pages/index/index' }); },
  goCart() { wx.switchTab({ url: '/pages/cart/index' }); },

  goRecommend(e) {
    const id = e.currentTarget.dataset.id;
    if (!id) return;
    wx.navigateTo({ url: '/pages/product/detail?id=' + id });
  },

  async loadRecommend(categoryId) {
    try {
      const url = categoryId
        ? '/masterdata/product/page?categoryId=' + categoryId + '&size=8&current=1'
        : '/masterdata/product/page?size=8&current=1';
      const res = await app.request({ url });
      if (res && res.code === 200) {
        const list = (res.data && res.data.records) || res.data || [];
        // 过滤掉当前商品
        const filtered = list.filter(item => String(item.id) !== String(this.productId));
        this.setData({ recommendList: filtered.slice(0, 6) });
      }
    } catch (e) {}
  },

  onShareAppMessage() {
    const p = this.data.product;
    // Track share
    tracker.shareProduct(this.productId, p ? p.productName : '');
    return { title: p ? p.productName : '好物推荐', path: '/pages/product/detail?id=' + this.productId };
  }
});

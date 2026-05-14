const app = getApp();
const tracker = require('../../utils/behaviorTracker');

Page({
  data: {
    cartList: [],
    isLogin: false,
    loading: false,
    editMode: false,
    allChecked: false,
    checkedCount: 0,
    totalPrice: '0.00',
    storeName: '',
    cartDelivery: 'nation',
    couponSave: 0
  },

  onShow() {
    tracker.setPage('/pages/cart/index');
    const token = wx.getStorageSync('token');
    this.setData({ isLogin: !!token });
    // 刷新当前门店名（支持门店切换后更新）
    const savedStore = wx.getStorageSync('currentStoreConfig');
    if (savedStore && savedStore.storeId) app.globalData.storeConfig = savedStore;
    const storeConfig = app.globalData && app.globalData.storeConfig;
    if (storeConfig) {
      this.setData({ storeName: storeConfig.storeName || '' });
    }
    if (token) this.loadCart();
  },

  async loadCart() {
    this.setData({ loading: true });
    try {
      const res = await app.request({ url: '/mall/cart/list' });
      if (res && res.code === 200) {
        const list = (res.data || []).map(item => ({
          ...item,
          checked: true,
          displayPrice: item.productPrice != null ? String(parseFloat(item.productPrice).toFixed(2)) : '0.00'
        }));
        this.setData({ cartList: list });
        this.calcTotal();
      }
    } catch (e) { console.error(e); }
    finally { this.setData({ loading: false }); }
  },

  calcTotal() {
    const list = this.data.cartList;
    const checked = list.filter(i => i.checked);
    const total = checked.reduce((sum, i) => sum + (parseFloat(i.productPrice) || 0) * i.quantity, 0);
    this.setData({
      checkedCount: checked.length,
      totalPrice: total.toFixed(2),
      allChecked: list.length > 0 && checked.length === list.length
    });
  },

  toggleCheck(e) {
    const id = e.currentTarget.dataset.id;
    const list = this.data.cartList.map(i => i.id === id ? { ...i, checked: !i.checked } : i);
    this.setData({ cartList: list });
    this.calcTotal();
  },

  toggleAll() {
    const allChecked = !this.data.allChecked;
    const list = this.data.cartList.map(i => ({ ...i, checked: allChecked }));
    this.setData({ cartList: list });
    this.calcTotal();
  },

  async addQty(e) {
    const { id, qty } = e.currentTarget.dataset;
    await this.updateQty(id, qty + 1);
  },

  async minusQty(e) {
    const { id, qty } = e.currentTarget.dataset;
    if (qty <= 1) return;
    await this.updateQty(id, qty - 1);
  },

  async updateQty(id, qty) {
    try {
      await app.request({ url: '/mall/cart/update-quantity/' + id + '?quantity=' + qty, method: 'PUT' });
      const list = this.data.cartList.map(i => i.id === id ? { ...i, quantity: qty } : i);
      this.setData({ cartList: list });
      this.calcTotal();
    } catch (e) {}
  },

  async deleteSelected() {
    const selected = this.data.cartList.filter(i => i.checked);
    if (selected.length === 0) return;
    wx.showModal({
      title: '确认删除',
      content: '确认删除选中的' + selected.length + '件商品？',
      success: async (r) => {
        if (!r.confirm) return;
        try {
          for (const item of selected) {
            await app.request({ url: '/mall/cart/delete/' + item.id, method: 'DELETE' });
            // Track remove from cart
            tracker.removeCart(item.productId, item.productName);
          }
          wx.showToast({ title: '已删除', icon: 'success' });
          this.loadCart();
        } catch (e) {
          wx.showToast({ title: '删除失败', icon: 'none' });
        }
      }
    });
  },

  onCheckoutOrDelete() {
    if (this.data.editMode) {
      this.deleteSelected();
    } else {
      this.goCheckout();
    }
  },

  goCheckout() {
    const checked = this.data.cartList.filter(i => i.checked);
    if (checked.length === 0) { wx.showToast({ title: '请选择商品', icon: 'none' }); return; }
    const cartIds = checked.map(i => i.id).join(',');
    wx.navigateTo({ url: '/pages/order/confirm?cartIds=' + cartIds });
  },

  toggleEdit() { this.setData({ editMode: !this.data.editMode }); },
  goLogin() { wx.navigateTo({ url: '/pages/login/login' }); },

  setCartDelivery(e) {
    this.setData({ cartDelivery: e.currentTarget.dataset.type });
  },

  goSearch() {
    wx.navigateTo({ url: '/pages/search/index' });
  },
  goShop() { wx.switchTab({ url: '/pages/category/index' }); },
  goSwitchStore() { wx.navigateTo({ url: '/pages/store/switch' }); }
});

// pages/exchange/detail.js
const app = getApp();

Page({
  data: {
    productId: 0,
    product: null,
    loading: true,
    myPoints: 0,
    quantity: 1,
    maxQty: 1,
    selectedAddress: null,
    isBtnDisabled: false,
    btnText: '立即兑换'
  },

  onLoad(options) {
    if (options && options.id) {
      this.setData({ productId: parseInt(options.id) });
    }
  },

  onShow() {
    this.loadMyPoints();
    if (this.data.productId) {
      this.loadProduct();
    }
  },

  async loadMyPoints() {
    try {
      const res = await app.request({ url: '/mall/member/info' });
      if (res && res.code === 200 && res.data) {
        this.setData({ myPoints: res.data.availablePoints || 0 });
        this.updateBtnState();
      }
    } catch (e) {}
  },

  async loadProduct() {
    this.setData({ loading: true });
    try {
      const res = await app.request({ url: '/mall/points/exchange/products/' + this.data.productId });
      if (res && res.code === 200 && res.data) {
        const product = res.data;
        const stock = product.stockQuantity || 0;
        const limit = product.limitPerPerson || 99;
        const maxQty = Math.max(1, Math.min(stock, limit));
        this.setData({ product, maxQty });
        this.updateBtnState();
      }
    } catch (e) {}
    this.setData({ loading: false });
  },

  updateBtnState() {
    const { product, myPoints, quantity } = this.data;
    if (!product) return;
    const stock = product.stockQuantity || 0;
    const totalPoints = product.requiredPoints * quantity;
    let btnText = '立即兑换';
    let isBtnDisabled = false;
    if (stock === 0) {
      btnText = '已售罄';
      isBtnDisabled = true;
    } else if (myPoints < totalPoints) {
      btnText = '积分不足';
      isBtnDisabled = true;
    }
    this.setData({ btnText, isBtnDisabled });
  },

  decreaseQty() {
    if (this.data.quantity <= 1) return;
    const quantity = this.data.quantity - 1;
    this.setData({ quantity });
    this.updateBtnState();
  },

  increaseQty() {
    if (this.data.quantity >= this.data.maxQty) return;
    const quantity = this.data.quantity + 1;
    this.setData({ quantity });
    this.updateBtnState();
  },

  selectAddress() {
    const page = this;
    wx.navigateTo({
      url: '/pages/member/address?select=1',
      events: {
        selectAddress(addr) {
          page.setData({ selectedAddress: addr });
        }
      }
    });
  },

  doExchange() {
    if (this.data.isBtnDisabled) return;
    const { product, quantity, myPoints, selectedAddress } = this.data;
    if (!product) return;
    const totalPoints = product.requiredPoints * quantity;
    const content = '消耗 ' + totalPoints + ' 积分兑换「' + product.productName + '」×' + quantity;
    wx.showModal({
      title: '确认兑换',
      content,
      success: async (r) => {
        if (!r.confirm) return;
        wx.showLoading({ title: '兑换中...' });
        try {
          const addressInfo = selectedAddress ? {
            receiverName: selectedAddress.receiverName,
            receiverPhone: selectedAddress.receiverPhone,
            receiverAddress: (selectedAddress.province || '') + (selectedAddress.city || '') + (selectedAddress.district || '') + (selectedAddress.detailAddress || '')
          } : undefined;
          const res = await app.request({
            url: '/mall/points/exchange',
            method: 'POST',
            data: { productId: product.id, quantity, addressInfo }
          });
          wx.hideLoading();
          if (res && res.code === 200) {
            this.setData({ myPoints: myPoints - totalPoints });
            wx.showModal({
              title: '兑换成功！',
              content: '兑换单号：' + (res.data || ''),
              showCancel: false,
              success: () => wx.navigateTo({ url: '/pages/exchange/records' })
            });
          } else {
            wx.showToast({ title: (res && res.message) || '兑换失败', icon: 'none' });
          }
        } catch (e) {
          wx.hideLoading();
          wx.showToast({ title: '兑换失败，请重试', icon: 'none' });
        }
      }
    });
  },

  goBack() {
    wx.navigateBack();
  }
});

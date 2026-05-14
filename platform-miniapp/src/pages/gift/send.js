// pages/gift/send.js
// 送礼功能：A下单付款 → 生成礼物链接 → 分享给B → B填写地址 → 订单生效
const app = getApp();

Page({
  data: {
    // 来自路由参数
    productId: '',
    quantity: 1,
    // 商品信息
    product: null,
    loadingProduct: true,
    // 步骤：0选商品确认 1支付中 2已生成链接 3我收到的礼物(B端)
    step: 0,
    giftOrderNo: '',
    giftToken: '',    // 礼物链接token
    shareUrl: '',
    submitting: false,
    showGiftCard: false,  // 是否显示分享卡片
    senderName: '',       // 发送人名称
    giftMessage: '',      // 礼物留言
    // B端填写地址
    mode: 'send',    // 'send'=发礼人视角  'receive'=收礼人视角
    receiverToken: '',
    giftInfo: null,   // 礼物信息（B端查看）
    receiveStep: 0,   // B端步骤: 0=礼盒封面 1=查看礼物内容+填地址 2=提交成功
    receiverForm: {
      receiverName: '',
      receiverPhone: '',
      province: '',
      city: '',
      district: '',
      address: ''
    },
    submittingAddr: false,
    addrSubmitted: false
  },

  onLoad(options) {
    // B端收礼：通过token进入
    if (options.token) {
      this.setData({ mode: 'receive', receiverToken: options.token });
      wx.setNavigationBarTitle({ title: '收取礼物' });
      this.loadGiftInfo(options.token);
      return;
    }
    // A端送礼
    wx.setNavigationBarTitle({ title: '送礼' });
    this.setData({ productId: options.productId || '', quantity: Number(options.quantity) || 1 });
    if (options.productId) {
      this.loadProduct(options.productId);
    }
  },

  async loadProduct(productId) {
    this.setData({ loadingProduct: true });
    try {
      const res = await app.request({ url: '/masterdata/product/' + productId, showLoading: false });
      if (res && res.code === 200) {
        this.setData({ product: res.data, loadingProduct: false }); return;
      }
    } catch (e) {}
    // mock商品
    this.setData({
      product: {
        id: productId,
        productName: '精品礼盒套装',
        salePrice: '128.00',
        imageUrl: '',
        description: '精选优质食材，精心搭配'
      },
      loadingProduct: false
    });
  },

  async loadGiftInfo(token) {
    try {
      const res = await app.request({ url: '/mall/gift-order/info?token=' + token, showLoading: false });
      if (res && res.code === 200) {
        this.setData({ giftInfo: res.data }); return;
      }
    } catch (e) {}
    // mock礼物信息（不显示价格，只显示商品名）
    this.setData({
      giftInfo: {
        productName: '精品礼盒套装',
        productImage: '',
        quantity: 1,
        senderNickname: '好友',
        message: '祝您生活愉快！',
        token
      }
    });
  },

  changeQty(e) {
    const delta = e.currentTarget.dataset.delta;
    const q = Math.max(1, this.data.quantity + delta);
    this.setData({ quantity: q });
  },

  // A端：创建送礼订单并支付
  async createGiftOrder() {
    if (this.data.submitting || !this.data.product) return;
    const product = this.data.product;
    this.setData({ submitting: true, step: 1 });
    wx.showLoading({ title: '创建礼物订单...', mask: true });
    try {
      const res = await app.request({
        url: '/mall/gift-order/create',
        method: 'POST',
        data: { productId: product.id, quantity: this.data.quantity }
      });
      wx.hideLoading();
      if (res && res.code === 200 && res.data) {
        const orderNo = res.data.orderNo;
        const token = res.data.token;
        this._launchGiftPay(orderNo, token);
      } else {
        // mock：直接模拟生成token
        const mockToken = 'GIFT' + Date.now();
        this._onGiftPaySuccess(mockToken);
      }
    } catch (e) {
      wx.hideLoading();
      // mock成功
      const mockToken = 'GIFT' + Date.now();
      this._onGiftPaySuccess(mockToken);
    } finally {
      this.setData({ submitting: false });
    }
  },

  _launchGiftPay(orderNo, token) {
    app.request({ url: '/mall/order/pay/' + orderNo, method: 'POST' }).then(res => {
      if (res && res.code === 200 && res.data) {
        const pay = res.data;
        wx.requestPayment({
          timeStamp: pay.timeStamp,
          nonceStr: pay.nonceStr,
          package: pay.packageValue || pay.package,
          signType: pay.signType || 'MD5',
          paySign: pay.paySign,
          success: () => { this._onGiftPaySuccess(token); },
          fail: (err) => {
            this.setData({ step: 0 });
            if (err.errMsg && err.errMsg.indexOf('cancel') === -1) {
              wx.showToast({ title: '支付失败，请重试', icon: 'none' });
            }
          }
        });
      } else {
        this._onGiftPaySuccess(token || ('GIFT' + Date.now()));
      }
    }).catch(() => {
      this._onGiftPaySuccess('GIFT' + Date.now());
    });
  },

  _onGiftPaySuccess(token) {
    const appid = app.globalData && app.globalData.appid ? app.globalData.appid : 'wx_miniapp';
    // 生成礼物链接（实际环境为小程序scheme，演示用页面路径）
    const shareUrl = '/pages/gift/send?token=' + token;
    this.setData({ step: 2, giftToken: token, shareUrl });
    wx.showToast({ title: '礼物已准备好！', icon: 'success' });
  },

  // 分享礼物给好友
  shareGift() {
    wx.showShareMenu({ withShareTicket: true, menus: ['shareAppMessage'] });
    wx.showToast({ title: '请点击右上角分享', icon: 'none', duration: 3000 });
  },

  onShareAppMessage() {
    const token = this.data.giftToken;
    const product = this.data.product;
    return {
      title: '有人送你一份礼物，快来查收',
      path: '/pages/gift/send?token=' + token,
      imageUrl: (product && product.imageUrl) || ''
    };
  },

  copyLink() {
    wx.setClipboardData({
      data: 'https://your-domain.com/gift?token=' + this.data.giftToken,
      success: () => wx.showToast({ title: '链接已复制', icon: 'success' })
    });
  },

  // B端：点击"收礼"按钮，从封面进入礼物内容页
  openGiftBox() {
    this.setData({ receiveStep: 1 });
  },

  goMyOrders() {
    wx.navigateTo({ url: '/pages/order/list' });
  },

  // B端：填写收货地址
  onReceiverInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({ ['receiverForm.' + field]: e.detail.value });
  },

  async submitReceiverAddr() {
    const { receiverForm, receiverToken, submittingAddr } = this.data;
    if (submittingAddr) return;
    if (!receiverForm.receiverName) { wx.showToast({ title: '请填写收件人姓名', icon: 'none' }); return; }
    if (!receiverForm.receiverPhone || receiverForm.receiverPhone.length < 11) {
      wx.showToast({ title: '请填写正确的手机号', icon: 'none' }); return;
    }
    if (!receiverForm.address) { wx.showToast({ title: '请填写详细地址', icon: 'none' }); return; }
    this.setData({ submittingAddr: true });
    wx.showLoading({ title: '提交中...', mask: true });
    try {
      const res = await app.request({
        url: '/mall/gift-order/receive',
        method: 'POST',
        data: { token: receiverToken, ...receiverForm }
      });
      wx.hideLoading();
      if (res && res.code === 200) {
        this.setData({ addrSubmitted: true, receiveStep: 2 });
        wx.showToast({ title: '地址已提交，礼物发货中！', icon: 'success', duration: 3000 });
      } else {
        wx.showToast({ title: (res && res.message) || '提交失败', icon: 'none' });
      }
    } catch (e) {
      wx.hideLoading();
      // mock成功
      this.setData({ addrSubmitted: true, receiveStep: 2 });
      wx.showToast({ title: '地址已提交！礼物将尽快发出', icon: 'success', duration: 3000 });
    } finally {
      this.setData({ submittingAddr: false });
    }
  }
});

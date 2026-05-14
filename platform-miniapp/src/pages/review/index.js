// pages/review/index.js
const app = getApp();

Page({
  data: {
    // 入参
    productId: '',
    orderId: '',
    orderItemId: '',
    productName: '',
    productImage: '',
    // 评价表单
    rating: 5,
    content: '',
    isAnonymous: false,
    // 图片
    imageList: [],
    maxImages: 3,
    // 状态
    submitting: false,
    alreadyReviewed: false,
    // 星级辅助（渲染用）
    stars: [1, 2, 3, 4, 5],
  },

  onLoad(options) {
    const { productId, orderId, orderItemId, productName, productImage } = options;
    this.setData({
      productId: productId || '',
      orderId: orderId || '',
      orderItemId: orderItemId || '',
      productName: decodeURIComponent(productName || ''),
      productImage: decodeURIComponent(productImage || '')
    });
    wx.setNavigationBarTitle({ title: '评价晒单' });
    // 检查是否已评价
    if (orderItemId) {
      this.checkReviewed(orderItemId);
    }
  },

  async checkReviewed(orderItemId) {
    try {
      const res = await app.request({
        url: '/mall/review/check?orderItemId=' + orderItemId,
        silent: true
      });
      if (res && res.code === 200 && res.data === true) {
        this.setData({ alreadyReviewed: true });
        wx.showToast({ title: '您已评价过该商品', icon: 'none' });
      }
    } catch (e) {}
  },

  // 点击星级
  onStarTap(e) {
    const star = Number(e.currentTarget.dataset.star);
    this.setData({ rating: star });
  },

  // 输入评价内容
  onContentInput(e) {
    this.setData({ content: e.detail.value });
  },

  // 匿名开关
  onAnonymousChange(e) {
    this.setData({ isAnonymous: e.detail.value });
  },

  // 选择图片
  async chooseImage() {
    const remain = this.data.maxImages - this.data.imageList.length;
    if (remain <= 0) {
      wx.showToast({ title: '最多上传' + this.data.maxImages + '张图片', icon: 'none' });
      return;
    }
    try {
      const res = await new Promise((resolve, reject) => {
        wx.chooseImage({
          count: remain,
          sizeType: ['compressed'],
          sourceType: ['album', 'camera'],
          success: resolve,
          fail: reject
        });
      });
      const newList = [...this.data.imageList, ...res.tempFilePaths];
      this.setData({ imageList: newList.slice(0, this.data.maxImages) });
    } catch (e) {}
  },

  // 删除图片
  removeImage(e) {
    const idx = e.currentTarget.dataset.index;
    const list = [...this.data.imageList];
    list.splice(idx, 1);
    this.setData({ imageList: list });
  },

  // 预览图片
  previewImage(e) {
    const idx = e.currentTarget.dataset.index;
    wx.previewImage({
      current: this.data.imageList[idx],
      urls: this.data.imageList
    });
  },

  // 提交评价
  async submitReview() {
    if (this.data.submitting || this.data.alreadyReviewed) return;

    if (!this.data.productId) {
      wx.showToast({ title: '商品信息缺失', icon: 'none' });
      return;
    }
    if (this.data.content.trim().length < 5) {
      wx.showToast({ title: '评价内容至少5个字', icon: 'none' });
      return;
    }

    this.setData({ submitting: true });
    wx.showLoading({ title: '提交中...' });

    try {
      // 如有图片，先上传（此处直接使用本地路径作为示例；实际项目可对接OSS）
      let imageStr = '';
      if (this.data.imageList.length > 0) {
        imageStr = this.data.imageList.join(',');
      }

      const body = {
        productId: Number(this.data.productId),
        orderId: this.data.orderId ? Number(this.data.orderId) : null,
        orderItemId: this.data.orderItemId ? Number(this.data.orderItemId) : null,
        rating: this.data.rating,
        content: this.data.content.trim(),
        images: imageStr,
        isAnonymous: this.data.isAnonymous ? 1 : 0
      };

      const res = await app.request({
        url: '/mall/review/submit',
        method: 'POST',
        data: body
      });

      if (res && res.code === 200) {
        this.setData({ alreadyReviewed: true });
        wx.showToast({ title: '评价成功！', icon: 'success' });
        setTimeout(() => {
          wx.navigateBack();
        }, 1500);
      } else {
        wx.showToast({ title: (res && res.message) || '提交失败', icon: 'none' });
      }
    } catch (e) {
      wx.showToast({ title: '网络异常，请重试', icon: 'none' });
    } finally {
      wx.hideLoading();
      this.setData({ submitting: false });
    }
  },

  getRatingLabel(rating) {
    const labels = ['', '差评', '一般', '还可以', '推荐', '非常好'];
    return labels[rating] || '';
  }
});

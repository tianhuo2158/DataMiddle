// pages/aftersale/detail.js
const app = getApp();

Page({
  data: {
    afterSaleId: '',
    detail: null,
    loading: true,
    cancelling: false,
    // 状态样式映射
    statusClassMap: {
      0: 'status-pending',
      1: 'status-approved',
      2: 'status-rejected',
      3: 'status-processing',
      4: 'status-completed',
      5: 'status-cancelled'
    },
    statusIconMap: {
      0: '⏳',
      1: '✅',
      2: '❌',
      3: '🔧',
      4: '🎉',
      5: '🚫'
    }
  },

  onLoad(options) {
    const id = options.id || options.afterSaleId;
    if (!id) {
      wx.showToast({ title: '参数错误', icon: 'none' });
      return;
    }
    this.setData({ afterSaleId: id });
    wx.setNavigationBarTitle({ title: '售后详情' });
    this.loadDetail(id);
  },

  onShow() {
    // 从撤销等操作返回后刷新
    if (this.data.afterSaleId && this.data.detail) {
      this.loadDetail(this.data.afterSaleId);
    }
  },

  async loadDetail(id) {
    const userId = wx.getStorageSync('userId');
    if (!userId) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      setTimeout(() => wx.navigateTo({ url: '/pages/login/login' }), 800);
      return;
    }
    this.setData({ loading: true });
    try {
      const res = await app.request({
        url: '/mall/after-sale/detail/' + id + '?userId=' + userId
      });
      if (res && res.code === 200 && res.data) {
        this.setData({ detail: res.data });
        wx.setNavigationBarTitle({ title: '售后单 ' + (res.data.afterSaleNo || '').slice(-6) });
      } else {
        wx.showToast({ title: (res && res.message) || '加载失败', icon: 'none' });
      }
    } catch (e) {
      wx.showToast({ title: '网络异常', icon: 'none' });
    } finally {
      this.setData({ loading: false });
    }
  },

  // 撤销售后申请（仅待审核状态可操作）
  cancelAfterSale() {
    wx.showModal({
      title: '撤销申请',
      content: '确定要撤销该售后申请吗？',
      success: async (r) => {
        if (!r.confirm) return;
        const userId = wx.getStorageSync('userId');
        this.setData({ cancelling: true });
        wx.showLoading({ title: '处理中...' });
        try {
          const res = await app.request({
            url: '/mall/after-sale/cancel/' + this.data.afterSaleId + '?userId=' + userId,
            method: 'PUT'
          });
          if (res && res.code === 200) {
            wx.showToast({ title: '已撤销', icon: 'success' });
            setTimeout(() => this.loadDetail(this.data.afterSaleId), 800);
          } else {
            wx.showToast({ title: (res && res.message) || '撤销失败', icon: 'none' });
          }
        } catch (e) {
          wx.showToast({ title: '操作失败', icon: 'none' });
        } finally {
          wx.hideLoading();
          this.setData({ cancelling: false });
        }
      }
    });
  },

  // 查看关联订单
  goOrder() {
    if (this.data.detail && this.data.detail.orderNo) {
      wx.navigateTo({ url: '/pages/order/detail?orderNo=' + this.data.detail.orderNo });
    }
  },

  // 预览凭证图片
  previewProof(e) {
    const index = e.currentTarget.dataset.index;
    const images = this.data.detail && this.data.detail.proofImages;
    if (images && images.length > 0) {
      wx.previewImage({ current: images[index], urls: images });
    }
  }
});

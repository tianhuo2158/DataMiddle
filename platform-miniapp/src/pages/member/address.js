// pages/member/address.js
const app = getApp();

Page({
  data: {
    addresses: [],
    loading: true,
    isSelect: false
  },

  onLoad(options) {
    this.setData({ isSelect: !!options.select });
    this.loadAddresses();
  },

  onShow() {
    this.loadAddresses();
  },

  async loadAddresses() {
    this.setData({ loading: true });
    try {
      const res = await app.request({ url: '/mall/member/address/list' });
      if (res && res.code === 200) {
        this.setData({ addresses: res.data || [] });
      }
    } catch (e) {} finally {
      this.setData({ loading: false });
    }
  },

  noop() {},

  selectAddress(e) {
    if (!this.data.isSelect) return;
    const addr = e.currentTarget.dataset.addr;
    // 存储选中地址供 checkout 页读取
    const pages = getCurrentPages();
    const prevPage = pages[pages.length - 2];
    if (prevPage && prevPage.setData) {
      prevPage.setData({ selectedAddr: addr });
    }
    wx.navigateBack();
  },

  addAddress() {
    wx.navigateTo({ url: '/pages/member/address-edit' });
  },

  editAddress(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: '/pages/member/address-edit?id=' + id });
  },

  async setDefault(e) {
    const id = e.currentTarget.dataset.id;
    wx.showLoading({ title: '设置中...' });
    try {
      const res = await app.request({ url: '/mall/member/address/' + id + '/set-default', method: 'PUT' });
      if (res && res.code === 200) {
        wx.showToast({ title: '已设为默认', icon: 'success' });
        this.loadAddresses();
      } else {
        wx.showToast({ title: (res && res.message) || '设置失败', icon: 'none' });
      }
    } catch (e) {
      wx.showToast({ title: '操作失败', icon: 'none' });
    } finally {
      wx.hideLoading();
    }
  },

  deleteAddress(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '删除地址',
      content: '确定删除该收货地址吗？',
      success: async (r) => {
        if (!r.confirm) return;
        wx.showLoading({ title: '删除中...' });
        try {
          const res = await app.request({ url: '/mall/member/address/' + id, method: 'DELETE' });
          if (res && res.code === 200) {
            wx.showToast({ title: '已删除', icon: 'success' });
            this.loadAddresses();
          } else {
            wx.showToast({ title: (res && res.message) || '删除失败', icon: 'none' });
          }
        } catch (err) {
          wx.showToast({ title: '操作失败', icon: 'none' });
        } finally {
          wx.hideLoading();
        }
      }
    });
  }
});

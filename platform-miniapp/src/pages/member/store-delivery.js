const app = getApp();
Page({
  data: { deliveryList: [], loading: false },
  onLoad() { this.loadDeliveryList(); },
  async loadDeliveryList() {
    this.setData({ loading: true });
    try {
      const res = await app.request({ url: '/mall/store-delivery/my-list', method: 'GET' });
      if (res && res.code === 200) this.setData({ deliveryList: res.data || [] });
    } catch (e) {
      this.setData({ deliveryList: [] });
    } finally {
      this.setData({ loading: false });
    }
  },
  applyDelivery() {
    wx.showModal({
      title: '到店配送',
      content: '请先选择需要购买的商品，下单时选择"到店自提"配送方式即可。',
      confirmText: '去选商品',
      cancelText: '取消',
      success: (res) => {
        if (res.confirm) {
          wx.switchTab({ url: '/pages/category/index' });
        }
      }
    });
  }
});

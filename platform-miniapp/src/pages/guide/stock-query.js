const app = getApp();

Page({
  data: {
    keyword: '',
    products: [],
    loading: false,
    hasMore: false,
    pageNum: 1,
    pageSize: 15,
    // 库存详情弹窗
    showDetail: false,
    detail: null,
    detailLoading: false
  },

  onLoad() {
    this.loadProducts(true);
  },

  onKeywordInput(e) {
    this.setData({ keyword: e.detail.value });
  },

  onSearch() {
    this.setData({ pageNum: 1, products: [], hasMore: false });
    this.loadProducts(true);
  },

  onClear() {
    this.setData({ keyword: '', pageNum: 1, products: [], hasMore: false });
    this.loadProducts(true);
  },

  async loadProducts(reset) {
    if (this.data.loading) return;
    const page = reset ? 1 : this.data.pageNum;
    this.setData({ loading: true });
    try {
      let url = `/masterdata/product/page?current=${page}&size=${this.data.pageSize}&status=1`;
      if (this.data.keyword) url += `&productName=${encodeURIComponent(this.data.keyword)}`;
      const res = await app.request({ url, showLoading: false });
      if (res && res.code === 200) {
        const records = (res.data && res.data.records) || [];
        const total = (res.data && res.data.total) || 0;
        const list = reset ? records : [...this.data.products, ...records];
        this.setData({
          products: list,
          pageNum: page + 1,
          hasMore: list.length < total
        });
      }
    } catch (e) {
      console.error(e);
    } finally {
      this.setData({ loading: false });
    }
  },

  loadMore() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadProducts(false);
    }
  },

  async viewStock(e) {
    const product = e.currentTarget.dataset.product;
    this.setData({ showDetail: true, detailLoading: true, detail: null });
    try {
      const res = await app.request({
        url: `/inventory/stock/page?productId=${product.id}&current=1&size=50`,
        showLoading: false
      });
      if (res && res.code === 200) {
        const records = (res.data && res.data.records) || [];
        // 汇总所有仓库数据
        let totalAvailable = 0, totalLocked = 0, totalQty = 0;
        const warehouseList = records.map(r => {
          totalAvailable += Number(r.availableQty || 0);
          totalLocked += Number(r.lockedQty || 0);
          totalQty += Number(r.availableQty || 0) + Number(r.lockedQty || 0);
          const qty = Number(r.availableQty || 0);
          let statusCls = 'status-normal';
          let statusTxt = '充足';
          if (qty <= 0) { statusCls = 'status-empty'; statusTxt = '缺货'; }
          else if (qty <= 10) { statusCls = 'status-low'; statusTxt = '库存紧张'; }
          return {
            warehouseName: r.warehouseName || '默认仓库',
            availableQty: Number(r.availableQty || 0),
            lockedQty: Number(r.lockedQty || 0),
            statusCls,
            statusTxt
          };
        });
        let overallCls = 'status-normal';
        let overallTxt = '库存充足';
        if (totalAvailable <= 0) { overallCls = 'status-empty'; overallTxt = '缺货'; }
        else if (totalAvailable <= 10) { overallCls = 'status-low'; overallTxt = '库存紧张'; }
        this.setData({
          detail: {
            productName: product.productName,
            productCode: product.productCode || '',
            totalAvailable,
            totalLocked,
            totalQty,
            overallCls,
            overallTxt,
            warehouseList
          }
        });
      } else {
        // 接口不通时显示暂无库存信息
        this.setData({
          detail: {
            productName: product.productName,
            productCode: product.productCode || '',
            totalAvailable: 0,
            totalLocked: 0,
            totalQty: 0,
            overallCls: 'status-empty',
            overallTxt: '暂无数据',
            warehouseList: []
          }
        });
      }
    } catch (e) {
      wx.showToast({ title: '查询失败', icon: 'none' });
    } finally {
      this.setData({ detailLoading: false });
    }
  },

  closeDetail() {
    this.setData({ showDetail: false, detail: null });
  },

  // 通知补货
  notifyReplenish() {
    wx.showModal({
      title: '申请补货',
      content: '是否提交该商品的补货申请？',
      confirmText: '确认',
      cancelText: '取消',
      success: (res) => {
        if (res.confirm) {
          wx.showToast({ title: '申请已提交', icon: 'success' });
          this.setData({ showDetail: false });
        }
      }
    });
  }
});

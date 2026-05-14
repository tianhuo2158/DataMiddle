const app = getApp();

Page({
  data: {
    staffId: null,
    staffName: '',
    keyword: '',
    products: [],
    loading: false,
    pageNum: 1,
    pageSize: 15,
    hasMore: false,
    showPreview: false,
    selected: null
  },

  onLoad: function(options) {
    var guideInfo = wx.getStorageSync('guideInfo') || {};
    this.setData({
      staffId: guideInfo.staffId || options.staffId || null,
      staffName: guideInfo.staffName || '导购员',
      staffInitial: (guideInfo.staffName || '导')[0]
    });
    this.loadProducts(true);
  },

  onKeywordInput: function(e) {
    this.setData({ keyword: e.detail.value });
  },

  onSearch: function() {
    this.setData({ pageNum: 1, products: [] });
    this.loadProducts(true);
  },

  onClearKeyword: function() {
    this.setData({ keyword: '', pageNum: 1, products: [] });
    this.loadProducts(true);
  },

  loadProducts: function(reset) {
    if (this.data.loading) return;
    var self = this;
    var page = reset ? 1 : this.data.pageNum;
    this.setData({ loading: true });
    var url = '/masterdata/product/page?current=' + page + '&size=' + this.data.pageSize + '&status=1';
    if (this.data.keyword) url += '&productName=' + encodeURIComponent(this.data.keyword);
    app.request({ url: url, showLoading: false }).then(function(res) {
      if (res && res.code === 200) {
        var records = (res.data && res.data.records) || [];
        var total = (res.data && res.data.total) || 0;
        var list = reset ? records : self.data.products.concat(records);
        self.setData({ products: list, pageNum: page + 1, hasMore: list.length < total });
      }
      self.setData({ loading: false });
    }).catch(function() {
      self.setData({ loading: false });
    });
  },

  loadMore: function() {
    if (this.data.hasMore && !this.data.loading) this.loadProducts(false);
  },

  selectProduct: function(e) {
    var p = e.currentTarget.dataset.product;
    this.setData({
      showPreview: true,
      selected: {
        id: p.id,
        productName: p.productName,
        salePriceStr: parseFloat(p.salePrice || 0).toFixed(2),
        productCode: p.productCode || '',
        image: p.mainImage || ''
      }
    });
  },

  closePreview: function() {
    this.setData({ showPreview: false, selected: null });
  },

  onShareAppMessage: function() {
    var p = this.data.selected;
    var staffId = this.data.staffId;
    var staffName = this.data.staffName;
    if (!p) return {};
    return {
      title: p.productName + ' - ' + staffName + ' 为您推荐',
      path: '/pages/product/detail?id=' + p.id + '&from=guide&staffId=' + staffId,
      imageUrl: p.image || ''
    };
  },

  shareToFriend: function() {
    wx.showShareMenu({ withShareTicket: true, menus: ['shareAppMessage'] });
    wx.showToast({ title: '点击右上角分享', icon: 'none', duration: 2000 });
    this.setData({ showPreview: false });
  },

  copyShareText: function() {
    var p = this.data.selected;
    var staffName = this.data.staffName;
    if (!p) return;
    var text = '【导购推荐】' + p.productName + ' 仅售¥' + p.salePriceStr + '，' + staffName + ' 为您专属推荐，点击链接立即查看~';
    wx.setClipboardData({
      data: text,
      success: function() { wx.showToast({ title: '复制成功', icon: 'success' }); }
    });
  },

  goToDetail: function() {
    var p = this.data.selected;
    if (!p) return;
    this.setData({ showPreview: false });
    wx.navigateTo({ url: '/pages/product/detail?id=' + p.id + '&from=guide&staffId=' + this.data.staffId });
  }
});

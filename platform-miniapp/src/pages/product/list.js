const app = getApp();

Page({
  data: {
    products: [],
    categories: [],
    activeCat: '',
    activeDelivery: 'nation',  // 'nation' | 'local' | 'store'
    activeTag: '',
    locationText: '新疆乌鲁木齐市天山区解放路100号',
    tagCategories: [
      { id: 'gift',  name: '送礼精选' },
      { id: 'elder', name: '老人偏爱' },
      { id: 'kids',  name: '儿童精选' },
      { id: 'bbq',   name: '烧烤系列' },
      { id: 'veg',   name: '有机蔬菜' },
      { id: 'fresh', name: '新鲜直达' },
      { id: 'hot',   name: '热销爆款' },
    ],
    pageNum: 1,
    pageSize: 20,
    hasMore: true,
    loading: false
  },

  onLoad() {
    this.loadCategories();
    this.loadProducts(true);
  },

  onPullDownRefresh() {
    this.loadProducts(true).then(() => wx.stopPullDownRefresh());
  },

  async loadCategories() {
    const typeMap = {
      'NORMAL': '普通商品',
      'FRESH': '冷鲜羊肉',
      'FROZEN': '冷冻羊肉',
      'GIFT': '礼盒',
      'ELECTRONICS': '其他',
    };
    // 默认兜底分类，网络失败时也能显示
    const defaultCats = [
      { id: 'FRESH', name: '冷鲜羊肉' },
      { id: 'FROZEN', name: '冷冻羊肉' },
      { id: 'GIFT', name: '礼盒' },
      { id: 'NORMAL', name: '普通商品' },
    ];
    try {
      const res = await app.request({ url: '/masterdata/product/statistics/type' });
      if (res && res.code === 200 && res.data && Object.keys(res.data).length > 0) {
        const cats = Object.keys(res.data).map(key => ({
          id: key,
          name: typeMap[key] || key
        }));
        this.setData({ categories: cats });
      } else {
        this.setData({ categories: defaultCats });
      }
    } catch (e) {
      this.setData({ categories: defaultCats });
    }
  },

  async loadProducts(reset) {
    if (this.data.loading) return;
    const current = reset ? 1 : this.data.pageNum;
    this.setData({ loading: true });
    try {
      let url = `/masterdata/product/page?current=${current}&size=${this.data.pageSize}&status=1`;
      if (this.data.activeCat) url += `&productType=${this.data.activeCat}`;
      const res = await app.request({ url });
      if (res && res.code === 200) {
        const records = (res.data && res.data.records) || [];
        const total = (res.data && res.data.total) || 0;
        const list = reset ? records : [...this.data.products, ...records];
        this.setData({
          products: list,
          pageNum: current + 1,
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

  setCat(e) {
    const id = e.currentTarget.dataset.id;
    if (id === this.data.activeCat) return;
    this.setData({ activeCat: id, products: [], pageNum: 1, hasMore: true });
    this.loadProducts(true);
  },

  setDelivery(e) {
    const type = e.currentTarget.dataset.type;
    if (type === this.data.activeDelivery) return;
    this.setData({ activeDelivery: type, products: [], pageNum: 1, hasMore: true });
    this.loadProducts(true);
  },

  setTag(e) {
    const id = e.currentTarget.dataset.id;
    const newId = id === this.data.activeTag ? '' : id;
    this.setData({ activeTag: newId, activeCat: '', products: [], pageNum: 1, hasMore: true });
    this.loadProducts(true);
  },

  goLocation() {
    wx.showToast({ title: '位置选择功能即将上线', icon: 'none' });
  },

  goSearch() {
    wx.navigateTo({ url: '/pages/search/index' });
  },

  goDetail(e) {
    wx.navigateTo({ url: '/pages/product/detail?id=' + e.currentTarget.dataset.id });
  },

  async addToCart(e) {
    const token = wx.getStorageSync('token');
    if (!token) {
      wx.navigateTo({ url: '/pages/login/login' });
      return;
    }
    const id = e.currentTarget.dataset.id;
    try {
      const res = await app.request({
        url: '/mall/cart/add',
        method: 'POST',
        data: { productId: id, quantity: 1 }
      });
      if (res && res.code === 200) {
        wx.showToast({ title: '已加入购物车', icon: 'success' });
      } else {
        wx.showToast({ title: (res && res.message) || '加购失败', icon: 'none' });
      }
    } catch (e) {
      wx.showToast({ title: '网络错误', icon: 'none' });
    }
  }
});

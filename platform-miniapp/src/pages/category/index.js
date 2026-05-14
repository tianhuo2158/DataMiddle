// pages/category/index.js
const app = getApp();

const DEFAULT_TOPICS = [
  { id: 'gift',  name: '送礼精选', categoryTag: 'gift' },
  { id: 'elder', name: '老人偏爱', categoryTag: 'elder' },
  { id: 'kids',  name: '儿童精选', categoryTag: 'child' },
  { id: 'bbq',   name: '烧烤系列', categoryTag: 'bbq' },
  { id: 'veg',   name: '有机蔬菜', categoryTag: 'organic' },
  { id: 'fresh', name: '新鲜直达', categoryTag: 'fresh' },
  { id: 'hot',   name: '热销爆款', categoryTag: 'hot' }
];

const MOCK_CATEGORIES = [
  {
    id: 'c1', categoryName: '冷鲜北疆羊肉称重品', children: [],
    mockProducts: [
      { id: 'm1', productName: '冷鲜羔羊腿', specification: '约1.2kg/条', salePrice: 128, tagLabel: '热销', mainImage: '' },
      { id: 'm2', productName: '精品羊排骨', specification: '约800g/份', salePrice: 89, tagLabel: '新品', mainImage: '' }
    ]
  },
  {
    id: 'c2', categoryName: '冷鲜北疆羊肉称标品', children: [],
    mockProducts: [
      { id: 'm3', productName: '嫩肩胛肉', specification: '约500g/份', salePrice: 56, mainImage: '' },
      { id: 'm4', productName: '羊里脊肉', specification: '约300g/份', salePrice: 68, tagLabel: '精选', mainImage: '' }
    ]
  },
  {
    id: 'c3', categoryName: '冷冻精品胴俐类', children: [],
    mockProducts: [
      { id: 'm5', productName: '冷冻整只羔羊', specification: '约8-10kg/只', salePrice: 680, tagLabel: '整只', mainImage: '' }
    ]
  },
  {
    id: 'c4', categoryName: '冷冻精品羯羊类', children: [],
    mockProducts: [
      { id: 'm6', productName: '速冻羊肉片', specification: '500g/袋', salePrice: 45, tagLabel: '火锅', mainImage: '' }
    ]
  },
  {
    id: 'c5', categoryName: '冷冻精品乳羔羊类', children: [],
    mockProducts: [
      { id: 'm7', productName: '乳羔羊全羊礼盒', specification: '约4-5kg/只', salePrice: 398, tagLabel: '礼盒', mainImage: '' }
    ]
  }
];

function formatProduct(p) {
  const price = parseFloat(p.salePrice || p.price || 0);
  const str = price.toFixed(2);
  const parts = str.split('.');
  return Object.assign({}, p, { priceInt: parts[0], priceDec: parts[1] || '00' });
}

Page({
  data: {
    deliveryMode: 'national',
    locationText: '新疆乌鲁木齐市天山区解放路100号',
    storeName: '',
    topicList: DEFAULT_TOPICS,
    activeTag: '',
    categoryList: [],
    productList: [],
    activeCategoryIndex: -1,
    activeCategoryId: null,
    activeCategoryName: '',
    pageNum: 1,
    pageSize: 20,
    hasMore: true,
    loading: false,
    useMock: false
  },

  onLoad(options) {
    this.targetCategoryId = options.categoryId || null;
    this._loadLocation();
    this._loadTopics();
    this._loadCategories();
  },

  onShow() {
    // 从门店切换页回来时刷新门店名
    const storeCfg = wx.getStorageSync('currentStoreConfig');
    if (storeCfg && storeCfg.storeName) {
      app.globalData.storeConfig = storeCfg;
      this.setData({ storeName: storeCfg.storeName, locationText: storeCfg.storeName });
    }
  },

  onPullDownRefresh() {
    this._refresh();
    wx.stopPullDownRefresh();
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this._loadProducts(this.data.activeCategoryId, this.data.pageNum + 1, false);
    }
  },

  // ===== 定位 =====
  _loadLocation() {
    const saved = wx.getStorageSync('userLocation');
    const storeCfg = wx.getStorageSync('currentStoreConfig');
    if (storeCfg && storeCfg.storeName) {
      app.globalData.storeConfig = storeCfg;
    }
    const cfg = app.globalData.storeConfig || {};
    const locText = saved || cfg.storeName || '新疆乌鲁木齐';
    this.setData({ locationText: locText, storeName: cfg.storeName || '' });
  },

  chooseLocation() {
    wx.showActionSheet({
      itemList: ['切换门店', '选择配送地址'],
      success: (r) => {
        if (r.tapIndex === 0) {
          wx.navigateTo({ url: '/pages/store/switch' });
        } else {
          wx.chooseLocation({
            success: (res) => {
              const text = res.name || res.address || '当前位置';
              wx.setStorageSync('userLocation', text);
              this.setData({ locationText: text });
            },
            fail: () => {}
          });
        }
      }
    });
  },

  // ===== 配送模式 =====
  switchMode(e) {
    const mode = e.currentTarget.dataset.mode;
    if (mode === this.data.deliveryMode) return;
    this.setData({ deliveryMode: mode, productList: [], pageNum: 1, hasMore: true });
    if (!this.data.useMock && this.data.activeCategoryId) {
      this._loadProducts(this.data.activeCategoryId, 1, true);
    }
  },

  // ===== 专题标签 =====
  async _loadTopics() {
    try {
      const res = await app.request({ url: '/mall/topic/list', method: 'GET', silent: true });
      if (res && res.code === 200 && res.data && res.data.length > 0) {
        this.setData({ topicList: res.data });
      }
    } catch (e) {}
  },

  onTopicTap(e) {
    const topic = e.currentTarget.dataset.topic;
    const newTag = this.data.activeTag === topic.id ? '' : topic.id;
    this.setData({ activeTag: newTag });
    wx.showToast({ title: topic.name, icon: 'none', duration: 800 });
  },

  // ===== 分类 =====
  async _loadCategories() {
    try {
      const res = await app.request({ url: '/masterdata/product-category/tree', method: 'GET', silent: true });
      if (res && res.code === 200 && res.data && res.data.length > 0) {
        const list = res.data;
        this.setData({ categoryList: list, useMock: false });
        let initIndex = 0;
        if (this.targetCategoryId) {
          const idx = list.findIndex(c => String(c.id) === String(this.targetCategoryId));
          if (idx >= 0) initIndex = idx;
        }
        this._selectCategory(initIndex, list[initIndex]);
      } else {
        this._useMock();
      }
    } catch (e) {
      this._useMock();
    }
  },

  _useMock() {
    this.setData({ categoryList: MOCK_CATEGORIES, useMock: true });
    this._selectCategory(0, MOCK_CATEGORIES[0]);
  },

  _selectCategory(index, category) {
    if (!category) return;
    this.setData({
      activeCategoryIndex: index,
      activeCategoryId: category.id,
      activeCategoryName: category.categoryName || '',
      productList: [], pageNum: 1, hasMore: true
    });
    if (this.data.useMock) {
      const products = (category.mockProducts || []).map(formatProduct);
      this.setData({ productList: products, hasMore: false });
    } else {
      this._loadProducts(category.id, 1, true);
    }
  },

  onCategoryTap(e) {
    const index = parseInt(e.currentTarget.dataset.index);
    if (index === -1) {
      // 全部
      this.setData({
        activeCategoryIndex: -1, activeCategoryId: null,
        activeCategoryName: '', productList: [], pageNum: 1, hasMore: true
      });
      this._loadProducts(null, 1, true);
      return;
    }
    const category = this.data.categoryList[index];
    if (category && index !== this.data.activeCategoryIndex) {
      this._selectCategory(index, category);
    }
  },

  // ===== 商品 =====
  async _loadProducts(categoryId, pageNum, reset) {
    if (this.data.loading) return;
    this.setData({ loading: true });
    try {
      let url = '/masterdata/product/page?current=' + pageNum + '&size=' + this.data.pageSize + '&status=1';
      if (categoryId) url += '&categoryId=' + categoryId;
      const res = await app.request({ url, method: 'GET' });
      if (res && res.code === 200 && res.data) {
        const records = (res.data.records || res.data.list || []).map(formatProduct);
        const total = res.data.total || records.length;
        const newList = reset ? records : this.data.productList.concat(records);
        this.setData({ productList: newList, pageNum, hasMore: newList.length < total });
        if (newList.length === 0 && reset && this.data.useMock) {
          this._fillMock();
        }
      }
    } catch (e) {
      if (reset) this._fillMock();
    } finally {
      this.setData({ loading: false });
    }
  },

  _fillMock() {
    const idx = Math.max(0, this.data.activeCategoryIndex);
    const mock = MOCK_CATEGORIES[idx] || MOCK_CATEGORIES[0];
    this.setData({ productList: (mock.mockProducts || []).map(formatProduct), hasMore: false });
  },

  _refresh() {
    this.setData({ productList: [], pageNum: 1, hasMore: true });
    if (this.data.useMock) {
      const cat = this.data.categoryList[Math.max(0, this.data.activeCategoryIndex)];
      if (cat) this._selectCategory(this.data.activeCategoryIndex, cat);
    } else {
      this._loadProducts(this.data.activeCategoryId, 1, true);
    }
  },

  // ===== 跳转 =====
  goSearch() {
    wx.navigateTo({ url: '/pages/search/index' });
  },

  goProductDetail(e) {
    const id = e.currentTarget.dataset.id;
    if (String(id).startsWith('m')) {
      wx.navigateTo({ url: '/pages/product/detail?id=' + id + '&demo=1' });
      return;
    }
    wx.navigateTo({ url: '/pages/product/detail?id=' + id });
  },

  addToCart(e) {
    const product = e.currentTarget.dataset.product;
    if (String(product.id).startsWith('m')) {
      wx.showToast({ title: '演示商品，请连接服务器后使用', icon: 'none', duration: 2000 });
      return;
    }
    if (!wx.getStorageSync('token')) {
      wx.navigateTo({ url: '/pages/login/login' });
      return;
    }
    app.request({
      url: '/mall/cart/add', method: 'POST',
      data: { productId: product.id, quantity: 1 }
    }).then(res => {
      if (res && res.code === 200) {
        wx.showToast({ title: '已加入购物车', icon: 'success', duration: 1000 });
      }
    }).catch(() => {});
  }
});

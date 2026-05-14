const app = getApp();
const tracker = require('../../utils/behaviorTracker');

// 热搜词（固定）
const HOT_WORDS = ['羊肉', '牛肉', '礼盒', '手抓饭', '新疆特产', '羊排', '牛排', '烧烤'];

Page({
  data: {
    keyword: '',
    results: [],
    history: [],
    hotWords: HOT_WORDS,
    searching: false,
    hasResult: false,
    empty: false,
    // 分页
    pageNum: 1,
    pageSize: 15,
    total: 0,
    hasMore: false,
    loadingMore: false,
    // 排序
    sortBy: 'default',
    sortOptions: [
      { label: '综合', value: 'default' },
      { label: '价格', value: 'price' },
      { label: '销量', value: 'sales' },
      { label: '最新', value: 'new' },
    ],
    sortAsc: true,
  },

  onLoad(o) {
    tracker.setPage('/pages/search/index');
    const h = wx.getStorageSync('searchHistory');
    this.setData({ history: h ? JSON.parse(h) : [] });
    if (o && o.kw) {
      this.setData({ keyword: o.kw });
      this.doSearch(true);
    }
  },

  onInput(e) { this.setData({ keyword: e.detail.value }); },

  onSearch() { this.doSearch(true); },

  async doSearch(reset) {
    const kw = this.data.keyword.trim();
    if (!kw) return;
    // 历史记录
    const h = [kw, ...this.data.history.filter(i => i !== kw)].slice(0, 10);
    wx.setStorageSync('searchHistory', JSON.stringify(h));

    // Track search behavior
    if (reset) tracker.search(kw);

    if (reset) {
      this.setData({ history: h, searching: true, results: [], pageNum: 1, hasMore: false, empty: false });
    } else {
      this.setData({ loadingMore: true });
    }

    const { pageNum, pageSize, sortBy, sortAsc } = reset
      ? { pageNum: 1, pageSize: this.data.pageSize, sortBy: this.data.sortBy, sortAsc: this.data.sortAsc }
      : this.data;

    try {
      let url = '/masterdata/product/page?current=' + pageNum + '&size=' + pageSize + '&keyword=' + encodeURIComponent(kw) + '&status=1';
      if (sortBy !== 'default') url += '&orderBy=' + sortBy + '&asc=' + sortAsc;

      const res = await app.request({ url });
      if (res && res.code === 200) {
        const records = (res.data && res.data.records) || res.data || [];
        const total = (res.data && res.data.total) || records.length;
        const formatted = this._formatList(records);
        const newList = reset ? formatted : [...this.data.results, ...formatted];
        this.setData({
          results: newList,
          total,
          hasMore: newList.length < total,
          hasResult: true,
          empty: newList.length === 0,
          pageNum: pageNum + 1
        });
      }
    } catch (e) {
      console.error(e);
    } finally {
      this.setData({ searching: false, loadingMore: false });
    }
  },

  _formatList(list) {
    return list.map(item => ({
      ...item,
      salePriceFmt: parseFloat(item.salePrice || 0).toFixed(2)
    }));
  },

  loadMore() {
    if (!this.data.hasMore || this.data.loadingMore) return;
    this.doSearch(false);
  },

  onReachBottom() {
    this.loadMore();
  },

  clearKeyword() { this.setData({ keyword: '', hasResult: false, results: [], empty: false }); },

  useHistory(e) {
    this.setData({ keyword: e.currentTarget.dataset.kw });
    this.doSearch(true);
  },

  clearHistory() {
    this.setData({ history: [] });
    wx.removeStorageSync('searchHistory');
  },

  useHot(e) {
    this.setData({ keyword: e.currentTarget.dataset.kw });
    this.doSearch(true);
  },

  switchSort(e) {
    const val = e.currentTarget.dataset.value;
    if (val === this.data.sortBy) {
      // 同一排序，切换升降序
      this.setData({ sortAsc: !this.data.sortAsc });
    } else {
      this.setData({ sortBy: val, sortAsc: true });
    }
    this.doSearch(true);
  },

  goDetail(e) {
    wx.navigateTo({ url: '/pages/product/detail?id=' + e.currentTarget.dataset.id });
  }
});

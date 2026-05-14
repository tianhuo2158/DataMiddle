// pages/video/index.js
const app = getApp();

Page({
  data: {
    activeCat: 'lamb',
    catTabs: [
      { id: 'lamb', name: '羊肉精选' },
      { id: 'beef', name: '牛肉精选' },
      { id: 'rice', name: '手抓饭系列' },
      { id: 'bbq', name: '烧烤系列' },
      { id: 'fresh', name: '新鲜直达' },
      { id: 'gift', name: '礼盒精选' },
    ],
    videoList: [],
    loading: false,
    hasMore: true,
    pageNum: 1,
    pageSize: 10,
  },

  onLoad() {
    this.loadVideos(true);
  },

  setCat(e) {
    const id = e.currentTarget.dataset.id;
    if (id === this.data.activeCat) return;
    this.setData({ activeCat: id, videoList: [], pageNum: 1, hasMore: true });
    this.loadVideos(true);
  },

  async loadVideos(reset) {
    if (this.data.loading) return;
    this.setData({ loading: true });
    const { activeCat, pageNum, pageSize } = this.data;
    try {
      const res = await app.request({
        url: '/mall/video/list?category=' + activeCat + '&pageNum=' + pageNum + '&pageSize=' + pageSize
      });
      if (res && res.code === 200) {
        const list = (res.data && res.data.records) || res.data || [];
        const total = (res.data && res.data.total) || list.length;
        const formatted = this._formatVideoList(list);
        const videoList = reset ? formatted : [...this.data.videoList, ...formatted];
        this.setData({
          videoList,
          hasMore: videoList.length < total,
          pageNum: pageNum + 1,
          loading: false
        });
        return;
      }
    } catch (e) {
      console.log('Video API not ready, using mock data');
    }
    // 降级使用本地模拟数据
    const mockData = this._formatVideoList(this.getMockVideos(activeCat));
    this.setData({ videoList: mockData, hasMore: false, loading: false });
  },

  _formatVideoList(list) {
    return list.map(item => ({
      ...item,
      priceFmt: parseFloat(item.price || 0).toFixed(2)
    }));
  },

  getMockVideos(cat) {
    const map = {
      lamb: [
        { id: 1, title: '乳羔羊全羊', cover: '', price: '720.39', url: '' },
        { id: 2, title: '新疆羔羊', cover: '', price: '720.39', url: '' },
        { id: 3, title: '小巴依新疆羊肉涮片', cover: '', price: '5.8', url: '' },
        { id: 4, title: '羔羊胴体', cover: '', price: '79.8', url: '' },
      ],
      beef: [
        { id: 5, title: '和牛牛排精选', cover: '', price: '128.00', url: '' },
        { id: 6, title: '牛腩新鲜直达', cover: '', price: '68.00', url: '' },
      ],
      rice: [
        { id: 7, title: '新疆手抓饭套餐', cover: '', price: '38.00', url: '' },
      ],
      bbq: [
        { id: 8, title: '烧烤羊肉串', cover: '', price: '15.00', url: '' },
        { id: 9, title: '整只烤羊', cover: '', price: '880.00', url: '' },
      ],
      fresh: [],
      gift: [
        { id: 10, title: '中秋礼盒套装', cover: '', price: '299.00', url: '' },
      ],
    };
    return map[cat] || [];
  },

  loadMore() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadVideos(false);
    }
  },

  goSearch() {
    wx.navigateTo({ url: '/pages/search/index' });
  },

  playVideo(e) {
    const url = e.currentTarget.dataset.url;
    if (!url) {
      wx.showToast({ title: '视频正在准备中', icon: 'none' });
      return;
    }
    wx.navigateTo({ url: '/pages/video/player?url=' + encodeURIComponent(url) });
  },

  onShareAppMessage() {
    return { title: '小巴依 — 视频', path: '/pages/video/index' };
  }
});

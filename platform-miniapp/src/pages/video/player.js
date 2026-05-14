// pages/video/player.js
const app = getApp();

Page({
  data: {
    videoUrl: '',
    videoInfo: null,   // 从后端加载的视频详情
    loading: true,
    playing: false,
    muted: false,
    fullscreen: false,
    // 相关推荐
    relatedList: [],
    // 点赞/收藏状态
    liked: false,
    collected: false,
    likeCount: 0,
  },

  onLoad(options) {
    const url = options.url ? decodeURIComponent(options.url) : '';
    const videoId = options.id || '';
    this.videoId = videoId;

    this.setData({ videoUrl: url });

    if (videoId) {
      this.loadVideoInfo(videoId);
    } else if (url) {
      // 直接播放传入的URL
      this.setData({
        loading: false,
        videoInfo: {
          title: options.title ? decodeURIComponent(options.title) : '视频播放',
          desc: '',
          likeCount: 0,
          viewCount: 0,
        }
      });
      this.loadRelated('');
    } else {
      wx.showToast({ title: '视频不存在', icon: 'none' });
      setTimeout(() => wx.navigateBack(), 1500);
    }
  },

  onUnload() {
    // 退出时暂停视频，避免后台播放
    if (this.videoCtx) {
      this.videoCtx.pause();
    }
  },

  async loadVideoInfo(id) {
    try {
      const res = await app.request({ url: `/mall/video/${id}`, silent: true });
      if (res && res.code === 200 && res.data) {
        const info = res.data;
        this.setData({
          videoUrl: info.videoUrl || '',
          videoInfo: {
            title:      info.title || '视频',
            desc:       info.description || '',
            likeCount:  info.likeCount || 0,
            viewCount:  info.viewCount || 0,
            shareCount: info.shareCount || 0,
            category:   info.category || '',
            productId:  info.productId || null,
            productName: info.productName || '',
            productPrice: info.productPrice || 0,
            productImage: info.productImage || '',
          },
          liked:     info.liked || false,
          collected: info.collected || false,
          likeCount: info.likeCount || 0,
          loading: false
        });
        wx.setNavigationBarTitle({ title: info.title || '视频' });
        this.loadRelated(info.category || '');
      } else {
        this.setData({ loading: false });
      }
    } catch (e) {
      this.setData({ loading: false });
    }
  },

  async loadRelated(category) {
    try {
      const url = `/mall/video/list?category=${category}&pageNum=1&pageSize=6`;
      const res = await app.request({ url, silent: true });
      if (res && res.code === 200) {
        const list = ((res.data && res.data.records) || []).filter(v => v.id !== this.videoId);
        this.setData({ relatedList: list.slice(0, 5) });
      }
    } catch (e) {}
  },

  onVideoReady() {
    this.videoCtx = wx.createVideoContext('mainVideo', this);
    this.setData({ loading: false });
  },

  onVideoPlay() {
    this.setData({ playing: true });
  },

  onVideoPause() {
    this.setData({ playing: false });
  },

  onVideoEnded() {
    this.setData({ playing: false });
  },

  onVideoError(e) {
    wx.showToast({ title: '视频加载失败', icon: 'none' });
    this.setData({ loading: false });
  },

  onVideoFullscreenChange(e) {
    this.setData({ fullscreen: e.detail.fullScreen });
  },

  toggleMute() {
    this.setData({ muted: !this.data.muted });
  },

  // 点赞
  async onLike() {
    if (!wx.getStorageSync('token')) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }
    const newLiked = !this.data.liked;
    const delta = newLiked ? 1 : -1;
    this.setData({
      liked: newLiked,
      likeCount: Math.max(0, this.data.likeCount + delta)
    });
    try {
      await app.request({
        url: `/mall/video/${this.videoId}/like`,
        method: 'POST',
        data: { liked: newLiked },
        silent: true
      });
    } catch (e) {}
  },

  // 收藏
  async onCollect() {
    if (!wx.getStorageSync('token')) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }
    const newCollected = !this.data.collected;
    this.setData({ collected: newCollected });
    wx.showToast({ title: newCollected ? '已收藏' : '已取消收藏', icon: 'none' });
    try {
      await app.request({
        url: `/mall/video/${this.videoId}/collect`,
        method: 'POST',
        data: { collected: newCollected },
        silent: true
      });
    } catch (e) {}
  },

  // 分享
  onShareAppMessage() {
    const info = this.data.videoInfo;
    return {
      title: (info && info.title) || '精彩视频',
      path: '/pages/video/index'
    };
  },

  // 点击相关视频
  goRelated(e) {
    const item = e.currentTarget.dataset.item;
    if (!item) return;
    const url = `/pages/video/player?id=${item.id}&url=${encodeURIComponent(item.videoUrl || '')}&title=${encodeURIComponent(item.title || '')}`;
    wx.redirectTo({ url });
  },

  // 跳转商品详情
  goProduct(e) {
    const productId = e.currentTarget.dataset.id;
    if (!productId) return;
    wx.navigateTo({ url: `/pages/product/detail?id=${productId}` });
  },
});

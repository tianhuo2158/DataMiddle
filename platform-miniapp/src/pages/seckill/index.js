// pages/seckill/index.js
const app = getApp();

Page({
  data: {
    // 场次数据
    activeList: [],      // 进行中的场次
    upcomingList: [],    // 即将开始的场次
    currentActivity: null, // 当前选中场次
    products: [],        // 当前场次商品
    // 库存缓存 { activityId_productId: stock }
    stockMap: {},
    // 倒计时
    countdownText: '',
    countdownTimer: null,
    // 状态
    loading: true,
    ordering: false,
    // 下单弹窗
    showOrderModal: false,
    orderProduct: null,
    orderQuantity: 1,
  },

  onLoad() {
    this.loadData();
  },

  onUnload() {
    this.clearTimer();
  },

  onShow() {
    // 每次显示刷新库存
    if (this.data.currentActivity) {
      this.loadProducts(this.data.currentActivity.id);
    }
  },

  async loadData() {
    this.setData({ loading: true });
    try {
      const [activeRes, upcomingRes] = await Promise.all([
        app.request({ url: '/mall/seckill/active', silent: true }),
        app.request({ url: '/mall/seckill/upcoming', silent: true })
      ]);

      const activeList = (activeRes && activeRes.code === 200) ? (activeRes.data || []) : [];
      const upcomingList = (upcomingRes && upcomingRes.code === 200) ? (upcomingRes.data || []) : [];

      this.setData({ activeList, upcomingList, loading: false });

      // 默认选中第一个进行中的场次
      if (activeList.length > 0) {
        this.selectActivity(activeList[0]);
      } else if (upcomingList.length > 0) {
        // 无进行中场次，显示即将开始的倒计时
        this.selectActivity(upcomingList[0]);
      }
    } catch (e) {
      this.setData({ loading: false });
      wx.showToast({ title: '加载失败，请重试', icon: 'none' });
    }
  },

  async selectActivity(activity) {
    this.setData({ currentActivity: activity, products: [] });
    this.clearTimer();
    this.startCountdown(activity);
    await this.loadProducts(activity.id);
  },

  onSelectActivity(e) {
    const activityId = e.currentTarget.dataset.id;
    const all = [...this.data.activeList, ...this.data.upcomingList];
    const activity = all.find(a => a.id === activityId);
    if (activity) this.selectActivity(activity);
  },

  async loadProducts(activityId) {
    try {
      const res = await app.request({ url: '/mall/seckill/' + activityId + '/products', silent: true });
      if (res && res.code === 200) {
        const products = (res.data || []).map(p => ({
          ...p,
          stockPercent: p.activityStock > 0 ? Math.min(100, Math.floor(p.soldCount / p.activityStock * 100)) : 0
        }));
        this.setData({ products });
        // 异步加载每个商品的库存
        this.loadAllStocks(activityId, products);
      }
    } catch (e) {}
  },

  async loadAllStocks(activityId, products) {
    const stockMap = { ...this.data.stockMap };
    await Promise.all(products.map(async (p) => {
      try {
        const res = await app.request({
          url: '/mall/seckill/' + activityId + '/stock/' + p.productId,
          silent: true
        });
        if (res && res.code === 200) {
          stockMap[activityId + '_' + p.productId] = res.data;
        }
      } catch (e) {}
    }));
    this.setData({ stockMap });
  },

  getStock(activityId, productId) {
    return this.data.stockMap[activityId + '_' + productId];
  },

  // 倒计时
  startCountdown(activity) {
    const status = activity.status;
    const targetTime = status === 'ACTIVE'
      ? activity.seckillEndTime
      : activity.seckillStartTime;

    if (!targetTime) return;

    const tick = () => {
      const now = Date.now();
      const target = new Date(targetTime.replace('T', ' ')).getTime();
      const diff = Math.max(0, target - now);

      if (diff === 0) {
        this.setData({ countdownText: status === 'ACTIVE' ? '已结束' : '开始抢购' });
        this.clearTimer();
        // 自动刷新数据
        setTimeout(() => this.loadData(), 1500);
        return;
      }

      const h = Math.floor(diff / 3600000);
      const m = Math.floor((diff % 3600000) / 60000);
      const s = Math.floor((diff % 60000) / 1000);
      const pad = n => String(n).padStart(2, '0');
      const label = status === 'ACTIVE' ? '距结束' : '距开始';
      this.setData({
        countdownText: label + ' ' + pad(h) + ':' + pad(m) + ':' + pad(s)
      });
    };

    tick();
    this.countdownTimer = setInterval(tick, 1000);
  },

  clearTimer() {
    if (this.countdownTimer) {
      clearInterval(this.countdownTimer);
      this.countdownTimer = null;
    }
  },

  // 点击立即抢购
  onBuyTap(e) {
    const product = e.currentTarget.dataset.product;
    if (!product) return;

    const activityId = this.data.currentActivity && this.data.currentActivity.id;
    const stock = this.getStock(activityId, product.productId);

    if (this.data.currentActivity && this.data.currentActivity.status !== 'ACTIVE') {
      wx.showToast({ title: '活动尚未开始', icon: 'none' });
      return;
    }
    if (stock === 0) {
      wx.showToast({ title: '已售罄', icon: 'none' });
      return;
    }

    this.setData({ showOrderModal: true, orderProduct: product, orderQuantity: 1 });
  },

  closeOrderModal() {
    this.setData({ showOrderModal: false, orderProduct: null });
  },

  onQuantityMinus() {
    if (this.data.orderQuantity <= 1) return;
    this.setData({ orderQuantity: this.data.orderQuantity - 1 });
  },

  onQuantityPlus() {
    const product = this.data.orderProduct;
    const limit = product && product.limitPerUser > 0 ? product.limitPerUser : 99;
    if (this.data.orderQuantity >= limit) {
      wx.showToast({ title: '已达限购上限', icon: 'none' });
      return;
    }
    this.setData({ orderQuantity: this.data.orderQuantity + 1 });
  },

  async confirmOrder() {
    if (this.data.ordering) return;
    const product = this.data.orderProduct;
    const activity = this.data.currentActivity;
    if (!product || !activity) return;

    // 检查登录
    const token = wx.getStorageSync('token');
    if (!token) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      setTimeout(() => wx.navigateTo({ url: '/pages/login/login' }), 800);
      return;
    }

    this.setData({ ordering: true });
    wx.showLoading({ title: '抢购中...' });

    try {
      const res = await app.request({
        url: '/mall/seckill/order',
        method: 'POST',
        data: {
          activityId: activity.id,
          productId: product.productId,
          quantity: this.data.orderQuantity
        }
      });

      if (res && res.code === 200) {
        this.setData({ showOrderModal: false });
        wx.showToast({ title: '抢购成功！', icon: 'success' });
        // 刷新库存
        setTimeout(() => {
          this.loadProducts(activity.id);
          // 跳转订单列表
          wx.navigateTo({ url: '/pages/order/list' });
        }, 1200);
      } else {
        wx.showToast({ title: (res && res.message) || '抢购失败', icon: 'none' });
      }
    } catch (e) {
      wx.showToast({ title: '网络异常，请重试', icon: 'none' });
    } finally {
      wx.hideLoading();
      this.setData({ ordering: false });
    }
  }
});

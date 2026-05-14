// pages/group/index.js
const app = getApp();

Page({
  data: {
    // Tab
    activeTab: 'all',   // all | joining | finished
    tabList: [
      { key: 'all',      label: '全部' },
      { key: 'joining',  label: '拼团中' },
      { key: 'finished', label: '已结束' }
    ],

    // 活动列表
    groupList: [],
    loading: true,
    noMore: false,
    pageNum: 1,
    pageSize: 10,

    // 我的拼团
    myGroupList: [],
    showMyGroup: false,

    // 下单弹窗
    showModal: false,
    selectedActivity: null,
    quantity: 1,
    submitting: false,
  },

  onLoad() {
    this.loadData(true);
  },

  onShow() {
    // 每次进入刷新"我的拼团"角标
    this.loadMyGroups();
  },

  onPullDownRefresh() {
    this.loadData(true).then(() => wx.stopPullDownRefresh());
  },

  onReachBottom() {
    if (!this.data.noMore && !this.data.loading) {
      this.loadData(false);
    }
  },

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab;
    if (tab === this.data.activeTab) return;
    this.setData({ activeTab: tab, groupList: [], pageNum: 1, noMore: false });
    this.loadData(true);
  },

  async loadData(reset) {
    if (this.data.loading && !reset) return;
    const pageNum = reset ? 1 : this.data.pageNum;
    this.setData({ loading: true });

    try {
      const { activeTab } = this.data;
      const statusMap = { all: '', joining: 'ACTIVE', finished: 'ENDED,CANCELLED' };
      const statusParam = statusMap[activeTab] || '';
      const url = `/mall/group/activity/page?pageNum=${pageNum}&pageSize=${this.data.pageSize}${statusParam ? '&status=' + statusParam : ''}`;

      const res = await app.request({ url, silent: true });
      if (res && res.code === 200) {
        const records = (res.data && res.data.records) || (Array.isArray(res.data) ? res.data : []);
        const list = records.map(a => this._formatActivity(a));
        const noMore = list.length < this.data.pageSize;
        this.setData({
          groupList: reset ? list : [...this.data.groupList, ...list],
          pageNum: pageNum + 1,
          noMore,
          loading: false
        });
      } else {
        // 接口未开通时展示 mock 数据
        if (reset) {
          this.setData({ groupList: this._mockList(), loading: false, noMore: true });
        } else {
          this.setData({ loading: false, noMore: true });
        }
      }
    } catch (e) {
      if (reset) {
        this.setData({ groupList: this._mockList(), loading: false, noMore: true });
      } else {
        this.setData({ loading: false });
      }
    }
  },

  async loadMyGroups() {
    const userId = wx.getStorageSync('userId');
    if (!userId) return;
    try {
      const res = await app.request({ url: `/mall/group/my?userId=${userId}`, silent: true });
      if (res && res.code === 200) {
        const list = (res.data || []).map(o => this._formatMyGroup(o));
        this.setData({ myGroupList: list });
      }
    } catch (e) {}
  },

  _formatActivity(item) {
    const total = item.groupSize || 2;
    const current = item.currentMembers || 0;
    const remain = Math.max(0, total - current);
    const deadline = item.endTime ? item.endTime.substring(0, 16).replace('T', ' ') : '';
    return {
      id:           item.id,
      activityName: item.activityName || item.productName || '团购商品',
      productName:  item.productName  || '',
      productImage: item.productImage || '',
      groupPrice:   parseFloat(item.groupPrice   || 0).toFixed(2),
      originalPrice:parseFloat(item.originalPrice|| item.groupPrice || 0).toFixed(2),
      savePrice:    (Math.max(0, parseFloat(item.originalPrice || 0) - parseFloat(item.groupPrice || 0))).toFixed(2),
      groupSize:    total,
      currentMembers: current,
      remainMembers:  remain,
      progressPercent: total > 0 ? Math.min(100, Math.round(current / total * 100)) : 0,
      deadline,
      status:       item.status || 'ACTIVE',
      statusText:   item.status === 'ENDED' ? '已结束' : item.status === 'CANCELLED' ? '已取消' : '拼团中',
      isActive:     item.status === 'ACTIVE',
      tag:          item.tag || (remain === 1 ? '只差1人' : remain <= 3 ? '即将成团' : ''),
    };
  },

  _formatMyGroup(o) {
    return {
      id:           o.id,
      activityName: o.activityName || '团购商品',
      productImage: o.productImage || '',
      groupPrice:   parseFloat(o.groupPrice || 0).toFixed(2),
      groupSize:    o.groupSize || 2,
      currentMembers: o.currentMembers || 1,
      status:       o.status || 'ACTIVE',
      statusText:   { ACTIVE: '拼团中', SUCCESS: '拼团成功', FAILED: '已失败' }[o.status] || '拼团中',
      expireTime:   o.expireTime ? o.expireTime.substring(0, 16).replace('T', ' ') : '',
    };
  },

  _mockList() {
    return [
      {
        id: 'mock1',
        activityName: '新疆阿克苏苹果 20斤礼箱',
        productName: '阿克苏苹果',
        productImage: '',
        groupPrice: '89.90',
        originalPrice: '138.00',
        savePrice: '48.10',
        groupSize: 3,
        currentMembers: 2,
        remainMembers: 1,
        progressPercent: 67,
        deadline: '2026-05-01 23:59',
        status: 'ACTIVE',
        statusText: '拼团中',
        isActive: true,
        tag: '只差1人',
      },
      {
        id: 'mock2',
        activityName: '特级红枣 8A大枣 5斤装',
        productName: '特级红枣',
        productImage: '',
        groupPrice: '68.00',
        originalPrice: '99.00',
        savePrice: '31.00',
        groupSize: 5,
        currentMembers: 3,
        remainMembers: 2,
        progressPercent: 60,
        deadline: '2026-05-03 12:00',
        status: 'ACTIVE',
        statusText: '拼团中',
        isActive: true,
        tag: '即将成团',
      },
      {
        id: 'mock3',
        activityName: '黑枸杞 正品原产地 100g',
        productName: '黑枸杞',
        productImage: '',
        groupPrice: '128.00',
        originalPrice: '168.00',
        savePrice: '40.00',
        groupSize: 2,
        currentMembers: 1,
        remainMembers: 1,
        progressPercent: 50,
        deadline: '2026-05-05 18:00',
        status: 'ACTIVE',
        statusText: '拼团中',
        isActive: true,
        tag: '只差1人',
      },
    ];
  },

  // 点击参团
  onJoinTap(e) {
    const activity = e.currentTarget.dataset.activity;
    if (!activity || !activity.isActive) return;

    const token = wx.getStorageSync('token');
    if (!token) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      setTimeout(() => wx.navigateTo({ url: '/pages/login/login' }), 800);
      return;
    }
    this.setData({ showModal: true, selectedActivity: activity, quantity: 1, modalTotal: parseFloat(activity.groupPrice || 0).toFixed(2) });
  },

  closeModal() {
    this.setData({ showModal: false, selectedActivity: null });
  },

  onQtyMinus() {
    if (this.data.quantity <= 1) return;
    const qty = this.data.quantity - 1;
    const price = parseFloat(this.data.selectedActivity && this.data.selectedActivity.groupPrice || 0);
    this.setData({ quantity: qty, modalTotal: (price * qty).toFixed(2) });
  },

  onQtyPlus() {
    if (this.data.quantity >= 10) {
      wx.showToast({ title: '每人限购10件', icon: 'none' });
      return;
    }
    const qty = this.data.quantity + 1;
    const price = parseFloat(this.data.selectedActivity && this.data.selectedActivity.groupPrice || 0);
    this.setData({ quantity: qty, modalTotal: (price * qty).toFixed(2) });
  },

  async confirmJoin() {
    if (this.data.submitting) return;
    const { selectedActivity, quantity } = this.data;
    if (!selectedActivity) return;

    this.setData({ submitting: true });
    wx.showLoading({ title: '提交中...', mask: true });

    try {
      // 先创建拼团订单
      const orderRes = await app.request({
        url: '/mall/group/join',
        method: 'POST',
        data: { activityId: selectedActivity.id, quantity }
      });
      wx.hideLoading();

      if (orderRes && orderRes.code === 200 && orderRes.data) {
        const orderNo = orderRes.data.orderNo || orderRes.data;
        this.setData({ showModal: false });
        // 尝试拉起支付
        this._launchPay(orderNo);
        return;
      }

      // mock活动或接口未就绪时降级
      if (String(selectedActivity.id).startsWith('mock') || (orderRes && orderRes.code === 404)) {
        wx.showModal({
          title: '演示模式',
          content: '拼团下单成功（演示），是否前往订单列表？',
          confirmText: '查看订单',
          cancelText: '留在此页',
          success: (r) => {
            if (r.confirm) wx.navigateTo({ url: '/pages/order/list' });
          }
        });
        this.setData({ showModal: false });
      } else {
        wx.showToast({ title: (orderRes && orderRes.message) || '参团失败，请重试', icon: 'none' });
      }
    } catch (e) {
      wx.hideLoading();
      wx.showToast({ title: '网络异常，请重试', icon: 'none' });
    } finally {
      this.setData({ submitting: false });
    }
  },

  _launchPay(orderNo) {
    wx.showLoading({ title: '获取支付信息...', mask: true });
    app.request({ url: '/mall/order/pay/' + orderNo, method: 'POST' }).then(res => {
      wx.hideLoading();
      if (res && res.code === 200 && res.data) {
        const pay = res.data;
        wx.requestPayment({
          timeStamp: pay.timeStamp,
          nonceStr: pay.nonceStr,
          package: pay.packageValue || pay.package,
          signType: pay.signType || 'MD5',
          paySign: pay.paySign,
          success: () => {
            wx.showToast({ title: '支付成功，参团中！', icon: 'success' });
            setTimeout(() => { this.loadData(true); this.loadMyGroups(); }, 1500);
          },
          fail: (err) => {
            if (err.errMsg && err.errMsg.indexOf('cancel') !== -1) {
              wx.showToast({ title: '已取消支付', icon: 'none' });
            } else {
              wx.showToast({ title: '支付失败，请重试', icon: 'none' });
            }
          }
        });
      } else {
        // 无支付参数时直接跳订单
        wx.showToast({ title: '参团成功！', icon: 'success' });
        setTimeout(() => wx.navigateTo({ url: '/pages/order/list' }), 1200);
      }
    }).catch(() => {
      wx.hideLoading();
      wx.showToast({ title: '参团成功，支付请前往订单列表', icon: 'none', duration: 3000 });
    });
  },

  toggleMyGroup() {
    this.setData({ showMyGroup: !this.data.showMyGroup });
  },

  shareGroup(e) {
    const id = e.currentTarget.dataset.id;
    wx.showShareMenu({ withShareTicket: false });
    wx.showToast({ title: '可分享给朋友参团', icon: 'none' });
  },
});

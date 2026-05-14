// pages/member/message.js
const app = getApp();

Page({
  data: {
    activeTab: 0,
    tabs: [
      { label: '全部', value: '' },
      { label: '订单通知', value: 'ORDER' },
      { label: '促销活动', value: 'PROMO' },
      { label: '系统通知', value: 'SYSTEM' }
    ],
    messages: [],
    loading: true,
    refreshing: false,
    hasMore: true,
    current: 1,
    pageSize: 20,
    loadingMore: false,
    unreadCount: 0
  },

  onLoad() {
    this.loadMessages(true);
  },

  onShow() {
    this.loadUnreadCount();
  },

  onRefresh() {
    this.setData({ refreshing: true });
    this.loadMessages(true).finally(() => this.setData({ refreshing: false }));
  },

  onReachBottom() {
    this.loadMessages(false);
  },

  async loadUnreadCount() {
    try {
      const res = await app.request({ url: '/mall/message/unread-count', showLoading: false });
      if (res && res.code === 200) {
        this.setData({ unreadCount: res.data || 0 });
      }
    } catch (e) {}
  },

  async loadMessages(reset) {
    if (!reset && (!this.data.hasMore || this.data.loadingMore)) return;
    if (reset) {
      this.setData({ current: 1, hasMore: true, messages: [], loadingMore: false });
    } else {
      this.setData({ loadingMore: true });
    }
    const type = this.data.tabs[this.data.activeTab].value;
    try {
      const res = await app.request({
        url: `/mall/message/page?current=${this.data.current}&size=${this.data.pageSize}${type ? '&type=' + type : ''}`,
        showLoading: false
      });
      if (res && res.code === 200) {
        const list = (res.data && res.data.records) || res.data || [];
        const total = (res.data && res.data.total) || list.length;
        const messages = reset ? list : [...this.data.messages, ...list];
        this.setData({ messages, hasMore: messages.length < total, current: this.data.current + 1 });
      }
    } catch (e) {
      if (reset) this.setData({ messages: this._mockMessages(type) });
    } finally {
      this.setData({ loading: false, loadingMore: false });
    }
  },

  _mockMessages(type) {
    const all = [
      { id: 1, msgType: 'ORDER', title: '您的订单已发货', content: '您的订单 #ORD20260420001 已发货，预计3天内送达，请注意查收。', createTime: '2026-04-20 14:30:00', isRead: false },
      { id: 2, msgType: 'ORDER', title: '订单支付成功', content: '您已成功支付订单 #ORD20260418002，金额￥128.00，感谢您的购买！', createTime: '2026-04-18 10:15:00', isRead: true },
      { id: 3, msgType: 'PROMO', title: '五一大促即将开始', content: '五一黄金周，全场满200减30，满399减80！活动时间：5月1日-5月5日，记得收藏！', createTime: '2026-04-25 09:00:00', isRead: false },
      { id: 4, msgType: 'SYSTEM', title: '账户安全提醒', content: '您的账户于2026-04-20在新设备登录，如非本人操作，请及时修改密码。', createTime: '2026-04-20 08:00:00', isRead: true },
      { id: 5, msgType: 'PROMO', title: '会员积分即将过期', content: '您有1200积分将于2026-05-31到期，请及时使用，可在积分商城兑换心仪商品。', createTime: '2026-04-15 10:00:00', isRead: false }
    ];
    if (!type) return all;
    return all.filter(m => m.msgType === type);
  },

  switchTab(e) {
    const idx = e.currentTarget.dataset.idx;
    if (idx === this.data.activeTab) return;
    this.setData({ activeTab: idx });
    this.loadMessages(true);
  },

  async readMessage(e) {
    const { id, idx } = e.currentTarget.dataset;
    // 标记已读
    if (!this.data.messages[idx].isRead) {
      const messages = [...this.data.messages];
      messages[idx] = { ...messages[idx], isRead: true };
      this.setData({ messages });
      try {
        await app.request({ url: `/mall/message/read/${id}`, method: 'PUT', showLoading: false });
      } catch (e) {}
    }
    // 跳转相关页面
    const msg = this.data.messages[idx];
    if (msg.msgType === 'ORDER' && msg.targetId) {
      wx.navigateTo({ url: `/pages/order/detail?orderNo=${msg.targetId}` });
    }
  },

  async readAll() {
    wx.showModal({
      title: '确认',
      content: '标记所有消息为已读？',
      success: async (res) => {
        if (!res.confirm) return;
        try {
          await app.request({ url: '/mall/message/read-all', method: 'PUT', showLoading: false });
          const messages = this.data.messages.map(m => ({ ...m, isRead: true }));
          this.setData({ messages, unreadCount: 0 });
          wx.showToast({ title: '已全部标记已读', icon: 'success' });
        } catch (e) {
          wx.showToast({ title: '操作失败', icon: 'none' });
        }
      }
    });
  }
});

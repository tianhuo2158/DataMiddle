// pages/member/sign.js
const app = getApp();
const tracker = require('../../utils/behaviorTracker');

Page({
  data: {
    signInfo: {},
    signed: false,
    loading: false,
    currentYear: 0,
    currentMonth: 0,
    weekDays: ['日', '一', '二', '三', '四', '五', '六'],
    calendarDays: [],
    rewardSteps: [
      { days: 3, points: 20 },
      { days: 7, points: 50 },
      { days: 14, points: 100 },
      { days: 21, points: 150 },
      { days: 30, points: 300 }
    ]
  },

  onLoad() {
    const now = new Date();
    this.setData({ currentYear: now.getFullYear(), currentMonth: now.getMonth() + 1 });
    this.buildCalendar(now.getFullYear(), now.getMonth() + 1, []);
    this.loadSignInfo();
  },

  async loadSignInfo() {
    try {
      const res = await app.request({ url: '/mall/sign/has-signed' });
      if (res && res.code === 200) {
        const info = res.data || {};
        this.setData({ 
          signInfo: { continuousDays: info.continuousDays || 0, signedToday: info.hasSigned },
          signed: !!info.hasSigned 
        });
        this.loadCalendar();
      }
    } catch (e) {}
  },

  async loadCalendar() {
    try {
      const { currentYear, currentMonth } = this.data;
      const ym = `${currentYear}-${String(currentMonth).padStart(2, '0')}`;
      const res = await app.request({ url: `/mall/sign/calendar?yearMonth=${ym}` });
      if (res && res.code === 200) {
        const signedDays = ((res.data && res.data.signedDays) || res.data || []).map(d => Number(d));
        this.buildCalendar(currentYear, currentMonth, signedDays);
      }
    } catch (e) {
      this.buildCalendar(this.data.currentYear, this.data.currentMonth, []);
    }
  },

  buildCalendar(year, month, signedDays) {
    const today = new Date();
    const firstDay = new Date(year, month - 1, 1).getDay(); // 0=周日
    const daysInMonth = new Date(year, month, 0).getDate();
    const days = [];
    // 前置空格
    for (let i = 0; i < firstDay; i++) {
      days.push({ day: 0, type: 'empty', signed: false, isToday: false });
    }
    for (let d = 1; d <= daysInMonth; d++) {
      const isToday = today.getFullYear() === year && today.getMonth() + 1 === month && today.getDate() === d;
      days.push({ day: d, type: 'normal', signed: signedDays.includes(d), isToday });
    }
    this.setData({ calendarDays: days });
  },

  async doSign() {
    if (this.data.signed || this.data.loading) return;
    this.setData({ loading: true });
    try {
      const res = await app.request({ url: '/mall/sign/today', method: 'POST' });
      if (res && res.code === 200) {
        const pts = (res.data && res.data.pointsEarned) || 10;
        wx.showToast({ title: '+' + pts + ' 积分', icon: 'success' });
        this.setData({ signed: true });
        tracker.signIn();
        this.loadSignInfo();
      } else {
        wx.showToast({ title: (res && res.message) || '签到失败', icon: 'none' });
      }
    } catch (e) {
      wx.showToast({ title: '签到失败，请重试', icon: 'none' });
    } finally {
      this.setData({ loading: false });
    }
  }
});

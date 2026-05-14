const app = getApp();

Page({
  data: {
    loading: true,
    userInfo: {},
    levelInfo: {},
    cardNo: '',
    qrText: '',
    // 动态数字码（每60秒刷新）
    dynamicCode: '',
    codeExpire: 60,
    currentTime: '',
  },

  onLoad() {
    this.loadMemberInfo();
    this._startTimer();
    this._updateTime();
  },

  onUnload() {
    if (this._timer) clearInterval(this._timer);
    if (this._clockTimer) clearInterval(this._clockTimer);
  },

  async loadMemberInfo() {
    try {
      const res = await app.request({ url: '/mall/member/info' });
      if (res && res.code === 200 && res.data) {
        const info = res.data;
        const cardNo = info.cardNo || info.memberCode || 'MB' + (info.id || '000000');
        const qrText = JSON.stringify({ cardNo, userId: info.id, t: Date.now() });
        this.setData({ userInfo: info, cardNo, qrText });
        if (info.totalPoints !== undefined) {
          const lr = await app.request({ url: '/mall/member-level/by-points/' + (info.totalPoints || 0), showLoading: false });
          if (lr && lr.code === 200) this.setData({ levelInfo: lr.data || {} });
        }
      }
    } catch (e) {
      console.error(e);
    } finally {
      this.setData({ loading: false });
      this._genCode();
    }
  },

  _genCode() {
    // 生成6位随机动态码（实际应由后端生成含签名的一次性码）
    const code = String(Math.floor(100000 + Math.random() * 900000));
    this.setData({ dynamicCode: code, codeExpire: 60 });
  },

  _startTimer() {
    this._timer = setInterval(() => {
      let expire = this.data.codeExpire - 1;
      if (expire <= 0) {
        this._genCode();
      } else {
        this.setData({ codeExpire: expire });
      }
    }, 1000);
  },

  _updateTime() {
    const fmt = () => {
      const d = new Date();
      const h = String(d.getHours()).padStart(2, '0');
      const m = String(d.getMinutes()).padStart(2, '0');
      const s = String(d.getSeconds()).padStart(2, '0');
      this.setData({ currentTime: h + ':' + m + ':' + s });
    };
    fmt();
    this._clockTimer = setInterval(fmt, 1000);
  },

  refreshCode() {
    this._genCode();
    wx.showToast({ title: '已刷新', icon: 'success', duration: 800 });
  },

  saveCard() {
    wx.showToast({ title: '长按图片可保存', icon: 'none' });
  }
});

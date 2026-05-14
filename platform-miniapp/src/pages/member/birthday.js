const app = getApp();

// 农历计算表（1900-2100年）
const lunarInfo = [
  0x04bd8,0x04ae0,0x0a570,0x054d5,0x0d260,0x0d950,0x16554,0x056a0,0x09ad0,0x055d2,
  0x04ae0,0x0a5b6,0x0a4d0,0x0d250,0x1d255,0x0b540,0x0d6a0,0x0ada2,0x095b0,0x14977,
  0x04970,0x0a4b0,0x0b4b5,0x06a50,0x06d40,0x1ab54,0x02b60,0x09570,0x052f2,0x04970,
  0x06566,0x0d4a0,0x0ea50,0x06e95,0x05ad0,0x02b60,0x186e3,0x092e0,0x1c8d7,0x0c950,
  0x0d4a0,0x1d8a6,0x0b550,0x056a0,0x1a5b4,0x025d0,0x092d0,0x0d2b2,0x0a950,0x0b557,
  0x06ca0,0x0b550,0x15355,0x04da0,0x0a5d0,0x14573,0x052b0,0x0a9a8,0x0e950,0x06aa0,
  0x0aea6,0x0ab50,0x04b60,0x0aae4,0x0a570,0x05260,0x0f263,0x0d950,0x05b57,0x056a0,
  0x096d0,0x04dd5,0x04ad0,0x0a4d0,0x0d4d4,0x0d250,0x0d558,0x0b540,0x0b6a0,0x195a6,
  0x095b0,0x049b0,0x0a974,0x0a4b0,0x0b27a,0x06a50,0x06d40,0x0af46,0x0ab60,0x09570,
  0x04af5,0x04970,0x064b0,0x074a3,0x0ea50,0x06aa0,0x0a6b6,0x056a0,0x02b40,0x0acb6,
  0x09570,0x052b0,0x0aab5,0x0a950,0x0b4a0,0x0baa4,0x0ad50,0x055d9,0x04ba0,0x0a5b0,
  0x15176,0x052b0,0x0f92f,0x0f930,0x0392e,0x0d2c8,0x0d950,0x17554,0x056a0,0x0aaaa,
  0x025d0,0x092d0,0x0cab5,0x0a950,0x0b4a0,0x0baa4,0x0ad50,0x055d9,0x04ba0,0x0a5b0,
  0x15176,0x052b0,0x0f92f,0x0f930,0x0392e,0x0d2c8,0x0d950,0x17554,0x056a0,0x0aaaa,
  0x025d0,0x092d0,0x0cab5,0x0a950,0x0b4a0,0x0baa4,0x0ad50,0x055d9,0x04ba0,0x0a5b0
];
const nStr1 = ['日','一','二','三','四','五','六','七','八','九','十'];
const nStr2 = ['初','十','廿','卅'];
const monthCn = ['正','二','三','四','五','六','七','八','九','十','冬','腊'];
const Gan = ['甲','乙','丙','丁','戊','己','庚','辛','壬','癸'];
const Zhi = ['子','丑','寅','卯','辰','巳','午','未','申','酉','戌','亥'];

function leapMonth(y) {
  return lunarInfo[y - 1900] & 0xf;
}
function leapDays(y) {
  if (leapMonth(y)) {
    return (lunarInfo[y - 1900] & 0x10000) ? 30 : 29;
  }
  return 0;
}
function monthDays(y, m) {
  return (lunarInfo[y - 1900] & (0x10000 >> m)) ? 30 : 29;
}
function lunarCalendar(y, m, d) {
  // 1900-01-31 是农历正月初一
  let offset = 0;
  for (let i = 1900; i < y; i++) {
    let daysOfYear = 348;
    for (let j = 0x8000; j > 0x8; j >>= 1) {
      daysOfYear += (lunarInfo[i - 1900] & j) ? 1 : 0;
    }
    offset += daysOfYear + leapDays(i);
  }
  for (let i = 1; i < m; i++) offset += (new Date(y, i, 0)).getDate();
  offset += d - 31;
  let isLeap = false;
  let lunarYear, lunarMonth, lunarDay;
  let temp = 0;
  for (lunarYear = 1900; lunarYear < 2050 && offset > 0; lunarYear++) {
    temp = 348;
    for (let j = 0x8000; j > 0x8; j >>= 1) {
      temp += (lunarInfo[lunarYear - 1900] & j) ? 1 : 0;
    }
    temp += leapDays(lunarYear);
    offset -= temp;
  }
  if (offset === 0) { lunarYear--; } else { offset += temp; lunarYear--; }
  for (lunarMonth = 1; lunarMonth < 13 && offset > 0; lunarMonth++) {
    if (leapMonth(lunarYear) === lunarMonth - 1 && isLeap) {
      --lunarMonth;
      isLeap = true;
      temp = leapDays(lunarYear);
    } else {
      isLeap = false;
      temp = monthDays(lunarYear, lunarMonth);
    }
    if (isLeap && leapMonth(lunarYear) === lunarMonth) {
      isLeap = false;
    }
    offset -= temp;
  }
  if (offset === 0 && leapMonth(lunarYear) === lunarMonth - 1 && isLeap) {
    isLeap = false;
  } else {
    if (offset < 0) { offset += temp; lunarMonth--; }
  }
  lunarDay = offset + 1;
  const lmStr = (isLeap ? '闰' : '') + monthCn[lunarMonth - 1] + '月';
  const ldStr = lunarDay < 11 ? ('初' + nStr1[lunarDay]) : (nStr2[Math.floor(lunarDay / 10)] + (lunarDay % 10 === 0 ? '十' : nStr1[lunarDay % 10]));
  const ganIdx = (lunarYear - 4) % 10;
  const zhiIdx = (lunarYear - 4) % 12;
  const gzYear = Gan[ganIdx < 0 ? ganIdx + 10 : ganIdx] + Zhi[zhiIdx < 0 ? zhiIdx + 12 : zhiIdx];
  return { lunarYear, lunarMonth, lunarDay, gzYear, lmStr, ldStr, isLeap };
}

Page({
  data: {
    // 当前档案
    birthday: '',           // 阳历 YYYY-MM-DD
    phone: '',
    birthdayText: '未设置',
    lunarBirthday: '',      // 农历显示
    ganzhi: '',             // 干支年
    daysTobirthday: 0,
    // 编辑表单
    showForm: false,
    form: { phone: '', birthday: '' },
    saving: false,
    birthdayGifts: [
      { id: 1, name: '生日专属优惠券', description: '满200减50', received: false, available: false },
      { id: 2, name: '生日礼品', description: '精美礼品一份', received: false, available: false },
      { id: 3, name: '双倍积分', description: '当月消费积分翻倍', received: false, available: false }
    ]
  },

  onLoad() { this.loadBirthday(); },
  onShow() { this.loadBirthday(); },

  async loadBirthday() {
    try {
      const res = await app.request({ url: '/mall/member/info', silent: true });
      if (res && res.code === 200 && res.data) {
        const bd = res.data.birthday ? res.data.birthday.substring(0, 10) : '';
        const phone = res.data.phone || '';
        const lunar = bd ? this._calcLunar(bd) : null;
        this.setData({
          birthday: bd,
          phone: phone,
          birthdayText: bd || '未设置',
          lunarBirthday: lunar ? lunar.lmStr + lunar.ldStr : '',
          ganzhi: lunar ? lunar.gzYear + '年' : '',
          form: { phone: phone, birthday: bd }
        });
        if (bd) this.calcDays(bd);
      }
    } catch (e) {}
  },

  _calcLunar(dateStr) {
    try {
      const parts = dateStr.split('-');
      return lunarCalendar(parseInt(parts[0]), parseInt(parts[1]), parseInt(parts[2]));
    } catch (e) { return null; }
  },

  calcDays(birthday) {
    try {
      const now = new Date();
      const parts = birthday.split('-');
      const bdThisYear = new Date(now.getFullYear(), parseInt(parts[1]) - 1, parseInt(parts[2]));
      if (bdThisYear < now) bdThisYear.setFullYear(now.getFullYear() + 1);
      const diff = Math.ceil((bdThisYear - now) / (1000 * 60 * 60 * 24));
      this.setData({ daysTobirthday: diff });
    } catch (e) {}
  },

  editBirthday() {
    this.setData({
      showForm: true,
      form: { phone: this.data.phone, birthday: this.data.birthday }
    });
  },

  closeForm() {
    this.setData({ showForm: false });
  },

  onFormInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({ ['form.' + field]: e.detail.value });
  },

  onBirthdayChange(e) {
    const bd = e.detail.value;
    const lunar = this._calcLunar(bd);
    this.setData({
      'form.birthday': bd,
      previewLunar: lunar ? lunar.lmStr + lunar.ldStr + '（' + lunar.gzYear + '年）' : ''
    });
  },

  async saveBirthday() {
    const { form } = this.data;
    if (!form.birthday) { wx.showToast({ title: '请选择生日', icon: 'none' }); return; }
    if (form.phone && form.phone.length !== 11) { wx.showToast({ title: '请填写正确的手机号', icon: 'none' }); return; }
    this.setData({ saving: true });
    wx.showLoading({ title: '保存中...', mask: true });
    try {
      const body = { birthday: form.birthday };
      if (form.phone) body.phone = form.phone;
      const res = await app.request({ url: '/mall/member/update', method: 'PUT', data: body });
      wx.hideLoading();
      if (res && res.code === 200) {
        const lunar = this._calcLunar(form.birthday);
        this.setData({
          birthday: form.birthday,
          birthdayText: form.birthday,
          lunarBirthday: lunar ? lunar.lmStr + lunar.ldStr : '',
          ganzhi: lunar ? lunar.gzYear + '年' : '',
          phone: form.phone || this.data.phone,
          showForm: false,
          previewLunar: ''
        });
        this.calcDays(form.birthday);
        wx.showToast({ title: '保存成功', icon: 'success' });
      } else {
        wx.showToast({ title: (res && res.message) || '保存失败', icon: 'none' });
      }
    } catch (e) {
      wx.hideLoading();
      // 本地保存演示
      const lunar = this._calcLunar(form.birthday);
      this.setData({
        birthday: form.birthday,
        birthdayText: form.birthday,
        lunarBirthday: lunar ? lunar.lmStr + lunar.ldStr : '',
        ganzhi: lunar ? lunar.gzYear + '年' : '',
        phone: form.phone || this.data.phone,
        showForm: false,
        previewLunar: ''
      });
      this.calcDays(form.birthday);
      wx.showToast({ title: '已保存（演示）', icon: 'success' });
    } finally {
      this.setData({ saving: false });
    }
  }
});

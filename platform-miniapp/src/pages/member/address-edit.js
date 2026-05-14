// pages/member/address-edit.js
const app = getApp();

Page({
  data: {
    form: {
      receiverName: '',
      receiverPhone: '',
      province: '',
      city: '',
      district: '',
      address: '',
      isDefault: false
    },
    regionArr: [],
    addressId: null,
    saving: false
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ addressId: options.id });
      wx.setNavigationBarTitle({ title: '编辑地址' });
      this.loadAddress(options.id);
    } else {
      wx.setNavigationBarTitle({ title: '新增地址' });
    }
  },

  async loadAddress(id) {
    wx.showLoading({ title: '加载中...' });
    try {
      const res = await app.request({ url: '/mall/member/address/list' });
      if (res && res.code === 200) {
        const list = res.data || [];
        const addr = list.find(a => a.id == id);
        if (addr) {
          this.setData({
            form: addr,
            regionArr: [addr.province || '', addr.city || '', addr.district || '']
          });
        }
      }
    } catch (e) {} finally {
      wx.hideLoading();
    }
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({ ['form.' + field]: e.detail.value });
  },

  showRegionPicker() {
    this.setData({ _showRegion: true });
    // 延迟触发 picker，等 DOM 更新后点击隐藏的 picker trigger
    setTimeout(() => {
      wx.createSelectorQuery().in(this).select('#regionPickerTrigger').boundingClientRect(rect => {
        if (!rect) return;
      }).exec();
    }, 50);
  },

  autoLocate() {
    // 先检查授权状态，未授权则主动申请，再打开地图
    wx.getSetting({
      success: (settingRes) => {
        const auth = settingRes.authSetting['scope.userLocation'];
        if (auth === false) {
          // 曾经拒绝过，引导去设置开启
          wx.showModal({
            title: '需要位置权限',
            content: '请在设置中开启位置权限，以便自动填写省市区',
            confirmText: '去设置',
            cancelText: '取消',
            success: (r) => { if (r.confirm) wx.openSetting(); }
          });
        } else {
          // 未曾授权（undefined）或已授权（true），直接调起地图选点
          this._openChooseLocation();
        }
      },
      fail: () => {
        // getSetting 失败时直接尝试打开地图
        this._openChooseLocation();
      }
    });
  },

  _openChooseLocation() {
    wx.showLoading({ title: '打开地图...', mask: false });
    wx.chooseLocation({
      success: (res) => {
        wx.hideLoading();
        const address = res.address || '';
        const name = res.name || '';
        let province = '', city = '', district = '', detail = '';
        // 解析省份（支持：省、自治区、直辖市）
        const provMatch = address.match(/^(.{2,8}?(省|自治区|维吾尔自治区|壮族自治区|回族自治区|藏族自治区))|^(北京市|上海市|天津市|重庆市)/);
        if (provMatch) {
          province = provMatch[0];
          const rest = address.slice(province.length);
          const cityMatch = rest.match(/^(.{2,6}?(市|地区|自治州|盟|区))/);
          if (cityMatch) {
            city = cityMatch[0];
            const rest2 = rest.slice(city.length);
            const distMatch = rest2.match(/^(.{2,6}?(区|县|旗|市))/);
            if (distMatch) {
              district = distMatch[0];
              detail = rest2.slice(district.length) || name;
            } else {
              detail = rest2 || name;
            }
          } else {
            city = province;
            detail = rest || name;
          }
        } else {
          // 直辖市兜底：整体放详细地址
          detail = address || name;
        }
        this.setData({
          'form.province': province,
          'form.city': city,
          'form.district': district,
          'form.address': detail || this.data.form.address,
          regionArr: [province, city, district]
        });
        wx.showToast({ title: '定位成功', icon: 'success' });
      },
      fail: (err) => {
        wx.hideLoading();
        const msg = (err && err.errMsg) || '';
        if (msg.includes('auth deny') || msg.includes('denied')) {
          wx.showModal({
            title: '位置权限未开启',
            content: '请在设置中开启位置权限，以便自动填写省市区',
            confirmText: '去设置',
            cancelText: '取消',
            success: (r) => { if (r.confirm) wx.openSetting(); }
          });
        } else if (!msg.includes('cancel')) {
          // 非用户主动取消时给出提示
          wx.showToast({ title: '打开地图失败，请手动选择', icon: 'none' });
        }
      }
    });
  },

  onRegionChange(e) {
    const val = e.detail.value;
    this.setData({
      'form.province': val[0] || '',
      'form.city': val[1] || '',
      'form.district': val[2] || '',
      regionArr: val
    });
  },

  toggleDefault() {
    this.setData({ 'form.isDefault': !this.data.form.isDefault });
  },

  validate() {
    const { receiverName, receiverPhone, province, address } = this.data.form;
    if (!receiverName || !receiverName.trim()) {
      wx.showToast({ title: '请填写收货人姓名', icon: 'none' }); return false;
    }
    if (!receiverPhone || receiverPhone.length < 11) {
      wx.showToast({ title: '请填写正确手机号', icon: 'none' }); return false;
    }
    if (!province) {
      wx.showToast({ title: '请选择所在地区', icon: 'none' }); return false;
    }
    if (!address || !address.trim()) {
      wx.showToast({ title: '请填写详细地址', icon: 'none' }); return false;
    }
    return true;
  },

  async save() {
    if (this.data.saving) return;
    if (!this.validate()) return;
    this.setData({ saving: true });
    wx.showLoading({ title: '保存中...' });
    try {
      const data = { ...this.data.form };
      if (this.data.addressId) data.id = this.data.addressId;
      const url = this.data.addressId ? '/mall/member/address/update' : '/mall/member/address/add';
      const method = this.data.addressId ? 'PUT' : 'POST';
      const res = await app.request({ url, method, data });
      if (res && res.code === 200) {
        wx.showToast({ title: '保存成功', icon: 'success' });
        setTimeout(() => wx.navigateBack(), 800);
      } else {
        wx.showToast({ title: (res && res.message) || '保存失败', icon: 'none' });
      }
    } catch (e) {
      wx.showToast({ title: '保存失败，请重试', icon: 'none' });
    } finally {
      wx.hideLoading();
      this.setData({ saving: false });
    }
  },

  deleteAddress() {
    wx.showModal({
      title: '删除地址',
      content: '确定删除该收货地址吗？',
      success: async (r) => {
        if (!r.confirm) return;
        wx.showLoading({ title: '删除中...' });
        try {
          const res = await app.request({ url: '/mall/member/address/' + this.data.addressId, method: 'DELETE' });
          if (res && res.code === 200) {
            wx.showToast({ title: '已删除', icon: 'success' });
            setTimeout(() => wx.navigateBack(), 800);
          } else {
            wx.showToast({ title: (res && res.message) || '删除失败', icon: 'none' });
          }
        } catch (e) {
          wx.showToast({ title: '操作失败', icon: 'none' });
        } finally {
          wx.hideLoading();
        }
      }
    });
  }
});

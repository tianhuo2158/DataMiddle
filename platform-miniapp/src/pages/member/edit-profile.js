const app = getApp();

Page({
  data: {
    loading: false,
    saving: false,
    form: {
      realName: '',
      phone: '',
      gender: 0,
      birthday: '',
      email: '',
      address: '',
    },
    genderOptions: ['保密', '男', '女'],
    genderIdx: 0,
  },

  onLoad() {
    this.loadInfo();
  },

  async loadInfo() {
    this.setData({ loading: true });
    try {
      const res = await app.request({ url: '/mall/member/info' });
      if (res && res.code === 200 && res.data) {
        const d = res.data;
        const genderIdx = d.gender || 0;
        this.setData({
          form: {
            realName: d.realName || '',
            phone: d.phone || '',
            gender: genderIdx,
            birthday: d.birthday ? d.birthday.substring(0, 10) : '',
            email: d.email || '',
            address: d.address || d.deliveryAddress || '',
          },
          genderIdx
        });
      }
    } catch (e) {
      console.error(e);
    } finally {
      this.setData({ loading: false });
    }
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field;
    const form = { ...this.data.form, [field]: e.detail.value };
    this.setData({ form });
  },

  onGenderChange(e) {
    const idx = parseInt(e.detail.value);
    const form = { ...this.data.form, gender: idx };
    this.setData({ genderIdx: idx, form });
  },

  onBirthdayChange(e) {
    const form = { ...this.data.form, birthday: e.detail.value };
    this.setData({ form });
  },

  // 选择头像
  async chooseAvatar() {
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      success: async (res) => {
        const tempFile = res.tempFiles[0].tempFilePath;
        wx.showLoading({ title: '上传中...', mask: true });
        try {
          const uploadRes = await new Promise((resolve, reject) => {
            wx.uploadFile({
              url: app.globalData.baseUrl + '/mall/member/upload-avatar',
              filePath: tempFile,
              name: 'file',
              header: { 'Authorization': 'Bearer ' + wx.getStorageSync('token') },
              success: (r) => resolve(JSON.parse(r.data)),
              fail: reject
            });
          });
          wx.hideLoading();
          if (uploadRes && uploadRes.code === 200) {
            wx.showToast({ title: '头像已更新', icon: 'success' });
          } else {
            wx.showToast({ title: '上传失败', icon: 'none' });
          }
        } catch (e) {
          wx.hideLoading();
          wx.showToast({ title: '上传失败', icon: 'none' });
        }
      }
    });
  },

  async save() {
    const { form } = this.data;
    if (!form.realName || !form.realName.trim()) {
      wx.showToast({ title: '请输入姓名', icon: 'none' }); return;
    }
    if (form.phone && !/^1[3-9]\d{9}$/.test(form.phone)) {
      wx.showToast({ title: '手机号格式不正确', icon: 'none' }); return;
    }
    this.setData({ saving: true });
    wx.showLoading({ title: '保存中...', mask: true });
    try {
      const res = await app.request({
        url: '/mall/member/update',
        method: 'PUT',
        data: {
          realName: form.realName.trim(),
          phone: form.phone || null,
          gender: form.gender,
          birthday: form.birthday || null,
          email: form.email.trim(),
          address: form.address.trim(),
        }
      });
      wx.hideLoading();
      if (res && res.code === 200) {
        wx.showToast({ title: '保存成功', icon: 'success' });
        setTimeout(() => wx.navigateBack(), 800);
      } else {
        wx.showToast({ title: (res && res.message) || '保存失败', icon: 'none' });
      }
    } catch (e) {
      wx.hideLoading();
      wx.showToast({ title: '操作失败', icon: 'none' });
    } finally {
      this.setData({ saving: false });
    }
  }
});

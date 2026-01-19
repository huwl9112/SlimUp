// pages/checkin/checkin.js
const app = getApp();

Page({
  data: {
    todayChecked: false,
    todayRecord: null,
    photoPath: '',
    note: '',
    submitting: false,
    loading: false
  },

  onLoad() {
    console.log('Checkin page loaded');
  },

  onShow() {
    console.log('Checkin page shown');
    this.setData({ loading: false });
    if (app.globalData.token) {
      this.checkTodayStatus();
    }
  },

  // 检查今日打卡状态
  async checkTodayStatus() {
    if (!app.globalData.token) {
      return;
    }

    this.setData({ loading: true });

    try {
      const res = await app.request({ url: '/checkin/today' });
      this.setData({
        todayChecked: res.data.checked,
        todayRecord: res.data.record || null,
        loading: false
      });
    } catch (err) {
      this.setData({ loading: false });
      console.error('获取打卡状态失败:', err);
    }
  },

  // 选择照片
  choosePhoto() {
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      camera: 'back',
      success: (res) => {
        this.setData({
          photoPath: res.tempFiles[0].tempFilePath
        });
      }
    });
  },

  // 拍照
  takePhoto() {
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['camera'],
      camera: 'back',
      success: (res) => {
        this.setData({
          photoPath: res.tempFiles[0].tempFilePath
        });
      }
    });
  },

  // 输入备注
  onNoteInput(e) {
    this.setData({ note: e.detail.value });
  },

  // 提交打卡
  async submitCheckin() {
    const { photoPath, note } = this.data;

    if (!photoPath) {
      wx.showToast({ title: '请选择或拍摄照片', icon: 'none' });
      return;
    }

    this.setData({ submitting: true });

    try {
      await app.uploadFile({
        url: '/checkin/upload',
        filePath: photoPath,
        name: 'photo',
        formData: note ? { note } : {}
      });

      wx.showToast({ title: '打卡成功！', icon: 'success' });

      // 重新加载状态
      setTimeout(() => {
        this.setData({
          photoPath: '',
          note: ''
        });
        this.checkTodayStatus();
      }, 1000);

    } catch (err) {
      wx.showToast({ title: err.message || '打卡失败', icon: 'none' });
    } finally {
      this.setData({ submitting: false });
    }
  },

  // 预览照片
  previewPhoto() {
    const url = this.data.photoPath || this.data.todayRecord?.photoUrl;
    if (url) {
      wx.previewImage({
        urls: [url],
        current: url
      });
    }
  },

  // 查看历史记录
  goHistory() {
    wx.switchTab({ url: '/pages/history/history' });
  }
});

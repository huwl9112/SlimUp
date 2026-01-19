// pages/history/history.js
const app = getApp();

Page({
  data: {
    records: [],
    stats: {
      totalDays: 0,
      checkedDays: 0
    },
    loading: false
  },

  onLoad() {
    console.log('History page loaded');
  },

  onShow() {
    console.log('History page shown');
    this.setData({ loading: false });
    if (app.globalData.token) {
      this.loadRecords();
    }
  },

  onPullDownRefresh() {
    if (app.globalData.token) {
      this.loadRecords().finally(() => {
        wx.stopPullDownRefresh();
      });
    } else {
      wx.stopPullDownRefresh();
    }
  },

  async loadRecords() {
    if (!app.globalData.token) {
      return;
    }

    this.setData({ loading: true });

    try {
      const res = await app.request({ url: '/checkin/list' });
      
      this.setData({
        records: res.data.records || [],
        stats: {
          totalDays: res.data.total_days || 30,
          checkedDays: res.data.checked_days || res.data.records?.length || 0
        },
        loading: false
      });
    } catch (err) {
      this.setData({ loading: false });
      wx.showToast({ title: err.message, icon: 'none' });
    }
  },

  // 预览照片
  previewPhoto(e) {
    const { url } = e.currentTarget.dataset;
    if (url) {
      const urls = this.data.records.map(r => r.photoUrl).filter(u => u);
      wx.previewImage({
        urls,
        current: url
      });
    }
  },

  // 格式化日期
  formatDate(dateStr) {
    const date = new Date(dateStr);
    const month = date.getMonth() + 1;
    const day = date.getDate();
    return `${month}月${day}日`;
  }
});

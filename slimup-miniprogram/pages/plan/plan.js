// pages/plan/plan.js
const app = getApp();

Page({
  data: {
    selectedMode: '',
    submitting: false
  },

  selectMode(e) {
    const mode = e.currentTarget.dataset.mode;
    this.setData({ selectedMode: mode });
  },

  async createPlan() {
    const { selectedMode } = this.data;

    if (!selectedMode) {
      wx.showToast({ title: '请选择追踪模式', icon: 'none' });
      return;
    }

    this.setData({ submitting: true });

    try {
      await app.request({
        url: '/plan/create',
        method: 'POST',
        data: {
          mode: selectedMode,
          reminderTime: '21:00'
        }
      });

      wx.showToast({ title: '计划创建成功', icon: 'success' });

      if (selectedMode === 'paid') {
        wx.showModal({
          title: '付费模式',
          content: '开发环境跳过支付，计划已激活',
          showCancel: false,
          success: () => {
            wx.switchTab({ url: '/pages/index/index' });
          }
        });
      } else {
        setTimeout(() => {
          wx.switchTab({ url: '/pages/index/index' });
        }, 1000);
      }

    } catch (err) {
      wx.showToast({ title: err.message || '创建失败', icon: 'none' });
    } finally {
      this.setData({ submitting: false });
    }
  }
});

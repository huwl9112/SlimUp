// pages/settings/settings.js
const app = getApp();

Page({
  data: {
    userInfo: null
  },

  onLoad() {
    console.log('Settings page loaded');
  },

  onShow() {
    console.log('Settings page shown');
    if (app.globalData.token) {
      this.loadUserInfo();
    }
  },

  loadUserInfo() {
    const userInfo = app.globalData.userInfo || wx.getStorageSync('userInfo');
    this.setData({ userInfo: userInfo || {} });
  },

  // 编辑资料
  editProfile() {
    wx.navigateTo({ url: '/pages/profile/profile?mode=edit' });
  },

  // 查看计划
  viewPlan() {
    wx.navigateTo({ url: '/pages/plan/plan' });
  },

  // 联系客服
  contactService() {
    wx.showModal({
      title: '联系客服',
      content: '如有问题请联系客服微信：slimup_service',
      showCancel: false
    });
  },

  // 关于我们
  aboutUs() {
    wx.showModal({
      title: '关于瘦了么',
      content: '瘦了么是一款科学减重追踪应用，帮助您记录减重过程，实现健康目标。\n\n版本: 1.0.0',
      showCancel: false
    });
  },

  // 退出登录
  logout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          app.logout();
          wx.redirectTo({ url: '/pages/login/login' });
        }
      }
    });
  }
});

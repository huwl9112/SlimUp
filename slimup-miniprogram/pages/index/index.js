// pages/index/index.js
const app = getApp();

Page({
  data: {
    userInfo: null,
    currentPlan: null,
    todayChecked: false,
    todayRecord: null,
    stats: {
      remainDays: 0,
      checkedDays: 0,
      targetWeight: 0
    },
    loading: false
  },

  onLoad() {
    console.log('Index page loaded');
  },

  onShow() {
    console.log('Index page shown, token:', !!app.globalData.token);
    this.setData({ loading: false });
    // 只有已登录才加载数据
    if (app.globalData.token) {
      this.loadData();
    }
  },

  // 下拉刷新
  onPullDownRefresh() {
    if (app.globalData.token) {
      this.loadData().finally(() => {
        wx.stopPullDownRefresh();
      });
    } else {
      wx.stopPullDownRefresh();
    }
  },

  // 加载数据
  async loadData() {
    this.setData({ loading: true });

    try {
      // 并行请求
      const [profileRes, planRes, todayRes] = await Promise.all([
        app.request({ url: '/user/profile' }),
        app.request({ url: '/plan/current' }).catch(() => null),
        app.request({ url: '/checkin/today' }).catch(() => null)
      ]);

      // 更新用户信息
      const userInfo = profileRes.data;
      app.globalData.userInfo = userInfo;

      // 更新计划信息
      let currentPlan = null;
      let stats = { remainDays: 0, checkedDays: 0, targetWeight: 0 };
      
      if (planRes && planRes.data) {
        currentPlan = planRes.data;
        const endDate = new Date(currentPlan.endDate);
        const today = new Date();
        stats.remainDays = Math.max(0, Math.ceil((endDate - today) / (1000 * 60 * 60 * 24)));
        stats.targetWeight = currentPlan.targetWeight;
      }

      // 更新今日打卡
      let todayChecked = false;
      let todayRecord = null;
      if (todayRes && todayRes.data) {
        todayChecked = todayRes.data.checked;
        todayRecord = todayRes.data.record;
      }

      // 获取打卡统计
      if (currentPlan) {
        try {
          const listRes = await app.request({ url: '/checkin/list' });
          if (listRes.data) {
            stats.checkedDays = listRes.data.checked_days || listRes.data.records?.length || 0;
          }
        } catch (e) {}
      }

      this.setData({
        userInfo,
        currentPlan,
        todayChecked,
        todayRecord,
        stats,
        loading: false
      });

    } catch (err) {
      console.error('加载数据失败:', err);
      this.setData({ loading: false });
      wx.showToast({
        title: err.message || '加载失败',
        icon: 'none'
      });
    }
  },

  // 去打卡
  goCheckin() {
    wx.switchTab({ url: '/pages/checkin/checkin' });
  },

  // 创建计划
  goCreatePlan() {
    wx.navigateTo({ url: '/pages/plan/plan' });
  },

  // 查看打卡记录
  goHistory() {
    wx.switchTab({ url: '/pages/history/history' });
  }
});

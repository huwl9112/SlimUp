// pages/login/login.js
const app = getApp();

Page({
  data: {
    loading: false,
    agreed: false
  },

  onLoad() {
    console.log('Login page loaded');
  },

  // 切换协议同意状态
  toggleAgree() {
    this.setData({ agreed: !this.data.agreed });
  },

  // 微信一键登录（获取手机号）
  async getPhoneNumber(e) {
    if (!this.data.agreed) {
      wx.showToast({
        title: '请先同意用户协议',
        icon: 'none'
      });
      return;
    }

    if (!e.detail.code) {
      wx.showToast({
        title: '获取手机号失败',
        icon: 'none'
      });
      return;
    }

    this.setData({ loading: true });

    try {
      // 1. 获取微信登录code
      const wxCode = await app.wxLogin();
      
      // 2. 获取用户基本信息
      let userInfo = null;
      try {
        userInfo = await app.getUserProfile();
      } catch (err) {
        console.log('用户拒绝授权用户信息');
      }

      // 3. 调用后端登录接口
      const res = await app.request({
        url: '/auth/wx/login',
        method: 'POST',
        data: {
          code: wxCode,
          phoneCode: e.detail.code,
          nickName: userInfo?.nickName || '',
          avatarUrl: userInfo?.avatarUrl || ''
        },
        needAuth: false
      });

      // 4. 保存登录信息
      app.saveLoginInfo(res.data.token, res.data.user);

      wx.showToast({
        title: '登录成功',
        icon: 'success'
      });

      // 5. 跳转
      setTimeout(() => {
        if (res.data.user.profileCompleted) {
          wx.switchTab({ url: '/pages/index/index' });
        } else {
          wx.redirectTo({ url: '/pages/profile/profile?mode=setup' });
        }
      }, 1000);

    } catch (err) {
      console.error('登录失败:', err);
      wx.showToast({
        title: err.message || '登录失败',
        icon: 'none'
      });
    } finally {
      this.setData({ loading: false });
    }
  },

  // 查看用户协议
  viewAgreement() {
    wx.showModal({
      title: '用户服务协议',
      content: '欢迎使用瘦了么！本协议是您与瘦了么之间关于使用瘦了么服务的法律协议。使用本服务即表示您同意本协议的全部条款。',
      showCancel: false
    });
  },

  // 查看隐私政策
  viewPrivacy() {
    wx.showModal({
      title: '隐私政策',
      content: '我们非常重视您的隐私保护。我们将按照本隐私政策收集、使用和共享您的个人信息。',
      showCancel: false
    });
  }
});

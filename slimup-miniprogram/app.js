// app.js
App({
  globalData: {
    userInfo: null,
    token: null,
    baseUrl: 'http://10.56.121.119:8080/v1', // 开发环境
    // baseUrl: 'https://api.slimup.com/v1', // 生产环境
  },

  onLaunch() {
    console.log('App launched');
    // 检查登录状态（仅加载缓存，不跳转）
    this.checkLoginStatus();
  },

  // 检查登录状态
  checkLoginStatus() {
    const token = wx.getStorageSync('token');
    const userInfo = wx.getStorageSync('userInfo');
    
    if (token && userInfo) {
      this.globalData.token = token;
      this.globalData.userInfo = userInfo;
    }
  },

  // 检查是否已登录
  isLoggedIn() {
    return !!this.globalData.token;
  },

  // 检查登录并跳转（由页面调用）
  checkLoginAndRedirect() {
    if (!this.globalData.token) {
      wx.redirectTo({ url: '/pages/login/login' });
      return false;
    }
    return true;
  },

  // 微信登录
  wxLogin() {
    return new Promise((resolve, reject) => {
      wx.login({
        success: (res) => {
          if (res.code) {
            resolve(res.code);
          } else {
            reject(new Error('登录失败'));
          }
        },
        fail: reject
      });
    });
  },

  // 获取用户信息（需要用户授权）
  getUserProfile() {
    return new Promise((resolve, reject) => {
      wx.getUserProfile({
        desc: '用于完善用户资料',
        success: (res) => {
          resolve(res.userInfo);
        },
        fail: reject
      });
    });
  },

  // 获取手机号（需要用户授权，通过button组件触发）
  getPhoneNumber(e) {
    return new Promise((resolve, reject) => {
      if (e.detail.code) {
        resolve(e.detail.code);
      } else {
        reject(new Error('获取手机号失败'));
      }
    });
  },

  // API请求封装
  request(options) {
    const { url, method = 'GET', data, needAuth = true } = options;
    
    return new Promise((resolve, reject) => {
      const header = {
        'Content-Type': 'application/json'
      };
      
      if (needAuth && this.globalData.token) {
        header['Authorization'] = `Bearer ${this.globalData.token}`;
      }

      wx.request({
        url: `${this.globalData.baseUrl}${url}`,
        method,
        data,
        header,
        success: (res) => {
          if (res.statusCode === 200) {
            if (res.data.success) {
              resolve(res.data);
            } else {
              reject(new Error(res.data.message || '请求失败'));
            }
          } else if (res.statusCode === 401) {
            // 登录过期，清除登录状态
            this.logout();
            wx.redirectTo({ url: '/pages/login/login' });
            reject(new Error('登录已过期'));
          } else {
            reject(new Error(res.data.message || '网络错误'));
          }
        },
        fail: (err) => {
          reject(new Error(err.errMsg || '网络请求失败'));
        }
      });
    });
  },

  // 上传文件
  uploadFile(options) {
    const { url, filePath, name = 'file', formData = {} } = options;
    
    return new Promise((resolve, reject) => {
      const header = {};
      if (this.globalData.token) {
        header['Authorization'] = `Bearer ${this.globalData.token}`;
      }

      wx.uploadFile({
        url: `${this.globalData.baseUrl}${url}`,
        filePath,
        name,
        formData,
        header,
        success: (res) => {
          if (res.statusCode === 200) {
            const data = JSON.parse(res.data);
            if (data.success) {
              resolve(data);
            } else {
              reject(new Error(data.message || '上传失败'));
            }
          } else {
            reject(new Error('上传失败'));
          }
        },
        fail: reject
      });
    });
  },

  // 保存登录信息
  saveLoginInfo(token, userInfo) {
    this.globalData.token = token;
    this.globalData.userInfo = userInfo;
    wx.setStorageSync('token', token);
    wx.setStorageSync('userInfo', userInfo);
  },

  // 退出登录
  logout() {
    this.globalData.token = null;
    this.globalData.userInfo = null;
    wx.removeStorageSync('token');
    wx.removeStorageSync('userInfo');
  }
});

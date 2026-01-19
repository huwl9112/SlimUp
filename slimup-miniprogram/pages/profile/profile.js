// pages/profile/profile.js
const app = getApp();

Page({
  data: {
    mode: 'view', // 'setup' | 'edit' | 'view'
    userInfo: null,
    form: {
      nickname: '',
      currentWeight: '',
      targetLoss: '',
      avatarUrl: ''
    },
    facePhotoPath: '',
    loading: false,
    submitting: false
  },

  onLoad(options) {
    const mode = options.mode || 'view';
    this.setData({ mode });
    this.loadProfile();
  },

  // 加载用户资料
  async loadProfile() {
    if (!app.globalData.token) {
      wx.redirectTo({ url: '/pages/login/login' });
      return;
    }

    this.setData({ loading: true });

    try {
      const res = await app.request({ url: '/user/profile' });
      const userInfo = res.data;

      this.setData({
        userInfo,
        form: {
          nickname: userInfo.nickname || '',
          currentWeight: userInfo.currentWeight ? String(userInfo.currentWeight) : '',
          targetLoss: userInfo.targetLoss ? String(userInfo.targetLoss) : '',
          avatarUrl: userInfo.avatarUrl || ''
        },
        loading: false
      });
    } catch (err) {
      this.setData({ loading: false });
      wx.showToast({ title: err.message, icon: 'none' });
    }
  },

  // 选择头像
  chooseAvatar() {
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      camera: 'front',
      success: (res) => {
        const tempFilePath = res.tempFiles[0].tempFilePath;
        this.setData({
          'form.avatarUrl': tempFilePath
        });
      }
    });
  },

  // 选择人脸照片
  chooseFacePhoto() {
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      camera: 'front',
      success: (res) => {
        this.setData({
          facePhotoPath: res.tempFiles[0].tempFilePath
        });
      }
    });
  },

  // 输入处理
  onInputChange(e) {
    const { field } = e.currentTarget.dataset;
    this.setData({
      [`form.${field}`]: e.detail.value
    });
  },

  // 保存资料
  async saveProfile() {
    const { form, facePhotoPath, mode } = this.data;

    // 验证
    if (!form.nickname || form.nickname.length < 2) {
      wx.showToast({ title: '请输入昵称(至少2个字符)', icon: 'none' });
      return;
    }

    const weight = parseFloat(form.currentWeight);
    if (!weight || weight < 30 || weight > 300) {
      wx.showToast({ title: '请输入有效体重(30-300kg)', icon: 'none' });
      return;
    }

    const targetLoss = parseFloat(form.targetLoss);
    if (!targetLoss || targetLoss < 0.5 || targetLoss > 30) {
      wx.showToast({ title: '请输入有效目标减重(0.5-30kg)', icon: 'none' });
      return;
    }

    if (mode === 'setup' && !facePhotoPath) {
      wx.showToast({ title: '请上传人脸照片', icon: 'none' });
      return;
    }

    this.setData({ submitting: true });

    try {
      // 1. 上传头像（如果是本地文件）
      let avatarUrl = form.avatarUrl;
      if (avatarUrl && avatarUrl.startsWith('wxfile://')) {
        const avatarRes = await app.uploadFile({
          url: '/user/avatar/upload',
          filePath: avatarUrl,
          name: 'avatar'
        });
        avatarUrl = avatarRes.data.avatar_url;
      }

      // 2. 保存基本资料
      await app.request({
        url: '/user/profile',
        method: 'PUT',
        data: {
          nickname: form.nickname,
          initialWeight: weight,
          targetLoss: targetLoss
        }
      });

      // 3. 上传人脸照片（如果有）
      if (facePhotoPath) {
        await app.uploadFile({
          url: '/user/face/register',
          filePath: facePhotoPath,
          name: 'face_image'
        });
      }

      wx.showToast({ title: '保存成功', icon: 'success' });

      // 刷新用户信息
      await this.loadProfile();

      setTimeout(() => {
        if (mode === 'setup') {
          wx.navigateTo({ url: '/pages/plan/plan' });
        } else {
          wx.navigateBack();
        }
      }, 1000);

    } catch (err) {
      wx.showToast({ title: err.message || '保存失败', icon: 'none' });
    } finally {
      this.setData({ submitting: false });
    }
  },

  // 切换编辑模式
  enableEdit() {
    this.setData({ mode: 'edit' });
  }
});

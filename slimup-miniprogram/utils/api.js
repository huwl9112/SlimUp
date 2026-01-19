// utils/api.js
// API工具函数

const app = getApp();

/**
 * 封装GET请求
 */
function get(url, data = {}) {
  return app.request({
    url,
    method: 'GET',
    data
  });
}

/**
 * 封装POST请求
 */
function post(url, data = {}) {
  return app.request({
    url,
    method: 'POST',
    data
  });
}

/**
 * 封装PUT请求
 */
function put(url, data = {}) {
  return app.request({
    url,
    method: 'PUT',
    data
  });
}

/**
 * 封装DELETE请求
 */
function del(url, data = {}) {
  return app.request({
    url,
    method: 'DELETE',
    data
  });
}

/**
 * 上传文件
 */
function upload(url, filePath, name = 'file', formData = {}) {
  return app.uploadFile({
    url,
    filePath,
    name,
    formData
  });
}

module.exports = {
  get,
  post,
  put,
  del,
  upload
};

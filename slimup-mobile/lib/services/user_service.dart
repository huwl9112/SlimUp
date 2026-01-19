import 'dart:io';
import 'package:dio/dio.dart';
import '../models/user.dart';
import 'api_client.dart';

class UserService {
  final ApiClient _api = ApiClient();

  Future<User> getProfile() async {
    final response = await _api.get('/user/profile');
    final data = response.data;
    if (data['success'] == true) {
      return User.fromJson(data['data']);
    } else {
      throw Exception(data['message'] ?? '获取用户信息失败');
    }
  }

  Future<User> updateProfile({
    String? nickname,
    double? initialWeight,
    double? targetLoss,
  }) async {
    final body = <String, dynamic>{};
    if (nickname != null) body['nickname'] = nickname;
    if (initialWeight != null) body['initial_weight'] = initialWeight;
    if (targetLoss != null) body['target_loss'] = targetLoss;

    final response = await _api.put('/user/profile', data: body);
    final data = response.data;
    if (data['success'] == true) {
      return User.fromJson(data['data']);
    } else {
      throw Exception(data['message'] ?? '更新失败');
    }
  }

  Future<String> uploadAvatar(File file) async {
    final formData = FormData.fromMap({
      'avatar': await MultipartFile.fromFile(
        file.path,
        filename: file.path.split('/').last,
      ),
    });

    final response = await _api.upload('/user/avatar/upload', formData);
    final data = response.data;
    if (data['success'] == true) {
      return data['data']['avatar_url'];
    } else {
      throw Exception(data['message'] ?? '上传失败');
    }
  }

  Future<void> registerFace(File file) async {
    final formData = FormData.fromMap({
      'face_image': await MultipartFile.fromFile(
        file.path,
        filename: file.path.split('/').last,
      ),
    });

    final response = await _api.upload('/user/face/register', formData);
    final data = response.data;
    if (data['success'] != true) {
      throw Exception(data['message'] ?? '人脸注册失败');
    }
  }

  Future<Map<String, dynamic>> getReminderSettings() async {
    final response = await _api.get('/settings/reminder');
    final data = response.data;
    if (data['success'] == true) {
      return data['data'];
    } else {
      throw Exception(data['message'] ?? '获取设置失败');
    }
  }

  Future<void> updateReminderSettings(String reminderTime) async {
    await _api.put('/settings/reminder', data: {
      'reminder_time': reminderTime,
    });
  }
}

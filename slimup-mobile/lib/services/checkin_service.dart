import 'dart:io';
import 'package:dio/dio.dart';
import '../models/check_in.dart';
import 'api_client.dart';

class CheckInService {
  final ApiClient _api = ApiClient();

  Future<CheckIn> uploadCheckIn(File photo, {String? note}) async {
    final formData = FormData.fromMap({
      'photo': await MultipartFile.fromFile(
        photo.path,
        filename: photo.path.split('/').last,
      ),
      if (note != null) 'note': note,
    });

    final response = await _api.upload('/checkin/upload', formData);
    final data = response.data;
    if (data['success'] == true) {
      return CheckIn.fromJson(data['data']);
    } else {
      throw Exception(data['message'] ?? '打卡失败');
    }
  }

  Future<CheckIn?> getTodayCheckIn() async {
    final response = await _api.get('/checkin/today');
    final data = response.data;
    if (data['success'] == true && data['data']['checked'] == true) {
      return CheckIn.fromJson(data['data']['record']);
    }
    return null;
  }

  Future<List<CheckIn>> getCheckInList({int? planId, String? month}) async {
    final params = <String, dynamic>{};
    if (planId != null) params['plan_id'] = planId;
    if (month != null) params['month'] = month;

    final response = await _api.get('/checkin/list', queryParameters: params);
    final data = response.data;
    if (data['success'] == true) {
      final records = data['data']['records'] as List;
      return records.map((r) => CheckIn.fromJson(r)).toList();
    } else {
      throw Exception(data['message'] ?? '获取记录失败');
    }
  }

  Future<Map<String, dynamic>> getCalendarData(String month) async {
    final response = await _api.get('/checkin/calendar', 
        queryParameters: {'month': month});
    final data = response.data;
    if (data['success'] == true) {
      return data['data'];
    } else {
      throw Exception(data['message'] ?? '获取日历数据失败');
    }
  }
}

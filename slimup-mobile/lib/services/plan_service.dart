import '../models/tracking_plan.dart';
import 'api_client.dart';

class PlanService {
  final ApiClient _api = ApiClient();

  Future<TrackingPlan?> getCurrentPlan() async {
    try {
      final response = await _api.get('/plan/current');
      final data = response.data;
      if (data['success'] == true && data['data'] != null) {
        return TrackingPlan.fromJson(data['data']);
      }
      return null;
    } catch (e) {
      return null;
    }
  }

  Future<TrackingPlan> createPlan(String mode, {String reminderTime = '21:00'}) async {
    final response = await _api.post('/plan/create', data: {
      'mode': mode,
      'reminder_time': reminderTime,
    });

    final data = response.data;
    if (data['success'] == true) {
      return TrackingPlan.fromJson(data['data']);
    } else {
      throw Exception(data['message'] ?? '创建计划失败');
    }
  }

  Future<String> upgradePlan(int planId) async {
    final response = await _api.post('/plan/$planId/upgrade');
    final data = response.data;
    if (data['success'] == true) {
      return data['data']['payment_url'] ?? '';
    } else {
      throw Exception(data['message'] ?? '升级失败');
    }
  }
}

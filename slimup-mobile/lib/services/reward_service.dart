import '../models/reward.dart';
import 'api_client.dart';

class RewardService {
  final ApiClient _api = ApiClient();

  Future<RewardPool> getPoolInfo() async {
    final response = await _api.get('/reward/pool');
    final data = response.data;
    if (data['success'] == true) {
      return RewardPool.fromJson(data['data']);
    } else {
      throw Exception(data['message'] ?? '获取奖励池信息失败');
    }
  }

  Future<List<Reward>> getMyRewards({int page = 1, int size = 20}) async {
    final response = await _api.get('/reward/my', queryParameters: {
      'page': page,
      'size': size,
    });
    final data = response.data;
    if (data['success'] == true) {
      final items = data['data']['items'] as List;
      return items.map((r) => Reward.fromJson(r)).toList();
    } else {
      throw Exception(data['message'] ?? '获取奖励记录失败');
    }
  }
}

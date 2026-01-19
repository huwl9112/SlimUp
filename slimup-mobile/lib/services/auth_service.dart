import '../models/user.dart';
import 'api_client.dart';

class AuthService {
  final ApiClient _api = ApiClient();

  Future<void> sendSmsCode(String phone) async {
    await _api.post('/auth/sms/send', data: {'phone': phone});
  }

  Future<LoginResponse> login(String phone, String code) async {
    final response = await _api.post('/auth/login', data: {
      'phone': phone,
      'code': code,
    });

    final data = response.data;
    if (data['success'] == true) {
      return LoginResponse.fromJson(data['data']);
    } else {
      throw Exception(data['message'] ?? '登录失败');
    }
  }

  Future<void> logout() async {
    await _api.post('/auth/logout');
  }
}

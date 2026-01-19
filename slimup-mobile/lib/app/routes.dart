import 'package:flutter/material.dart';

import '../pages/splash/splash_page.dart';
import '../pages/auth/login_page.dart';
import '../pages/auth/verify_code_page.dart';
import '../pages/profile/profile_setup_page.dart';
import '../pages/profile/profile_edit_page.dart';
import '../pages/mode/mode_select_page.dart';
import '../pages/mode/payment_page.dart';
import '../pages/home/home_page.dart';
import '../pages/checkin/checkin_page.dart';
import '../pages/checkin/checkin_history_page.dart';
import '../pages/checkin/camera_page.dart';
import '../pages/settlement/settlement_page.dart';
import '../pages/reward/reward_pool_page.dart';
import '../pages/settings/settings_page.dart';

class AppRoutes {
  static const String splash = '/';
  static const String login = '/login';
  static const String verifyCode = '/verify-code';
  static const String profileSetup = '/profile-setup';
  static const String profileEdit = '/profile-edit';
  static const String modeSelect = '/mode-select';
  static const String payment = '/payment';
  static const String home = '/home';
  static const String checkin = '/checkin';
  static const String checkinHistory = '/checkin-history';
  static const String camera = '/camera';
  static const String settlement = '/settlement';
  static const String rewardPool = '/reward-pool';
  static const String settings = '/settings';

  static Route<dynamic> generateRoute(RouteSettings settings) {
    switch (settings.name) {
      case splash:
        return MaterialPageRoute(builder: (_) => const SplashPage());
      case login:
        return MaterialPageRoute(builder: (_) => const LoginPage());
      case verifyCode:
        final phone = settings.arguments as String;
        return MaterialPageRoute(builder: (_) => VerifyCodePage(phone: phone));
      case profileSetup:
        return MaterialPageRoute(builder: (_) => const ProfileSetupPage());
      case profileEdit:
        return MaterialPageRoute(builder: (_) => const ProfileEditPage());
      case modeSelect:
        return MaterialPageRoute(builder: (_) => const ModeSelectPage());
      case payment:
        final planId = settings.arguments as int;
        return MaterialPageRoute(builder: (_) => PaymentPage(planId: planId));
      case home:
        return MaterialPageRoute(builder: (_) => const HomePage());
      case checkin:
        return MaterialPageRoute(builder: (_) => const CheckInPage());
      case checkinHistory:
        return MaterialPageRoute(builder: (_) => const CheckInHistoryPage());
      case camera:
        return MaterialPageRoute(builder: (_) => const CameraPage());
      case settlement:
        final planId = settings.arguments as int;
        return MaterialPageRoute(builder: (_) => SettlementPage(planId: planId));
      case rewardPool:
        return MaterialPageRoute(builder: (_) => const RewardPoolPage());
      case AppRoutes.settings:
        return MaterialPageRoute(builder: (_) => const SettingsPage());
      default:
        return MaterialPageRoute(
          builder: (_) => Scaffold(
            body: Center(child: Text('页面不存在: ${settings.name}')),
          ),
        );
    }
  }
}

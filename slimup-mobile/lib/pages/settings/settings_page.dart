import 'package:flutter/material.dart';
import 'package:flutter_screenutil/flutter_screenutil.dart';
import 'package:fluttertoast/fluttertoast.dart';
import 'package:provider/provider.dart';

import '../../app/routes.dart';
import '../../app/theme.dart';
import '../../providers/auth_provider.dart';
import '../../providers/user_provider.dart';
import '../../providers/plan_provider.dart';

class SettingsPage extends StatelessWidget {
  const SettingsPage({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('设置'),
      ),
      body: Consumer2<UserProvider, PlanProvider>(
        builder: (context, userProvider, planProvider, child) {
          final user = userProvider.user;
          final plan = planProvider.currentPlan;

          return ListView(
            children: [
              // Profile section
              _buildSection(
                title: '个人信息',
                children: [
                  ListTile(
                    leading: CircleAvatar(
                      backgroundImage: user?.avatarUrl != null
                          ? NetworkImage(user!.avatarUrl!)
                          : null,
                      child: user?.avatarUrl == null
                          ? const Icon(Icons.person)
                          : null,
                    ),
                    title: Text(user?.nickname ?? '未设置昵称'),
                    subtitle: Text(user?.phone ?? ''),
                    trailing: const Icon(Icons.chevron_right),
                    onTap: () => Navigator.pushNamed(context, AppRoutes.profileEdit),
                  ),
                ],
              ),

              // Plan section
              if (plan != null) ...[
                _buildSection(
                  title: '追踪设置',
                  children: [
                    ListTile(
                      leading: const Icon(Icons.track_changes),
                      title: const Text('当前模式'),
                      trailing: Text(
                        plan.isPaid ? '付费追踪' : '免费追踪',
                        style: TextStyle(color: AppTheme.textSecondary),
                      ),
                    ),
                    if (plan.isPaid)
                      ListTile(
                        leading: const Icon(Icons.access_time),
                        title: const Text('提醒时间'),
                        trailing: Text(
                          plan.reminderTime ?? '21:00',
                          style: TextStyle(color: AppTheme.textSecondary),
                        ),
                        onTap: () => _showTimePicker(context),
                      ),
                    if (plan.isFree)
                      ListTile(
                        leading: const Icon(Icons.upgrade),
                        title: const Text('升级到付费模式'),
                        trailing: const Icon(Icons.chevron_right),
                        onTap: () => Navigator.pushNamed(
                          context,
                          AppRoutes.payment,
                          arguments: plan.id,
                        ),
                      ),
                  ],
                ),
              ],

              // Other section
              _buildSection(
                title: '其他',
                children: [
                  ListTile(
                    leading: const Icon(Icons.card_giftcard),
                    title: const Text('奖励池'),
                    trailing: const Icon(Icons.chevron_right),
                    onTap: () => Navigator.pushNamed(context, AppRoutes.rewardPool),
                  ),
                  ListTile(
                    leading: const Icon(Icons.help_outline),
                    title: const Text('帮助与反馈'),
                    trailing: const Icon(Icons.chevron_right),
                    onTap: () {
                      Fluttertoast.showToast(msg: '即将上线');
                    },
                  ),
                  ListTile(
                    leading: const Icon(Icons.info_outline),
                    title: const Text('关于我们'),
                    trailing: Text(
                      'v1.0.0',
                      style: TextStyle(color: AppTheme.textSecondary),
                    ),
                  ),
                ],
              ),

              // Logout
              Padding(
                padding: EdgeInsets.all(24.w),
                child: OutlinedButton(
                  onPressed: () => _logout(context),
                  style: OutlinedButton.styleFrom(
                    foregroundColor: AppTheme.errorColor,
                    side: const BorderSide(color: AppTheme.errorColor),
                  ),
                  child: const Text('退出登录'),
                ),
              ),
            ],
          );
        },
      ),
    );
  }

  Widget _buildSection({required String title, required List<Widget> children}) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Padding(
          padding: EdgeInsets.fromLTRB(16.w, 16.h, 16.w, 8.h),
          child: Text(
            title,
            style: TextStyle(
              color: AppTheme.textSecondary,
              fontSize: 13.sp,
            ),
          ),
        ),
        Container(
          color: Colors.white,
          child: Column(children: children),
        ),
      ],
    );
  }

  void _showTimePicker(BuildContext context) async {
    final time = await showTimePicker(
      context: context,
      initialTime: const TimeOfDay(hour: 21, minute: 0),
    );

    if (time != null) {
      // TODO: Update reminder time via API
      Fluttertoast.showToast(msg: '提醒时间已更新为 ${time.format(context)}');
    }
  }

  void _logout(BuildContext context) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('退出登录'),
        content: const Text('确定要退出登录吗？'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context, false),
            child: const Text('取消'),
          ),
          TextButton(
            onPressed: () => Navigator.pop(context, true),
            child: const Text('退出'),
          ),
        ],
      ),
    );

    if (confirmed == true && context.mounted) {
      await context.read<AuthProvider>().logout();
      context.read<UserProvider>().clearUser();
      context.read<PlanProvider>().clearPlan();

      Navigator.pushNamedAndRemoveUntil(
        context,
        AppRoutes.login,
        (route) => false,
      );
    }
  }
}

import 'package:flutter/material.dart';
import 'package:flutter_screenutil/flutter_screenutil.dart';

import '../../app/theme.dart';

class RewardPoolPage extends StatelessWidget {
  const RewardPoolPage({super.key});

  @override
  Widget build(BuildContext context) {
    // TODO: Load reward pool data from API
    return Scaffold(
      appBar: AppBar(
        title: const Text('奖励池'),
      ),
      body: SingleChildScrollView(
        padding: EdgeInsets.all(16.w),
        child: Column(
          children: [
            // Pool balance card
            Card(
              color: AppTheme.accentColor,
              child: Padding(
                padding: EdgeInsets.all(24.w),
                child: Column(
                  children: [
                    Text(
                      '当前奖励池',
                      style: TextStyle(
                        color: Colors.white.withOpacity(0.8),
                        fontSize: 14.sp,
                      ),
                    ),
                    SizedBox(height: 8.h),
                    Text(
                      '¥15,000.00',
                      style: TextStyle(
                        color: Colors.white,
                        fontSize: 36.sp,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                    SizedBox(height: 16.h),
                    Container(
                      padding: EdgeInsets.symmetric(horizontal: 12.w, vertical: 6.h),
                      decoration: BoxDecoration(
                        color: Colors.white.withOpacity(0.2),
                        borderRadius: BorderRadius.circular(20.r),
                      ),
                      child: Text(
                        '下次分配: 2026-02-01',
                        style: TextStyle(
                          color: Colors.white,
                          fontSize: 12.sp,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ),
            SizedBox(height: 16.h),

            // Rules card
            Card(
              child: Padding(
                padding: EdgeInsets.all(16.w),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text('分配规则', style: Theme.of(context).textTheme.titleMedium),
                    SizedBox(height: 16.h),
                    _buildRuleItem(
                      icon: Icons.emoji_events,
                      title: '优秀用户标准',
                      description: '连续打卡30天 + 超额完成目标(≥120%)',
                    ),
                    _buildRuleItem(
                      icon: Icons.calendar_today,
                      title: '分配时间',
                      description: '每月1号进行上月优秀用户评选和奖励分配',
                    ),
                    _buildRuleItem(
                      icon: Icons.calculate,
                      title: '分配方式',
                      description: '奖励池余额的50%按优秀用户数平均分配',
                    ),
                    _buildRuleItem(
                      icon: Icons.account_balance_wallet,
                      title: '发放方式',
                      description: '奖励通过原支付渠道发放至您的账户',
                    ),
                  ],
                ),
              ),
            ),
            SizedBox(height: 16.h),

            // My rewards
            Card(
              child: Padding(
                padding: EdgeInsets.all(16.w),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        Text('我的奖励', style: Theme.of(context).textTheme.titleMedium),
                        TextButton(
                          onPressed: () {},
                          child: const Text('查看全部'),
                        ),
                      ],
                    ),
                    const Divider(),
                    Center(
                      child: Padding(
                        padding: EdgeInsets.all(24.w),
                        child: Column(
                          children: [
                            Icon(Icons.inbox, size: 48.w, color: AppTheme.textHint),
                            SizedBox(height: 8.h),
                            Text(
                              '暂无奖励记录',
                              style: TextStyle(color: AppTheme.textSecondary),
                            ),
                            SizedBox(height: 4.h),
                            Text(
                              '努力打卡，争做优秀用户！',
                              style: TextStyle(
                                color: AppTheme.textHint,
                                fontSize: 12.sp,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildRuleItem({
    required IconData icon,
    required String title,
    required String description,
  }) {
    return Padding(
      padding: EdgeInsets.only(bottom: 16.h),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            padding: EdgeInsets.all(8.w),
            decoration: BoxDecoration(
              color: AppTheme.accentColor.withOpacity(0.1),
              borderRadius: BorderRadius.circular(8.r),
            ),
            child: Icon(icon, color: AppTheme.accentColor, size: 20.w),
          ),
          SizedBox(width: 12.w),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  title,
                  style: TextStyle(
                    fontWeight: FontWeight.w600,
                    fontSize: 14.sp,
                  ),
                ),
                SizedBox(height: 4.h),
                Text(
                  description,
                  style: TextStyle(
                    color: AppTheme.textSecondary,
                    fontSize: 12.sp,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

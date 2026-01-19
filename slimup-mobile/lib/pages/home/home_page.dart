import 'package:flutter/material.dart';
import 'package:flutter_screenutil/flutter_screenutil.dart';
import 'package:provider/provider.dart';
import 'package:intl/intl.dart';

import '../../app/routes.dart';
import '../../app/theme.dart';
import '../../providers/plan_provider.dart';
import '../../providers/checkin_provider.dart';
import '../../providers/user_provider.dart';

class HomePage extends StatefulWidget {
  const HomePage({super.key});

  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {
  @override
  void initState() {
    super.initState();
    _loadData();
  }

  Future<void> _loadData() async {
    final planProvider = context.read<PlanProvider>();
    final checkInProvider = context.read<CheckInProvider>();
    
    await planProvider.loadCurrentPlan();
    await checkInProvider.loadTodayCheckIn();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('瘦了么'),
        automaticallyImplyLeading: false,
        actions: [
          IconButton(
            icon: const Icon(Icons.history),
            onPressed: () => Navigator.pushNamed(context, AppRoutes.checkinHistory),
          ),
          IconButton(
            icon: const Icon(Icons.settings),
            onPressed: () => Navigator.pushNamed(context, AppRoutes.settings),
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: _loadData,
        child: Consumer2<PlanProvider, CheckInProvider>(
          builder: (context, planProvider, checkInProvider, child) {
            final plan = planProvider.currentPlan;

            if (plan == null) {
              return _buildNoPlan();
            }

            return SingleChildScrollView(
              physics: const AlwaysScrollableScrollPhysics(),
              padding: EdgeInsets.all(16.w),
              child: Column(
                children: [
                  _buildStatusCard(plan),
                  SizedBox(height: 16.h),
                  _buildProgressCard(plan),
                  SizedBox(height: 16.h),
                  _buildCheckInCard(checkInProvider),
                  SizedBox(height: 24.h),
                  _buildCheckInButton(checkInProvider),
                ],
              ),
            );
          },
        ),
      ),
    );
  }

  Widget _buildNoPlan() {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(Icons.fitness_center, size: 64.w, color: AppTheme.textHint),
          SizedBox(height: 16.h),
          Text('暂无追踪计划', style: Theme.of(context).textTheme.titleMedium),
          SizedBox(height: 24.h),
          ElevatedButton(
            onPressed: () => Navigator.pushNamed(context, AppRoutes.modeSelect),
            child: const Text('创建计划'),
          ),
        ],
      ),
    );
  }

  Widget _buildStatusCard(plan) {
    final isPaid = plan.isPaid;
    return Card(
      child: Padding(
        padding: EdgeInsets.all(16.w),
        child: Row(
          children: [
            Container(
              padding: EdgeInsets.all(12.w),
              decoration: BoxDecoration(
                color: (isPaid ? AppTheme.accentColor : AppTheme.primaryColor)
                    .withOpacity(0.1),
                borderRadius: BorderRadius.circular(12.r),
              ),
              child: Icon(
                isPaid ? Icons.verified : Icons.track_changes,
                color: isPaid ? AppTheme.accentColor : AppTheme.primaryColor,
                size: 32.w,
              ),
            ),
            SizedBox(width: 16.w),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    children: [
                      Text(
                        isPaid ? '付费追踪中' : '免费追踪中',
                        style: Theme.of(context).textTheme.titleMedium,
                      ),
                      if (isPaid) ...[
                        SizedBox(width: 8.w),
                        Container(
                          padding: EdgeInsets.symmetric(
                            horizontal: 6.w,
                            vertical: 2.h,
                          ),
                          decoration: BoxDecoration(
                            color: AppTheme.accentColor,
                            borderRadius: BorderRadius.circular(4.r),
                          ),
                          child: Text(
                            '保证金 ¥100',
                            style: TextStyle(
                              color: Colors.white,
                              fontSize: 10.sp,
                            ),
                          ),
                        ),
                      ],
                    ],
                  ),
                  SizedBox(height: 4.h),
                  Text(
                    '剩余 ${plan.daysRemaining} 天',
                    style: TextStyle(
                      color: AppTheme.textSecondary,
                      fontSize: 14.sp,
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildProgressCard(plan) {
    return Card(
      child: Padding(
        padding: EdgeInsets.all(16.w),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('打卡进度', style: Theme.of(context).textTheme.titleMedium),
            SizedBox(height: 16.h),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceAround,
              children: [
                _buildProgressItem('已打卡', '${plan.checkedDays}', '天'),
                _buildProgressItem('目标', '${plan.totalDays}', '天'),
                _buildProgressItem(
                  '完成率',
                  '${(plan.progress * 100).toStringAsFixed(0)}',
                  '%',
                ),
              ],
            ),
            SizedBox(height: 16.h),
            ClipRRect(
              borderRadius: BorderRadius.circular(4.r),
              child: LinearProgressIndicator(
                value: plan.progress,
                backgroundColor: AppTheme.dividerColor,
                valueColor: const AlwaysStoppedAnimation<Color>(
                  AppTheme.primaryColor,
                ),
                minHeight: 8.h,
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildProgressItem(String label, String value, String unit) {
    return Column(
      children: [
        RichText(
          text: TextSpan(
            style: TextStyle(color: AppTheme.textPrimary),
            children: [
              TextSpan(
                text: value,
                style: TextStyle(
                  fontSize: 24.sp,
                  fontWeight: FontWeight.bold,
                ),
              ),
              TextSpan(
                text: unit,
                style: TextStyle(fontSize: 14.sp),
              ),
            ],
          ),
        ),
        SizedBox(height: 4.h),
        Text(
          label,
          style: TextStyle(
            color: AppTheme.textSecondary,
            fontSize: 12.sp,
          ),
        ),
      ],
    );
  }

  Widget _buildCheckInCard(CheckInProvider checkInProvider) {
    final today = checkInProvider.todayCheckIn;

    return Card(
      child: Padding(
        padding: EdgeInsets.all(16.w),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text('今日打卡', style: Theme.of(context).textTheme.titleMedium),
                Text(
                  DateFormat('MM月dd日').format(DateTime.now()),
                  style: TextStyle(
                    color: AppTheme.textSecondary,
                    fontSize: 14.sp,
                  ),
                ),
              ],
            ),
            SizedBox(height: 16.h),
            if (today != null) ...[
              Row(
                children: [
                  ClipRRect(
                    borderRadius: BorderRadius.circular(8.r),
                    child: Image.network(
                      today.photoUrl,
                      width: 60.w,
                      height: 60.w,
                      fit: BoxFit.cover,
                    ),
                  ),
                  SizedBox(width: 12.w),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            Icon(
                              Icons.check_circle,
                              color: AppTheme.primaryColor,
                              size: 20.w,
                            ),
                            SizedBox(width: 4.w),
                            Text(
                              '已打卡',
                              style: TextStyle(
                                color: AppTheme.primaryColor,
                                fontWeight: FontWeight.bold,
                              ),
                            ),
                            if (today.faceVerified) ...[
                              SizedBox(width: 8.w),
                              Container(
                                padding: EdgeInsets.symmetric(
                                  horizontal: 6.w,
                                  vertical: 2.h,
                                ),
                                decoration: BoxDecoration(
                                  color: AppTheme.primaryColor.withOpacity(0.1),
                                  borderRadius: BorderRadius.circular(4.r),
                                ),
                                child: Text(
                                  '已验证',
                                  style: TextStyle(
                                    color: AppTheme.primaryColor,
                                    fontSize: 10.sp,
                                  ),
                                ),
                              ),
                            ],
                          ],
                        ),
                        SizedBox(height: 4.h),
                        Text(
                          DateFormat('HH:mm').format(today.checkTime),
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
            ] else ...[
              Center(
                child: Column(
                  children: [
                    Icon(
                      Icons.camera_alt_outlined,
                      size: 48.w,
                      color: AppTheme.textHint,
                    ),
                    SizedBox(height: 8.h),
                    Text(
                      '今日尚未打卡',
                      style: TextStyle(
                        color: AppTheme.textSecondary,
                        fontSize: 14.sp,
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ],
        ),
      ),
    );
  }

  Widget _buildCheckInButton(CheckInProvider checkInProvider) {
    final hasCheckedIn = checkInProvider.hasCheckedInToday;

    return SizedBox(
      width: double.infinity,
      height: 56.h,
      child: ElevatedButton(
        onPressed: hasCheckedIn
            ? null
            : () => Navigator.pushNamed(context, AppRoutes.checkin),
        style: ElevatedButton.styleFrom(
          backgroundColor: hasCheckedIn ? AppTheme.textHint : AppTheme.primaryColor,
        ),
        child: Row(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Icon(hasCheckedIn ? Icons.check : Icons.camera_alt),
            SizedBox(width: 8.w),
            Text(hasCheckedIn ? '今日已打卡' : '立即打卡'),
          ],
        ),
      ),
    );
  }
}

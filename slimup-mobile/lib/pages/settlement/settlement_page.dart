import 'package:flutter/material.dart';
import 'package:flutter_screenutil/flutter_screenutil.dart';

import '../../app/theme.dart';

class SettlementPage extends StatelessWidget {
  final int planId;

  const SettlementPage({super.key, required this.planId});

  @override
  Widget build(BuildContext context) {
    // TODO: Load settlement data from API
    return Scaffold(
      appBar: AppBar(
        title: const Text('结算详情'),
      ),
      body: SingleChildScrollView(
        padding: EdgeInsets.all(16.w),
        child: Column(
          children: [
            // Result card
            Card(
              child: Padding(
                padding: EdgeInsets.all(24.w),
                child: Column(
                  children: [
                    Icon(
                      Icons.celebration,
                      size: 64.w,
                      color: AppTheme.primaryColor,
                    ),
                    SizedBox(height: 16.h),
                    Text(
                      '恭喜达成目标！',
                      style: TextStyle(
                        fontSize: 24.sp,
                        fontWeight: FontWeight.bold,
                        color: AppTheme.primaryColor,
                      ),
                    ),
                    SizedBox(height: 8.h),
                    Text(
                      '保证金将在3个工作日内退还',
                      style: TextStyle(
                        color: AppTheme.textSecondary,
                        fontSize: 14.sp,
                      ),
                    ),
                  ],
                ),
              ),
            ),
            SizedBox(height: 16.h),

            // Statistics card
            Card(
              child: Padding(
                padding: EdgeInsets.all(16.w),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text('追踪数据', style: Theme.of(context).textTheme.titleMedium),
                    SizedBox(height: 16.h),
                    _buildStatRow('开始体重', '75.0 kg'),
                    _buildStatRow('最终体重', '70.5 kg'),
                    _buildStatRow('目标减重', '5.0 kg'),
                    _buildStatRow('实际减重', '4.5 kg'),
                    const Divider(),
                    _buildStatRow('达成率', '90%', highlight: true),
                  ],
                ),
              ),
            ),
            SizedBox(height: 16.h),

            // Deposit status
            Card(
              child: Padding(
                padding: EdgeInsets.all(16.w),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text('保证金状态', style: Theme.of(context).textTheme.titleMedium),
                    SizedBox(height: 16.h),
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        Text('金额'),
                        Text('¥100.00', style: const TextStyle(fontWeight: FontWeight.bold)),
                      ],
                    ),
                    SizedBox(height: 8.h),
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        Text('状态'),
                        Container(
                          padding: EdgeInsets.symmetric(horizontal: 8.w, vertical: 4.h),
                          decoration: BoxDecoration(
                            color: AppTheme.primaryColor.withOpacity(0.1),
                            borderRadius: BorderRadius.circular(4.r),
                          ),
                          child: Text(
                            '退款中',
                            style: TextStyle(
                              color: AppTheme.primaryColor,
                              fontSize: 12.sp,
                            ),
                          ),
                        ),
                      ],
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

  Widget _buildStatRow(String label, String value, {bool highlight = false}) {
    return Padding(
      padding: EdgeInsets.symmetric(vertical: 8.h),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(label, style: TextStyle(color: AppTheme.textSecondary)),
          Text(
            value,
            style: TextStyle(
              fontWeight: highlight ? FontWeight.bold : FontWeight.normal,
              color: highlight ? AppTheme.primaryColor : null,
              fontSize: highlight ? 18.sp : null,
            ),
          ),
        ],
      ),
    );
  }
}

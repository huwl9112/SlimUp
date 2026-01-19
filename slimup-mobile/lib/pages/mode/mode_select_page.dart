import 'package:flutter/material.dart';
import 'package:flutter_screenutil/flutter_screenutil.dart';
import 'package:fluttertoast/fluttertoast.dart';
import 'package:provider/provider.dart';

import '../../app/routes.dart';
import '../../app/theme.dart';
import '../../providers/plan_provider.dart';
import '../../widgets/loading_overlay.dart';

class ModeSelectPage extends StatefulWidget {
  const ModeSelectPage({super.key});

  @override
  State<ModeSelectPage> createState() => _ModeSelectPageState();
}

class _ModeSelectPageState extends State<ModeSelectPage> {
  String? _selectedMode;
  bool _isCreating = false;

  Future<void> _createPlan() async {
    if (_selectedMode == null) {
      Fluttertoast.showToast(msg: '请选择追踪模式');
      return;
    }

    setState(() => _isCreating = true);

    try {
      final planProvider = context.read<PlanProvider>();
      await planProvider.createPlan(_selectedMode!);

      if (!mounted) return;

      if (_selectedMode == 'paid') {
        // Navigate to payment page
        Navigator.pushReplacementNamed(
          context,
          AppRoutes.payment,
          arguments: planProvider.currentPlan!.id,
        );
      } else {
        Navigator.pushReplacementNamed(context, AppRoutes.home);
      }
    } catch (e) {
      Fluttertoast.showToast(msg: '创建失败：${e.toString()}');
    } finally {
      setState(() => _isCreating = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return LoadingOverlay(
      isLoading: _isCreating,
      child: Scaffold(
        appBar: AppBar(
          title: const Text('选择追踪模式'),
          automaticallyImplyLeading: false,
        ),
        body: Padding(
          padding: EdgeInsets.all(24.w),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                '选择适合你的追踪方式',
                style: Theme.of(context).textTheme.titleLarge,
              ),
              SizedBox(height: 24.h),

              // Free mode card
              _buildModeCard(
                mode: 'free',
                title: '免费追踪',
                subtitle: '轻松记录，自由打卡',
                features: [
                  '每日上传照片打卡',
                  '查看打卡日历记录',
                  '无任何费用',
                ],
                price: '免费',
                color: AppTheme.primaryColor,
              ),
              SizedBox(height: 16.h),

              // Paid mode card
              _buildModeCard(
                mode: 'paid',
                title: '付费追踪',
                subtitle: '激励监督，达标退款',
                features: [
                  '100元保证金激励',
                  '人脸验证防作弊',
                  '未打卡电话提醒',
                  '达标退还保证金',
                  '优秀用户获奖金',
                ],
                price: '¥100 保证金',
                color: AppTheme.accentColor,
                recommended: true,
              ),

              const Spacer(),

              ElevatedButton(
                onPressed: _selectedMode != null ? _createPlan : null,
                child: const Text('开始追踪'),
              ),
              SizedBox(height: 16.h),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildModeCard({
    required String mode,
    required String title,
    required String subtitle,
    required List<String> features,
    required String price,
    required Color color,
    bool recommended = false,
  }) {
    final isSelected = _selectedMode == mode;

    return GestureDetector(
      onTap: () => setState(() => _selectedMode = mode),
      child: Container(
        padding: EdgeInsets.all(16.w),
        decoration: BoxDecoration(
          color: Colors.white,
          borderRadius: BorderRadius.circular(16.r),
          border: Border.all(
            color: isSelected ? color : AppTheme.dividerColor,
            width: isSelected ? 2 : 1,
          ),
          boxShadow: isSelected
              ? [BoxShadow(color: color.withOpacity(0.2), blurRadius: 8)]
              : null,
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Container(
                  padding: EdgeInsets.symmetric(horizontal: 12.w, vertical: 6.h),
                  decoration: BoxDecoration(
                    color: color.withOpacity(0.1),
                    borderRadius: BorderRadius.circular(8.r),
                  ),
                  child: Text(
                    price,
                    style: TextStyle(
                      color: color,
                      fontWeight: FontWeight.bold,
                    ),
                  ),
                ),
                if (recommended) ...[
                  SizedBox(width: 8.w),
                  Container(
                    padding: EdgeInsets.symmetric(horizontal: 8.w, vertical: 4.h),
                    decoration: BoxDecoration(
                      color: AppTheme.accentColor,
                      borderRadius: BorderRadius.circular(4.r),
                    ),
                    child: Text(
                      '推荐',
                      style: TextStyle(
                        color: Colors.white,
                        fontSize: 10.sp,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                  ),
                ],
                const Spacer(),
                if (isSelected)
                  Icon(Icons.check_circle, color: color, size: 24.w),
              ],
            ),
            SizedBox(height: 12.h),
            Text(title, style: Theme.of(context).textTheme.titleMedium),
            SizedBox(height: 4.h),
            Text(
              subtitle,
              style: TextStyle(color: AppTheme.textSecondary, fontSize: 12.sp),
            ),
            SizedBox(height: 12.h),
            ...features.map((f) => Padding(
              padding: EdgeInsets.only(bottom: 4.h),
              child: Row(
                children: [
                  Icon(Icons.check, color: color, size: 16.w),
                  SizedBox(width: 8.w),
                  Text(f, style: TextStyle(fontSize: 13.sp)),
                ],
              ),
            )),
          ],
        ),
      ),
    );
  }
}

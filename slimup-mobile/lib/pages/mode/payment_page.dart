import 'package:flutter/material.dart';
import 'package:flutter_screenutil/flutter_screenutil.dart';
import 'package:fluttertoast/fluttertoast.dart';

import '../../app/routes.dart';
import '../../app/theme.dart';
import '../../widgets/loading_overlay.dart';

class PaymentPage extends StatefulWidget {
  final int planId;

  const PaymentPage({super.key, required this.planId});

  @override
  State<PaymentPage> createState() => _PaymentPageState();
}

class _PaymentPageState extends State<PaymentPage> {
  bool _isLoading = false;

  Future<void> _pay() async {
    setState(() => _isLoading = true);

    try {
      // TODO: Call API to get payment string
      // TODO: Call Alipay SDK
      
      // Simulate payment success
      await Future.delayed(const Duration(seconds: 2));

      if (!mounted) return;

      Fluttertoast.showToast(msg: '支付成功！');
      Navigator.pushReplacementNamed(context, AppRoutes.home);
    } catch (e) {
      Fluttertoast.showToast(msg: '支付失败：${e.toString()}');
    } finally {
      setState(() => _isLoading = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return LoadingOverlay(
      isLoading: _isLoading,
      message: '正在支付...',
      child: Scaffold(
        appBar: AppBar(
          title: const Text('支付保证金'),
        ),
        body: Padding(
          padding: EdgeInsets.all(24.w),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // Amount card
              Card(
                child: Padding(
                  padding: EdgeInsets.all(24.w),
                  child: Column(
                    children: [
                      Text(
                        '保证金金额',
                        style: TextStyle(
                          color: AppTheme.textSecondary,
                          fontSize: 14.sp,
                        ),
                      ),
                      SizedBox(height: 8.h),
                      Text(
                        '¥100.00',
                        style: TextStyle(
                          fontSize: 36.sp,
                          fontWeight: FontWeight.bold,
                          color: AppTheme.accentColor,
                        ),
                      ),
                    ],
                  ),
                ),
              ),
              SizedBox(height: 24.h),

              // Rules
              Text('保证金规则', style: Theme.of(context).textTheme.titleMedium),
              SizedBox(height: 12.h),
              _buildRuleItem('1', '支付100元保证金开启付费追踪'),
              _buildRuleItem('2', '每天需上传带正脸的减重相关照片'),
              _buildRuleItem('3', '未打卡将收到电话提醒'),
              _buildRuleItem('4', '30天后，达成目标退还保证金'),
              _buildRuleItem('5', '未达成目标，保证金进入奖励池'),
              _buildRuleItem('6', '表现优秀可获得额外奖金'),

              const Spacer(),

              // Terms
              Row(
                children: [
                  Icon(Icons.check_circle, 
                       color: AppTheme.primaryColor, size: 18.w),
                  SizedBox(width: 8.w),
                  Expanded(
                    child: Text(
                      '我已阅读并同意《付费追踪服务协议》',
                      style: TextStyle(
                        color: AppTheme.textSecondary,
                        fontSize: 12.sp,
                      ),
                    ),
                  ),
                ],
              ),
              SizedBox(height: 16.h),

              // Pay button
              SizedBox(
                width: double.infinity,
                height: 48.h,
                child: ElevatedButton(
                  onPressed: _pay,
                  style: ElevatedButton.styleFrom(
                    backgroundColor: AppTheme.accentColor,
                  ),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      Image.asset(
                        'assets/icons/alipay.png',
                        width: 24.w,
                        height: 24.w,
                        errorBuilder: (_, __, ___) => 
                            Icon(Icons.payment, size: 24.w),
                      ),
                      SizedBox(width: 8.w),
                      const Text('支付宝支付'),
                    ],
                  ),
                ),
              ),
              SizedBox(height: 16.h),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildRuleItem(String num, String text) {
    return Padding(
      padding: EdgeInsets.only(bottom: 8.h),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            width: 20.w,
            height: 20.w,
            decoration: BoxDecoration(
              color: AppTheme.primaryColor.withOpacity(0.1),
              borderRadius: BorderRadius.circular(10.r),
            ),
            child: Center(
              child: Text(
                num,
                style: TextStyle(
                  color: AppTheme.primaryColor,
                  fontSize: 11.sp,
                  fontWeight: FontWeight.bold,
                ),
              ),
            ),
          ),
          SizedBox(width: 8.w),
          Expanded(
            child: Text(
              text,
              style: TextStyle(
                color: AppTheme.textPrimary,
                fontSize: 13.sp,
              ),
            ),
          ),
        ],
      ),
    );
  }
}

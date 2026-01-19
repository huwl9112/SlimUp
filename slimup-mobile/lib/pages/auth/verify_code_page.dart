import 'dart:async';
import 'package:flutter/material.dart';
import 'package:flutter_screenutil/flutter_screenutil.dart';
import 'package:fluttertoast/fluttertoast.dart';
import 'package:provider/provider.dart';

import '../../app/routes.dart';
import '../../app/theme.dart';
import '../../providers/auth_provider.dart';
import '../../providers/user_provider.dart';
import '../../widgets/loading_overlay.dart';

class VerifyCodePage extends StatefulWidget {
  final String phone;

  const VerifyCodePage({super.key, required this.phone});

  @override
  State<VerifyCodePage> createState() => _VerifyCodePageState();
}

class _VerifyCodePageState extends State<VerifyCodePage> {
  final _codeController = TextEditingController();
  Timer? _timer;
  int _countdown = 60;

  @override
  void initState() {
    super.initState();
    _startCountdown();
  }

  @override
  void dispose() {
    _codeController.dispose();
    _timer?.cancel();
    super.dispose();
  }

  void _startCountdown() {
    _countdown = 60;
    _timer = Timer.periodic(const Duration(seconds: 1), (timer) {
      setState(() {
        if (_countdown > 0) {
          _countdown--;
        } else {
          timer.cancel();
        }
      });
    });
  }

  Future<void> _resendCode() async {
    if (_countdown > 0) return;

    final authProvider = context.read<AuthProvider>();
    try {
      await authProvider.sendSmsCode(widget.phone);
      _startCountdown();
      Fluttertoast.showToast(msg: '验证码已重新发送');
    } catch (e) {
      Fluttertoast.showToast(msg: '发送失败：${e.toString()}');
    }
  }

  Future<void> _login() async {
    final code = _codeController.text;
    if (code.length != 6) {
      Fluttertoast.showToast(msg: '请输入6位验证码');
      return;
    }

    final authProvider = context.read<AuthProvider>();
    try {
      final response = await authProvider.login(widget.phone, code);
      
      if (!mounted) return;

      // Load user profile
      final userProvider = context.read<UserProvider>();
      await userProvider.loadProfile();

      if (!mounted) return;

      if (response.profileCompleted) {
        Navigator.pushNamedAndRemoveUntil(
          context,
          AppRoutes.home,
          (route) => false,
        );
      } else {
        Navigator.pushNamedAndRemoveUntil(
          context,
          AppRoutes.profileSetup,
          (route) => false,
        );
      }
    } catch (e) {
      Fluttertoast.showToast(msg: '登录失败：${e.toString()}');
    }
  }

  @override
  Widget build(BuildContext context) {
    return Consumer<AuthProvider>(
      builder: (context, authProvider, child) {
        return LoadingOverlay(
          isLoading: authProvider.isLoading,
          child: Scaffold(
            appBar: AppBar(
              title: const Text('验证码登录'),
            ),
            body: Padding(
              padding: EdgeInsets.all(24.w),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    '验证码已发送至',
                    style: TextStyle(
                      fontSize: 14.sp,
                      color: AppTheme.textSecondary,
                    ),
                  ),
                  SizedBox(height: 4.h),
                  Text(
                    widget.phone,
                    style: TextStyle(
                      fontSize: 20.sp,
                      fontWeight: FontWeight.bold,
                    ),
                  ),
                  SizedBox(height: 32.h),
                  TextFormField(
                    controller: _codeController,
                    keyboardType: TextInputType.number,
                    maxLength: 6,
                    textAlign: TextAlign.center,
                    style: TextStyle(
                      fontSize: 24.sp,
                      letterSpacing: 8.w,
                    ),
                    decoration: const InputDecoration(
                      hintText: '请输入验证码',
                      counterText: '',
                    ),
                  ),
                  SizedBox(height: 16.h),
                  Center(
                    child: TextButton(
                      onPressed: _countdown > 0 ? null : _resendCode,
                      child: Text(
                        _countdown > 0 ? '${_countdown}秒后可重新发送' : '重新发送验证码',
                        style: TextStyle(
                          color: _countdown > 0
                              ? AppTheme.textHint
                              : AppTheme.primaryColor,
                        ),
                      ),
                    ),
                  ),
                  SizedBox(height: 32.h),
                  LoadingButton(
                    isLoading: authProvider.isLoading,
                    onPressed: _login,
                    text: '登录',
                  ),
                ],
              ),
            ),
          ),
        );
      },
    );
  }
}

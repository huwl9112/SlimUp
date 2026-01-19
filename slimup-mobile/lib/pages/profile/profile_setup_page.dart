import 'dart:io';
import 'package:flutter/material.dart';
import 'package:flutter_screenutil/flutter_screenutil.dart';
import 'package:fluttertoast/fluttertoast.dart';
import 'package:image_picker/image_picker.dart';
import 'package:provider/provider.dart';

import '../../app/routes.dart';
import '../../app/theme.dart';
import '../../providers/user_provider.dart';
import '../../widgets/loading_overlay.dart';

class ProfileSetupPage extends StatefulWidget {
  const ProfileSetupPage({super.key});

  @override
  State<ProfileSetupPage> createState() => _ProfileSetupPageState();
}

class _ProfileSetupPageState extends State<ProfileSetupPage> {
  final _formKey = GlobalKey<FormState>();
  final _nicknameController = TextEditingController();
  final _weightController = TextEditingController();
  final _targetController = TextEditingController();
  File? _avatarFile;
  bool _isSubmitting = false;

  @override
  void dispose() {
    _nicknameController.dispose();
    _weightController.dispose();
    _targetController.dispose();
    super.dispose();
  }

  Future<void> _pickAvatar() async {
    final picker = ImagePicker();
    final image = await picker.pickImage(
      source: ImageSource.gallery,
      maxWidth: 800,
      maxHeight: 800,
      imageQuality: 85,
    );

    if (image != null) {
      setState(() {
        _avatarFile = File(image.path);
      });
    }
  }

  Future<void> _submit() async {
    if (!_formKey.currentState!.validate()) return;

    setState(() => _isSubmitting = true);

    try {
      final userProvider = context.read<UserProvider>();

      // Upload avatar first
      if (_avatarFile != null) {
        await userProvider.uploadAvatar(_avatarFile!);
        // Register face from avatar
        await userProvider.registerFace(_avatarFile!);
      }

      // Update profile
      await userProvider.updateProfile(
        nickname: _nicknameController.text,
        initialWeight: double.parse(_weightController.text),
        targetLoss: double.parse(_targetController.text),
      );

      if (!mounted) return;

      Navigator.pushReplacementNamed(context, AppRoutes.modeSelect);
    } catch (e) {
      Fluttertoast.showToast(msg: '保存失败：${e.toString()}');
    } finally {
      setState(() => _isSubmitting = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return LoadingOverlay(
      isLoading: _isSubmitting,
      message: '正在保存...',
      child: Scaffold(
        appBar: AppBar(
          title: const Text('完善个人资料'),
          automaticallyImplyLeading: false,
        ),
        body: SingleChildScrollView(
          padding: EdgeInsets.all(24.w),
          child: Form(
            key: _formKey,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                // Avatar
                Center(
                  child: GestureDetector(
                    onTap: _pickAvatar,
                    child: Stack(
                      children: [
                        CircleAvatar(
                          radius: 50.r,
                          backgroundColor: AppTheme.dividerColor,
                          backgroundImage: _avatarFile != null
                              ? FileImage(_avatarFile!)
                              : null,
                          child: _avatarFile == null
                              ? Icon(Icons.person, size: 50.w, color: AppTheme.textHint)
                              : null,
                        ),
                        Positioned(
                          right: 0,
                          bottom: 0,
                          child: CircleAvatar(
                            radius: 16.r,
                            backgroundColor: AppTheme.primaryColor,
                            child: Icon(Icons.camera_alt, size: 18.w, color: Colors.white),
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
                SizedBox(height: 8.h),
                Center(
                  child: Text(
                    '点击上传照片（需包含清晰正脸）',
                    style: TextStyle(fontSize: 12.sp, color: AppTheme.textHint),
                  ),
                ),
                SizedBox(height: 32.h),

                // Nickname
                Text('昵称', style: Theme.of(context).textTheme.titleMedium),
                SizedBox(height: 8.h),
                TextFormField(
                  controller: _nicknameController,
                  decoration: const InputDecoration(hintText: '请输入昵称'),
                  validator: (v) {
                    if (v == null || v.isEmpty) return '请输入昵称';
                    if (v.length < 2 || v.length > 20) return '昵称长度2-20个字符';
                    return null;
                  },
                ),
                SizedBox(height: 24.h),

                // Weight
                Text('当前体重 (kg)', style: Theme.of(context).textTheme.titleMedium),
                SizedBox(height: 8.h),
                TextFormField(
                  controller: _weightController,
                  keyboardType: const TextInputType.numberWithOptions(decimal: true),
                  decoration: const InputDecoration(hintText: '请输入当前体重'),
                  validator: (v) {
                    if (v == null || v.isEmpty) return '请输入体重';
                    final weight = double.tryParse(v);
                    if (weight == null || weight < 30 || weight > 300) {
                      return '体重范围30-300kg';
                    }
                    return null;
                  },
                ),
                SizedBox(height: 24.h),

                // Target
                Text('月度目标减重 (kg)', style: Theme.of(context).textTheme.titleMedium),
                SizedBox(height: 8.h),
                TextFormField(
                  controller: _targetController,
                  keyboardType: const TextInputType.numberWithOptions(decimal: true),
                  decoration: const InputDecoration(hintText: '请输入期望减重'),
                  validator: (v) {
                    if (v == null || v.isEmpty) return '请输入目标';
                    final target = double.tryParse(v);
                    if (target == null || target < 1 || target > 30) {
                      return '目标范围1-30kg/月';
                    }
                    return null;
                  },
                ),
                SizedBox(height: 48.h),

                ElevatedButton(
                  onPressed: _submit,
                  child: const Text('保存并继续'),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

import 'dart:io';
import 'package:flutter/material.dart';
import 'package:flutter_screenutil/flutter_screenutil.dart';
import 'package:fluttertoast/fluttertoast.dart';
import 'package:image_picker/image_picker.dart';
import 'package:provider/provider.dart';

import '../../app/theme.dart';
import '../../providers/user_provider.dart';
import '../../widgets/loading_overlay.dart';

class ProfileEditPage extends StatefulWidget {
  const ProfileEditPage({super.key});

  @override
  State<ProfileEditPage> createState() => _ProfileEditPageState();
}

class _ProfileEditPageState extends State<ProfileEditPage> {
  final _formKey = GlobalKey<FormState>();
  final _nicknameController = TextEditingController();
  bool _isSubmitting = false;

  @override
  void initState() {
    super.initState();
    final user = context.read<UserProvider>().user;
    if (user != null) {
      _nicknameController.text = user.nickname ?? '';
    }
  }

  @override
  void dispose() {
    _nicknameController.dispose();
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
      setState(() => _isSubmitting = true);
      try {
        await context.read<UserProvider>().uploadAvatar(File(image.path));
        Fluttertoast.showToast(msg: '头像更新成功');
      } catch (e) {
        Fluttertoast.showToast(msg: '上传失败：${e.toString()}');
      } finally {
        setState(() => _isSubmitting = false);
      }
    }
  }

  Future<void> _save() async {
    if (!_formKey.currentState!.validate()) return;

    setState(() => _isSubmitting = true);
    try {
      await context.read<UserProvider>().updateProfile(
        nickname: _nicknameController.text,
      );
      if (!mounted) return;
      Fluttertoast.showToast(msg: '保存成功');
      Navigator.pop(context);
    } catch (e) {
      Fluttertoast.showToast(msg: '保存失败：${e.toString()}');
    } finally {
      setState(() => _isSubmitting = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Consumer<UserProvider>(
      builder: (context, userProvider, child) {
        final user = userProvider.user;

        return LoadingOverlay(
          isLoading: _isSubmitting,
          child: Scaffold(
            appBar: AppBar(
              title: const Text('编辑资料'),
              actions: [
                TextButton(
                  onPressed: _save,
                  child: const Text('保存'),
                ),
              ],
            ),
            body: SingleChildScrollView(
              padding: EdgeInsets.all(24.w),
              child: Form(
                key: _formKey,
                child: Column(
                  children: [
                    // Avatar
                    GestureDetector(
                      onTap: _pickAvatar,
                      child: Stack(
                        children: [
                          CircleAvatar(
                            radius: 50.r,
                            backgroundColor: AppTheme.dividerColor,
                            backgroundImage: user?.avatarUrl != null
                                ? NetworkImage(user!.avatarUrl!)
                                : null,
                            child: user?.avatarUrl == null
                                ? Icon(Icons.person, size: 50.w)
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
                    SizedBox(height: 32.h),

                    // Nickname
                    TextFormField(
                      controller: _nicknameController,
                      decoration: const InputDecoration(
                        labelText: '昵称',
                        hintText: '请输入昵称',
                      ),
                      validator: (v) {
                        if (v == null || v.isEmpty) return '请输入昵称';
                        if (v.length < 2 || v.length > 20) return '昵称长度2-20个字符';
                        return null;
                      },
                    ),
                    SizedBox(height: 24.h),

                    // Read-only fields
                    _buildInfoRow('手机号', user?.phone ?? ''),
                    _buildInfoRow('初始体重', '${user?.initialWeight ?? 0} kg'),
                    _buildInfoRow('目标减重', '${user?.targetLoss ?? 0} kg/月'),
                    _buildInfoRow('人脸注册', user?.faceRegistered == true ? '已注册' : '未注册'),
                  ],
                ),
              ),
            ),
          ),
        );
      },
    );
  }

  Widget _buildInfoRow(String label, String value) {
    return Padding(
      padding: EdgeInsets.symmetric(vertical: 12.h),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(label, style: TextStyle(color: AppTheme.textSecondary)),
          Text(value),
        ],
      ),
    );
  }
}

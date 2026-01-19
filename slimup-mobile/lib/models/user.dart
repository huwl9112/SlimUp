class User {
  final int id;
  final String phone;
  final String? nickname;
  final String? avatarUrl;
  final double? initialWeight;
  final double? currentWeight;
  final double? targetLoss;
  final bool faceRegistered;
  final String? reminderTime;
  final DateTime? createdAt;

  User({
    required this.id,
    required this.phone,
    this.nickname,
    this.avatarUrl,
    this.initialWeight,
    this.currentWeight,
    this.targetLoss,
    this.faceRegistered = false,
    this.reminderTime,
    this.createdAt,
  });

  factory User.fromJson(Map<String, dynamic> json) {
    return User(
      id: json['id'],
      phone: json['phone'],
      nickname: json['nickname'],
      avatarUrl: json['avatar_url'],
      initialWeight: json['initial_weight']?.toDouble(),
      currentWeight: json['current_weight']?.toDouble(),
      targetLoss: json['target_loss']?.toDouble(),
      faceRegistered: json['face_registered'] ?? false,
      reminderTime: json['reminder_time'],
      createdAt: json['created_at'] != null 
          ? DateTime.parse(json['created_at']) 
          : null,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'phone': phone,
      'nickname': nickname,
      'avatar_url': avatarUrl,
      'initial_weight': initialWeight,
      'current_weight': currentWeight,
      'target_loss': targetLoss,
      'face_registered': faceRegistered,
      'reminder_time': reminderTime,
      'created_at': createdAt?.toIso8601String(),
    };
  }

  bool get isProfileCompleted {
    return nickname != null && 
           nickname!.isNotEmpty &&
           initialWeight != null && 
           initialWeight! > 0 &&
           targetLoss != null && 
           targetLoss! > 0;
  }

  User copyWith({
    int? id,
    String? phone,
    String? nickname,
    String? avatarUrl,
    double? initialWeight,
    double? currentWeight,
    double? targetLoss,
    bool? faceRegistered,
    String? reminderTime,
    DateTime? createdAt,
  }) {
    return User(
      id: id ?? this.id,
      phone: phone ?? this.phone,
      nickname: nickname ?? this.nickname,
      avatarUrl: avatarUrl ?? this.avatarUrl,
      initialWeight: initialWeight ?? this.initialWeight,
      currentWeight: currentWeight ?? this.currentWeight,
      targetLoss: targetLoss ?? this.targetLoss,
      faceRegistered: faceRegistered ?? this.faceRegistered,
      reminderTime: reminderTime ?? this.reminderTime,
      createdAt: createdAt ?? this.createdAt,
    );
  }
}

class LoginResponse {
  final String token;
  final int userId;
  final String phone;
  final bool isNewUser;
  final bool profileCompleted;

  LoginResponse({
    required this.token,
    required this.userId,
    required this.phone,
    required this.isNewUser,
    required this.profileCompleted,
  });

  factory LoginResponse.fromJson(Map<String, dynamic> json) {
    final user = json['user'];
    return LoginResponse(
      token: json['token'],
      userId: user['id'],
      phone: user['phone'],
      isNewUser: user['is_new_user'] ?? false,
      profileCompleted: user['profile_completed'] ?? false,
    );
  }
}

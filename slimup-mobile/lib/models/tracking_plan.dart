class TrackingPlan {
  final int id;
  final String mode; // "free" or "paid"
  final DateTime startDate;
  final DateTime endDate;
  final double startWeight;
  final double targetWeight;
  final double? finalWeight;
  final String status;
  final String? reminderTime;
  final int daysRemaining;
  final int checkedDays;
  final int totalDays;
  final DepositInfo? deposit;

  TrackingPlan({
    required this.id,
    required this.mode,
    required this.startDate,
    required this.endDate,
    required this.startWeight,
    required this.targetWeight,
    this.finalWeight,
    required this.status,
    this.reminderTime,
    required this.daysRemaining,
    required this.checkedDays,
    required this.totalDays,
    this.deposit,
  });

  factory TrackingPlan.fromJson(Map<String, dynamic> json) {
    return TrackingPlan(
      id: json['id'],
      mode: json['mode'],
      startDate: DateTime.parse(json['start_date']),
      endDate: DateTime.parse(json['end_date']),
      startWeight: json['start_weight']?.toDouble() ?? 0,
      targetWeight: json['target_weight']?.toDouble() ?? 0,
      finalWeight: json['final_weight']?.toDouble(),
      status: json['status'],
      reminderTime: json['reminder_time'],
      daysRemaining: json['days_remaining'] ?? 0,
      checkedDays: json['checked_days'] ?? 0,
      totalDays: json['total_days'] ?? 30,
      deposit: json['deposit'] != null 
          ? DepositInfo.fromJson(json['deposit']) 
          : null,
    );
  }

  bool get isFree => mode == 'free';
  bool get isPaid => mode == 'paid';
  bool get isActive => status == 'active';

  double get targetLoss => startWeight - targetWeight;

  double get progress => totalDays > 0 ? checkedDays / totalDays : 0;
}

class DepositInfo {
  final double amount;
  final String status;

  DepositInfo({required this.amount, required this.status});

  factory DepositInfo.fromJson(Map<String, dynamic> json) {
    return DepositInfo(
      amount: json['amount']?.toDouble() ?? 0,
      status: json['status'] ?? '',
    );
  }
}

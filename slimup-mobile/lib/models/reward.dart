class Reward {
  final int id;
  final double amount;
  final String reason;
  final String status;
  final DateTime createdAt;
  final DateTime? paidAt;

  Reward({
    required this.id,
    required this.amount,
    required this.reason,
    required this.status,
    required this.createdAt,
    this.paidAt,
  });

  factory Reward.fromJson(Map<String, dynamic> json) {
    return Reward(
      id: json['id'],
      amount: json['amount']?.toDouble() ?? 0,
      reason: json['reason'] ?? '',
      status: json['status'] ?? '',
      createdAt: DateTime.parse(json['created_at']),
      paidAt: json['paid_at'] != null ? DateTime.parse(json['paid_at']) : null,
    );
  }

  bool get isPending => status == 'pending';
  bool get isPaid => status == 'paid';
}

class RewardPool {
  final double balance;
  final DateTime nextDistributionDate;
  final String distributionRules;

  RewardPool({
    required this.balance,
    required this.nextDistributionDate,
    required this.distributionRules,
  });

  factory RewardPool.fromJson(Map<String, dynamic> json) {
    return RewardPool(
      balance: json['balance']?.toDouble() ?? 0,
      nextDistributionDate: DateTime.parse(json['next_distribution_date']),
      distributionRules: json['distribution_rules'] ?? '',
    );
  }
}

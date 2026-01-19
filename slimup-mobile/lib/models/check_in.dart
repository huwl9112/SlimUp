class CheckIn {
  final int id;
  final String photoUrl;
  final DateTime checkDate;
  final DateTime checkTime;
  final bool faceVerified;
  final double? faceScore;
  final String? note;

  CheckIn({
    required this.id,
    required this.photoUrl,
    required this.checkDate,
    required this.checkTime,
    required this.faceVerified,
    this.faceScore,
    this.note,
  });

  factory CheckIn.fromJson(Map<String, dynamic> json) {
    return CheckIn(
      id: json['id'],
      photoUrl: json['photo_url'],
      checkDate: DateTime.parse(json['check_date']),
      checkTime: DateTime.parse(json['check_time']),
      faceVerified: json['face_verified'] ?? false,
      faceScore: json['face_score']?.toDouble(),
      note: json['note'],
    );
  }
}

class CalendarDay {
  final DateTime date;
  final bool checked;

  CalendarDay({required this.date, required this.checked});

  factory CalendarDay.fromJson(Map<String, dynamic> json) {
    return CalendarDay(
      date: DateTime.parse(json['date']),
      checked: json['checked'] ?? false,
    );
  }
}

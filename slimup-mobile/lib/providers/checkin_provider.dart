import 'dart:io';
import 'package:flutter/foundation.dart';
import '../models/check_in.dart';
import '../services/checkin_service.dart';

class CheckInProvider with ChangeNotifier {
  final CheckInService _checkInService = CheckInService();
  
  CheckIn? _todayCheckIn;
  List<CheckIn> _checkInList = [];
  Map<String, dynamic>? _calendarData;
  bool _isLoading = false;
  String? _error;

  CheckIn? get todayCheckIn => _todayCheckIn;
  List<CheckIn> get checkInList => _checkInList;
  Map<String, dynamic>? get calendarData => _calendarData;
  bool get isLoading => _isLoading;
  String? get error => _error;
  bool get hasCheckedInToday => _todayCheckIn != null;

  Future<void> loadTodayCheckIn() async {
    _isLoading = true;
    _error = null;
    notifyListeners();

    try {
      _todayCheckIn = await _checkInService.getTodayCheckIn();
    } catch (e) {
      _error = e.toString();
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<CheckIn> uploadCheckIn(File photo, {String? note}) async {
    _isLoading = true;
    _error = null;
    notifyListeners();

    try {
      final checkIn = await _checkInService.uploadCheckIn(photo, note: note);
      _todayCheckIn = checkIn;
      return checkIn;
    } catch (e) {
      _error = e.toString();
      rethrow;
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<void> loadCheckInList({int? planId, String? month}) async {
    _isLoading = true;
    _error = null;
    notifyListeners();

    try {
      _checkInList = await _checkInService.getCheckInList(
        planId: planId,
        month: month,
      );
    } catch (e) {
      _error = e.toString();
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<void> loadCalendarData(String month) async {
    _isLoading = true;
    _error = null;
    notifyListeners();

    try {
      _calendarData = await _checkInService.getCalendarData(month);
    } catch (e) {
      _error = e.toString();
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }
}

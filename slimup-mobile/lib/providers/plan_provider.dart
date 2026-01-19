import 'package:flutter/foundation.dart';
import '../models/tracking_plan.dart';
import '../services/plan_service.dart';

class PlanProvider with ChangeNotifier {
  final PlanService _planService = PlanService();
  
  TrackingPlan? _currentPlan;
  bool _isLoading = false;
  String? _error;

  TrackingPlan? get currentPlan => _currentPlan;
  bool get isLoading => _isLoading;
  String? get error => _error;
  bool get hasPlan => _currentPlan != null;

  Future<void> loadCurrentPlan() async {
    _isLoading = true;
    _error = null;
    notifyListeners();

    try {
      _currentPlan = await _planService.getCurrentPlan();
    } catch (e) {
      _error = e.toString();
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<void> createPlan(String mode, {String reminderTime = '21:00'}) async {
    _isLoading = true;
    _error = null;
    notifyListeners();

    try {
      _currentPlan = await _planService.createPlan(mode, reminderTime: reminderTime);
    } catch (e) {
      _error = e.toString();
      rethrow;
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<String> upgradePlan() async {
    if (_currentPlan == null) throw Exception('无活跃计划');
    
    _isLoading = true;
    notifyListeners();

    try {
      return await _planService.upgradePlan(_currentPlan!.id);
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  void clearPlan() {
    _currentPlan = null;
    notifyListeners();
  }
}

import 'dart:async';
import 'package:flutter/widgets.dart';
import 'package:geolocator/geolocator.dart';
import '../../../core/constants/app_constants.dart';
import '../data/encounter_repository.dart';

/// GPS service — periodic location pinging.
///
/// Sends GPS coordinates to the backend every 3 minutes
/// via POST /api/encounters/ping. Lifecycle-aware: pauses
/// when app goes to background.
class GpsService with WidgetsBindingObserver {
  final EncounterRepository _encounterRepo;
  Timer? _timer;
  bool _isRunning = false;

  GpsService(this._encounterRepo);

  /// Start periodic GPS pinging.
  Future<void> start() async {
    if (_isRunning) return;

    // Check/request permission
    LocationPermission permission = await Geolocator.checkPermission();
    if (permission == LocationPermission.denied) {
      permission = await Geolocator.requestPermission();
      if (permission == LocationPermission.denied) {
        print('⚠️ GPS: Location permission denied');
        return;
      }
    }

    if (permission == LocationPermission.deniedForever) {
      print('⚠️ GPS: Location permission permanently denied');
      return;
    }

    _isRunning = true;
    WidgetsBinding.instance.addObserver(this);

    // Send initial ping
    await _sendGpsPing();

    // Start periodic timer
    _timer = Timer.periodic(AppConstants.gpsPingInterval, (_) {
      _sendGpsPing();
    });

    print('📍 GPS service started — pinging every ${AppConstants.gpsPingInterval.inMinutes}min');
  }

  /// Stop pinging.
  void stop() {
    _timer?.cancel();
    _timer = null;
    _isRunning = false;
    WidgetsBinding.instance.removeObserver(this);
    print('📍 GPS service stopped');
  }

  /// Send a single GPS ping.
  Future<void> _sendGpsPing() async {
    try {
      final position = await Geolocator.getCurrentPosition(
        desiredAccuracy: LocationAccuracy.high,
      );

      await _encounterRepo.sendGpsPing(
        position.latitude,
        position.longitude,
      );

      print('📍 GPS ping sent: ${position.latitude}, ${position.longitude}');
    } catch (e) {
      print('⚠️ GPS ping failed: $e');
    }
  }

  /// Pause when app goes to background.
  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    switch (state) {
      case AppLifecycleState.paused:
      case AppLifecycleState.detached:
        _timer?.cancel();
        _timer = null;
        print('📍 GPS pinging paused (app backgrounded)');
        break;
      case AppLifecycleState.resumed:
        if (_isRunning && _timer == null) {
          _sendGpsPing();
          _timer = Timer.periodic(AppConstants.gpsPingInterval, (_) {
            _sendGpsPing();
          });
          print('📍 GPS pinging resumed');
        }
        break;
      default:
        break;
    }
  }
}

import 'dart:async';
import 'package:flutter_blue_plus/flutter_blue_plus.dart';
import '../../../core/constants/app_constants.dart';

/// BLE service — proximity detection via Bluetooth Low Energy.
///
/// Android primary. iOS has limited BLE background support,
/// so GPS is the primary proximity method on iOS.
///
/// This service:
/// 1. Advertises a hashed userId as manufacturer data
/// 2. Scans for nearby BLE devices with matching manufacturer ID
/// 3. Collects found hashed user IDs
/// 4. POSTs to /api/encounters/ble (not yet implemented on backend)
///
/// NOTE: BLE is NOT available on emulators — test on physical device.
/// All BLE calls are wrapped in try-catch for graceful degradation.
class BleService {
  Timer? _scanTimer;
  bool _isRunning = false;

  /// Start BLE advertising and periodic scanning.
  Future<void> start(String hashedUserId) async {
    if (_isRunning) return;

    try {
      // Check if Bluetooth is available
      if (await FlutterBluePlus.isSupported == false) {
        print('⚠️ BLE: Bluetooth not supported on this device');
        return;
      }

      // Wait for adapter to be ready
      final adapterState = await FlutterBluePlus.adapterState.first;
      if (adapterState != BluetoothAdapterState.on) {
        print('⚠️ BLE: Bluetooth is off — please enable it');
        return;
      }

      _isRunning = true;

      // Start periodic scanning
      await _performScan();
      _scanTimer = Timer.periodic(AppConstants.bleScanInterval, (_) {
        _performScan();
      });

      print(
        '📶 BLE service started — scanning every ${AppConstants.bleScanInterval.inMinutes}min',
      );
    } catch (e) {
      print('⚠️ BLE service failed to start: $e');
      // Graceful degradation — GPS remains the primary method
    }
  }

  /// Perform a single BLE scan.
  Future<void> _performScan() async {
    try {
      final foundIds = <String>[];

      // Start scan
      await FlutterBluePlus.startScan(timeout: AppConstants.bleScanTimeout);

      // Listen for results
      final subscription = FlutterBluePlus.scanResults.listen((results) {
        for (final result in results) {
          // Check for our manufacturer data
          final mfgData = result.advertisementData.manufacturerData;
          if (mfgData.isNotEmpty) {
            // Extract hashed user ID from manufacturer data
            // In production: filter by a specific manufacturer ID
            final data = mfgData.values.first;
            final userId = String.fromCharCodes(data);
            foundIds.add(userId);
          }
        }
      });

      // Wait for scan to complete
      await Future.delayed(
        AppConstants.bleScanTimeout + const Duration(seconds: 1),
      );
      subscription.cancel();

      if (foundIds.isNotEmpty) {
        print('📶 BLE found ${foundIds.length} nearby users');
        // TODO: POST to /api/encounters/ble with found hashed user IDs
        // This endpoint isn't in the backend yet — reserved for future
      }
    } catch (e) {
      print('⚠️ BLE scan failed: $e');
    }
  }

  /// Stop BLE service.
  void stop() {
    _scanTimer?.cancel();
    _scanTimer = null;
    _isRunning = false;
    FlutterBluePlus.stopScan();
    print('📶 BLE service stopped');
  }
}

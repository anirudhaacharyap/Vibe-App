/// App-wide constants.
class AppConstants {
  AppConstants._();

  static const String appName = 'Vibe';
  static const String tagline = 'find your frequency';

  // GPS ping interval
  static const Duration gpsPingInterval = Duration(minutes: 3);

  // BLE scan interval
  static const Duration bleScanInterval = Duration(minutes: 5);
  static const Duration bleScanTimeout = Duration(seconds: 10);

  // Encounter reveal delay
  static const Duration encounterRevealDelay = Duration(hours: 4);

  // Event room TTL
  static const Duration eventRoomTtl = Duration(hours: 6);

  // Splash screen duration
  static const Duration splashDuration = Duration(milliseconds: 2500);

  // Animation durations
  static const Duration animFast = Duration(milliseconds: 80);
  static const Duration animMedium = Duration(milliseconds: 200);
  static const Duration animSlow = Duration(milliseconds: 400);

  // Feed card discovery radius
  static const double discoveryRadiusKm = 50.0;

  // Proximity detection radius
  static const double proximityRadiusM = 300.0;

  // Storage keys
  static const String jwtTokenKey = 'jwt_token';
  static const String userIdKey = 'user_id';
  static const String userNameKey = 'user_name';
}

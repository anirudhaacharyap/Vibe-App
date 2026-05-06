/// API endpoints and URLs.
///
/// To override the base URLs (e.g., for physical device or emulator), use
/// --dart-define or --dart-define-from-file.
///
/// For Android emulator: --dart-define=BASE_URL=http://10.0.2.2:8090
class ApiConstants {
  ApiConstants._();

  // ─── Base URLs ───────────────────────────────────────────
  /// Base URL for REST and GraphQL APIs.
  /// Override with: --dart-define=BASE_URL=http://<your-ip>:8090
  static const String baseUrl = String.fromEnvironment(
    'BASE_URL',
    defaultValue: 'http://127.0.0.1:8090',
  );

  /// WebSocket URL for real-time features.
  /// Override with: --dart-define=WS_URL=ws://<your-ip>:8090/ws/websocket
  static const String wsUrl = String.fromEnvironment(
    'WS_URL',
    defaultValue: 'ws://127.0.0.1:8090/ws/websocket',
  );

  static const String graphqlUrl = '$baseUrl/graphql';

  // ─── Auth ────────────────────────────────────────────────
  static const String register = '/api/auth/register';
  static const String login = '/api/auth/login';

  // ─── Feed ────────────────────────────────────────────────
  static const String feed = '/api/feed';

  // ─── Swipe ───────────────────────────────────────────────
  static const String swipe = '/api/swipe';

  // ─── Matches ─────────────────────────────────────────────
  static const String matches = '/api/matches';

  // ─── Chat ────────────────────────────────────────────────
  static const String chatSend = '/api/chat/send';
  static String chatHistory(String matchId) => '/api/chat/$matchId';

  // ─── Encounters / GPS ────────────────────────────────────
  static const String gpsPing = '/api/encounters/ping';
  static const String crossedPaths = '/api/crossed-paths';

  // ─── Profile ─────────────────────────────────────────────
  static const String profileLocation = '/api/profile/location';
  static const String profileFcmToken = '/api/profile/fcm-token';

  // ─── Music / Spotify ─────────────────────────────────────
  static const String musicAuthUrl = '/api/music/auth-url';
  static const String musicProfile = '/api/music/profile';

  // ─── Events ──────────────────────────────────────────────
  static const String eventsActive = '/api/events/active';
  static String eventMembers(String id) => '/api/events/$id/members';
  static String eventSwipe(String id) => '/api/events/$id/swipe';

  // ─── Health ──────────────────────────────────────────────
  static const String health = '/api/health';
}

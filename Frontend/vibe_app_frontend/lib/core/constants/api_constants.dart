/// API endpoints and URLs.
///
/// For physical device: replace with your laptop's LAN IP.
/// For Android emulator: use 10.0.2.2
class ApiConstants {
  ApiConstants._();

  // ─── Base URLs ───────────────────────────────────────────
  /// The host for the backend API.
  ///
  /// Can be overridden at build time using:
  /// `flutter run --dart-define=API_HOST=192.168.x.x`
  static const String _apiHost = String.fromEnvironment(
    'API_HOST',
    defaultValue: '192.168.0.2',
  );

  static const String baseUrl = 'http://$_apiHost:8090';
  static const String wsUrl = 'ws://$_apiHost:8090/ws/websocket';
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

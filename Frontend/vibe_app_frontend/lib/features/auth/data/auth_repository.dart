
import '../../../core/constants/api_constants.dart';
import '../../../core/network/dio_client.dart';
import '../../../core/storage/secure_storage.dart';
import '../models/auth_response.dart';

/// Auth repository — register, login, logout.
class AuthRepository {
  final DioClient _client;
  final SecureStorage _storage;

  AuthRepository(this._client, this._storage);

  /// Register a new user.
  Future<AuthResponse> register({
    required String name,
    required String email,
    required String password,
    required int age,
    required String intent,
  }) async {
    final response = await _client.post(
      ApiConstants.register,
      data: {
        'name': name,
        'email': email,
        'password': password,
        'age': age,
        'intent': intent,
      },
    );
    final auth = AuthResponse.fromJson(response.data);
    await _storage.saveToken(auth.token);
    await _storage.saveUserId(auth.userId);
    await _storage.saveUserName(auth.name);
    return auth;
  }

  /// Login with email and password.
  Future<AuthResponse> login({
    required String email,
    required String password,
  }) async {
    final response = await _client.post(
      ApiConstants.login,
      data: {
        'email': email,
        'password': password,
      },
    );
    final auth = AuthResponse.fromJson(response.data);
    await _storage.saveToken(auth.token);
    await _storage.saveUserId(auth.userId);
    await _storage.saveUserName(auth.name);
    return auth;
  }

  /// Logout — clear stored credentials.
  Future<void> logout() async {
    await _storage.clearAll();
  }

  /// Check if user is authenticated.
  Future<bool> isAuthenticated() async {
    return await _storage.hasToken();
  }
}

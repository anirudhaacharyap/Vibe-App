import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import '../constants/app_constants.dart';

/// Secure storage wrapper for JWT tokens.
class SecureStorage {
  static const _storage = FlutterSecureStorage(
    aOptions: AndroidOptions(encryptedSharedPreferences: true),
  );

  /// Store the JWT token.
  Future<void> saveToken(String token) async {
    await _storage.write(key: AppConstants.jwtTokenKey, value: token);
  }

  /// Read the JWT token. Returns null if not stored.
  Future<String?> getToken() async {
    return await _storage.read(key: AppConstants.jwtTokenKey);
  }

  /// Delete the JWT token (logout).
  Future<void> deleteToken() async {
    await _storage.delete(key: AppConstants.jwtTokenKey);
  }

  /// Store the current user's ID.
  Future<void> saveUserId(String id) async {
    await _storage.write(key: AppConstants.userIdKey, value: id);
  }

  /// Read the current user's ID.
  Future<String?> getUserId() async {
    return await _storage.read(key: AppConstants.userIdKey);
  }

  /// Store the current user's name.
  Future<void> saveUserName(String name) async {
    await _storage.write(key: AppConstants.userNameKey, value: name);
  }

  /// Read the current user's name.
  Future<String?> getUserName() async {
    return await _storage.read(key: AppConstants.userNameKey);
  }

  /// Clear all stored data (full logout).
  Future<void> clearAll() async {
    await _storage.deleteAll();
  }

  /// Check if a JWT token exists.
  Future<bool> hasToken() async {
    final token = await getToken();
    return token != null && token.isNotEmpty;
  }
}

import 'package:dio/dio.dart';
import '../storage/secure_storage.dart';

/// JWT Bearer token interceptor.
///
/// On request: attaches JWT from SecureStorage.
/// On 401 response: clears token (triggers redirect to /auth).
class ApiInterceptor extends Interceptor {
  final SecureStorage _storage;

  ApiInterceptor(this._storage);

  @override
  void onRequest(
    RequestOptions options,
    RequestInterceptorHandler handler,
  ) async {
    final token = await _storage.getToken();
    if (token != null && token.isNotEmpty) {
      options.headers['Authorization'] = 'Bearer $token';
    }
    handler.next(options);
  }

  @override
  void onError(DioException err, ErrorInterceptorHandler handler) async {
    if (err.response?.statusCode == 401) {
      // Clear stale token — router redirect guard will navigate to /auth
      await _storage.deleteToken();
    }
    handler.next(err);
  }
}

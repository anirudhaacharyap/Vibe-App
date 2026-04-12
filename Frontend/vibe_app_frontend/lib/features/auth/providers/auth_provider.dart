import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/network/dio_client.dart';
import '../../../core/storage/secure_storage.dart';
import '../data/auth_repository.dart';

/// Secure storage provider.
final secureStorageProvider = Provider<SecureStorage>((ref) {
  return SecureStorage();
});

/// Dio client provider.
final dioClientProvider = Provider<DioClient>((ref) {
  final storage = ref.read(secureStorageProvider);
  return DioClient(storage);
});

/// Auth repository provider.
final authRepositoryProvider = Provider<AuthRepository>((ref) {
  final client = ref.read(dioClientProvider);
  final storage = ref.read(secureStorageProvider);
  return AuthRepository(client, storage);
});

/// Auth state — tracks whether user is logged in.
class AuthState {
  final bool isAuthenticated;
  final bool isLoading;
  final String? error;
  final String? userName;

  const AuthState({
    this.isAuthenticated = false,
    this.isLoading = false,
    this.error,
    this.userName,
  });

  AuthState copyWith({
    bool? isAuthenticated,
    bool? isLoading,
    String? error,
    String? userName,
  }) =>
      AuthState(
        isAuthenticated: isAuthenticated ?? this.isAuthenticated,
        isLoading: isLoading ?? this.isLoading,
        error: error,
        userName: userName ?? this.userName,
      );
}

/// Auth notifier.
class AuthNotifier extends StateNotifier<AuthState> {
  final AuthRepository _repo;
  final SecureStorage _storage;

  AuthNotifier(this._repo, this._storage) : super(const AuthState());

  /// Check if user is already authenticated (startup check).
  Future<void> checkAuth() async {
    final hasToken = await _storage.hasToken();
    final name = await _storage.getUserName();
    state = state.copyWith(
      isAuthenticated: hasToken,
      userName: name,
    );
  }

  /// Register a new user.
  Future<bool> register({
    required String name,
    required String email,
    required String password,
    required int age,
    required String intent,
  }) async {
    state = state.copyWith(isLoading: true, error: null);
    try {
      final auth = await _repo.register(
        name: name,
        email: email,
        password: password,
        age: age,
        intent: intent,
      );
      state = state.copyWith(
        isAuthenticated: true,
        isLoading: false,
        userName: auth.name,
      );
      return true;
    } catch (e) {
      state = state.copyWith(
        isLoading: false,
        error: _extractError(e),
      );
      return false;
    }
  }

  /// Login.
  Future<bool> login({
    required String email,
    required String password,
  }) async {
    state = state.copyWith(isLoading: true, error: null);
    try {
      final auth = await _repo.login(email: email, password: password);
      state = state.copyWith(
        isAuthenticated: true,
        isLoading: false,
        userName: auth.name,
      );
      return true;
    } catch (e) {
      state = state.copyWith(
        isLoading: false,
        error: _extractError(e),
      );
      return false;
    }
  }

  /// Logout.
  Future<void> logout() async {
    await _repo.logout();
    state = const AuthState();
  }

  String _extractError(dynamic e) {
    if (e is Exception) {
      return e.toString().replaceAll('Exception: ', '');
    }
    return 'Something went wrong';
  }
}

/// Auth notifier provider.
final authProvider = StateNotifierProvider<AuthNotifier, AuthState>((ref) {
  final repo = ref.read(authRepositoryProvider);
  final storage = ref.read(secureStorageProvider);
  return AuthNotifier(repo, storage);
});

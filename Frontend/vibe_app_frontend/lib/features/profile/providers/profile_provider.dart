import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../features/auth/providers/auth_provider.dart';
import '../data/profile_repository.dart';
import '../models/profile_model.dart';

/// Profile repository provider.
final profileRepositoryProvider = Provider<ProfileRepository>((ref) {
  final client = ref.read(dioClientProvider);
  return ProfileRepository(client);
});

/// Profile state.
class ProfileState {
  final ProfileModel? profile;
  final bool isLoading;
  final String? error;

  const ProfileState({this.profile, this.isLoading = false, this.error});

  ProfileState copyWith({
    ProfileModel? profile,
    bool? isLoading,
    String? error,
  }) =>
      ProfileState(
        profile: profile ?? this.profile,
        isLoading: isLoading ?? this.isLoading,
        error: error,
      );
}

/// Profile notifier.
class ProfileNotifier extends StateNotifier<ProfileState> {
  final ProfileRepository _repo;

  ProfileNotifier(this._repo) : super(const ProfileState());

  Future<void> loadMusicProfile() async {
    state = state.copyWith(isLoading: true, error: null);
    try {
      final profile = await _repo.getMusicProfile();
      state = state.copyWith(profile: profile, isLoading: false);
    } catch (e) {
      state = state.copyWith(isLoading: false, error: 'Failed to load profile');
    }
  }

  Future<String?> getSpotifyAuthUrl() async {
    try {
      return await _repo.getSpotifyAuthUrl();
    } catch (_) {
      return null;
    }
  }
}

/// Profile provider.
final profileProvider =
    StateNotifierProvider<ProfileNotifier, ProfileState>((ref) {
  final repo = ref.read(profileRepositoryProvider);
  return ProfileNotifier(repo);
});

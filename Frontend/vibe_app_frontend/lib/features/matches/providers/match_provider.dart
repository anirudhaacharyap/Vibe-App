import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../features/auth/providers/auth_provider.dart';
import '../data/match_repository.dart';
import '../models/match_model.dart';

/// Match repository provider.
final matchRepositoryProvider = Provider<MatchRepository>((ref) {
  final client = ref.read(dioClientProvider);
  return MatchRepository(client);
});

/// Match state.
class MatchState {
  final List<MatchModel> matches;
  final bool isLoading;
  final String? error;

  const MatchState({
    this.matches = const [],
    this.isLoading = false,
    this.error,
  });

  MatchState copyWith({
    List<MatchModel>? matches,
    bool? isLoading,
    String? error,
  }) =>
      MatchState(
        matches: matches ?? this.matches,
        isLoading: isLoading ?? this.isLoading,
        error: error,
      );
}

/// Match notifier.
class MatchNotifier extends StateNotifier<MatchState> {
  final MatchRepository _repo;

  MatchNotifier(this._repo) : super(const MatchState());

  Future<void> loadMatches() async {
    state = state.copyWith(isLoading: true, error: null);
    try {
      final matches = await _repo.getMatches();
      state = state.copyWith(matches: matches, isLoading: false);
    } catch (e) {
      state = state.copyWith(isLoading: false, error: 'Failed to load matches');
    }
  }
}

/// Match provider.
final matchProvider =
    StateNotifierProvider<MatchNotifier, MatchState>((ref) {
  final repo = ref.read(matchRepositoryProvider);
  return MatchNotifier(repo);
});

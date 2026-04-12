import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../features/auth/providers/auth_provider.dart';
import '../data/encounter_repository.dart';
import '../models/encounter_model.dart';

/// Encounter repository provider.
final encounterRepositoryProvider = Provider<EncounterRepository>((ref) {
  final client = ref.read(dioClientProvider);
  return EncounterRepository(client);
});

/// Encounter state.
class EncounterState {
  final List<EncounterModel> encounters;
  final bool isLoading;
  final String? error;

  const EncounterState({
    this.encounters = const [],
    this.isLoading = false,
    this.error,
  });

  EncounterState copyWith({
    List<EncounterModel>? encounters,
    bool? isLoading,
    String? error,
  }) =>
      EncounterState(
        encounters: encounters ?? this.encounters,
        isLoading: isLoading ?? this.isLoading,
        error: error,
      );
}

/// Encounter notifier.
class EncounterNotifier extends StateNotifier<EncounterState> {
  final EncounterRepository _repo;

  EncounterNotifier(this._repo) : super(const EncounterState());

  Future<void> loadEncounters() async {
    state = state.copyWith(isLoading: true, error: null);
    try {
      final encounters = await _repo.getCrossedPaths();
      state = state.copyWith(encounters: encounters, isLoading: false);
    } catch (e) {
      state = state.copyWith(
        isLoading: false,
        error: 'Failed to load crossed paths',
      );
    }
  }
}

/// Encounter provider.
final encounterProvider =
    StateNotifierProvider<EncounterNotifier, EncounterState>((ref) {
  final repo = ref.read(encounterRepositoryProvider);
  return EncounterNotifier(repo);
});

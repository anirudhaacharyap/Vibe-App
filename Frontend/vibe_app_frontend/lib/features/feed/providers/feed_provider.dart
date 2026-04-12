import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../features/auth/providers/auth_provider.dart';
import '../data/feed_repository.dart';
import '../models/feed_card_model.dart';

/// Feed repository provider.
final feedRepositoryProvider = Provider<FeedRepository>((ref) {
  final client = ref.read(dioClientProvider);
  return FeedRepository(client);
});

/// Feed state.
class FeedState {
  final List<FeedCardModel> cards;
  final bool isLoading;
  final String? error;

  const FeedState({
    this.cards = const [],
    this.isLoading = false,
    this.error,
  });

  FeedState copyWith({
    List<FeedCardModel>? cards,
    bool? isLoading,
    String? error,
  }) =>
      FeedState(
        cards: cards ?? this.cards,
        isLoading: isLoading ?? this.isLoading,
        error: error,
      );
}

/// Feed notifier.
class FeedNotifier extends StateNotifier<FeedState> {
  final FeedRepository _repo;

  FeedNotifier(this._repo) : super(const FeedState());

  /// Load feed cards.
  Future<void> loadFeed({double? lat, double? lng}) async {
    state = state.copyWith(isLoading: true, error: null);
    try {
      final cards = await _repo.getFeed(lat: lat, lng: lng);
      state = state.copyWith(cards: cards, isLoading: false);
    } catch (e) {
      state = state.copyWith(
        isLoading: false,
        error: 'Failed to load feed',
      );
    }
  }

  /// Swipe on a user. Returns match data if matched.
  Future<Map<String, dynamic>?> swipe({
    required String swipedId,
    required String direction,
  }) async {
    try {
      final result = await _repo.swipe(
        swipedId: swipedId,
        direction: direction,
      );
      // Remove the swiped card from the list
      state = state.copyWith(
        cards: state.cards.where((c) => c.userId != swipedId).toList(),
      );
      return result;
    } catch (e) {
      return null;
    }
  }

  /// Remove the top card (after swipe animation).
  void removeTopCard() {
    if (state.cards.isNotEmpty) {
      state = state.copyWith(cards: state.cards.sublist(1));
    }
  }
}

/// Feed provider.
final feedProvider = StateNotifierProvider<FeedNotifier, FeedState>((ref) {
  final repo = ref.read(feedRepositoryProvider);
  return FeedNotifier(repo);
});

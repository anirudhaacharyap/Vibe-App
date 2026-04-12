import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../features/auth/providers/auth_provider.dart';
import '../data/event_repository.dart';
import '../models/event_room_model.dart';

/// Event repository provider.
final eventRepositoryProvider = Provider<EventRepository>((ref) {
  final client = ref.read(dioClientProvider);
  return EventRepository(client);
});

/// Event state.
class EventState {
  final EventRoomModel? activeEvent;
  final List<EventMember> members;
  final bool isLoading;
  final String? error;

  const EventState({
    this.activeEvent,
    this.members = const [],
    this.isLoading = false,
    this.error,
  });

  EventState copyWith({
    EventRoomModel? activeEvent,
    List<EventMember>? members,
    bool? isLoading,
    String? error,
  }) =>
      EventState(
        activeEvent: activeEvent ?? this.activeEvent,
        members: members ?? this.members,
        isLoading: isLoading ?? this.isLoading,
        error: error,
      );
}

/// Event notifier.
class EventNotifier extends StateNotifier<EventState> {
  final EventRepository _repo;

  EventNotifier(this._repo) : super(const EventState());

  Future<void> loadActiveEvent() async {
    state = state.copyWith(isLoading: true, error: null);
    try {
      final event = await _repo.getActiveEvent();
      if (event != null) {
        final members = await _repo.getEventMembers(event.eventId);
        state = state.copyWith(
          activeEvent: event,
          members: members,
          isLoading: false,
        );
      } else {
        state = state.copyWith(isLoading: false);
      }
    } catch (e) {
      state = state.copyWith(isLoading: false, error: 'Failed to load event');
    }
  }
}

/// Event provider.
final eventProvider =
    StateNotifierProvider<EventNotifier, EventState>((ref) {
  final repo = ref.read(eventRepositoryProvider);
  return EventNotifier(repo);
});

import '../../../core/constants/api_constants.dart';
import '../../../core/network/dio_client.dart';
import '../models/event_room_model.dart';

/// Event repository — event mode.
class EventRepository {
  final DioClient _client;

  EventRepository(this._client);

  /// Get the active event room for the current user.
  Future<EventRoomModel?> getActiveEvent() async {
    try {
      final response = await _client.get(ApiConstants.eventsActive);
      if (response.data == null) return null;
      return EventRoomModel.fromJson(response.data);
    } catch (_) {
      return null;
    }
  }

  /// Get members of an event room.
  Future<List<EventMember>> getEventMembers(String eventId) async {
    final response =
        await _client.get(ApiConstants.eventMembers(eventId));
    return (response.data as List)
        .map((e) => EventMember.fromJson(e))
        .toList();
  }

  /// Swipe on someone in the event room.
  Future<Map<String, dynamic>> eventSwipe({
    required String eventId,
    required String swipedId,
    required String direction,
  }) async {
    final response = await _client.post(
      ApiConstants.eventSwipe(eventId),
      data: {
        'swipedId': swipedId,
        'direction': direction,
      },
    );
    return response.data;
  }
}

import '../../../core/constants/api_constants.dart';
import '../../../core/network/dio_client.dart';
import '../models/feed_card_model.dart';

/// Feed repository — fetch discovery feed, swipe.
class FeedRepository {
  final DioClient _client;

  FeedRepository(this._client);

  /// Fetch feed cards (nearby users ranked by music similarity).
  Future<List<FeedCardModel>> getFeed({
    double? lat,
    double? lng,
  }) async {
    final response = await _client.get(
      ApiConstants.feed,
      queryParameters: {
        if (lat != null) 'lat': lat,
        if (lng != null) 'lng': lng,
      },
    );
    return (response.data as List)
        .map((e) => FeedCardModel.fromJson(e))
        .toList();
  }

  /// Swipe on a user.
  /// Returns {matched: bool, matchId: String?}
  Future<Map<String, dynamic>> swipe({
    required String swipedId,
    required String direction, // "like" or "pass"
  }) async {
    final response = await _client.post(
      ApiConstants.swipe,
      data: {
        'swipedId': swipedId,
        'direction': direction,
      },
    );
    return response.data;
  }
}

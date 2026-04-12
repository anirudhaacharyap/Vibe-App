import '../../../core/constants/api_constants.dart';
import '../../../core/network/dio_client.dart';
import '../models/match_model.dart';

/// Match repository — fetch all matches.
class MatchRepository {
  final DioClient _client;

  MatchRepository(this._client);

  /// Get all matches with last message preview.
  Future<List<MatchModel>> getMatches() async {
    final response = await _client.get(ApiConstants.matches);
    return (response.data as List)
        .map((e) => MatchModel.fromJson(e))
        .toList();
  }
}

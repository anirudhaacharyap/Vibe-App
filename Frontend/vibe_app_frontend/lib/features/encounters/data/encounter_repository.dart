import '../../../core/constants/api_constants.dart';
import '../../../core/network/dio_client.dart';
import '../models/encounter_model.dart';

/// Encounter repository — crossed paths.
class EncounterRepository {
  final DioClient _client;

  EncounterRepository(this._client);

  /// Get revealed encounters (crossed paths).
  Future<List<EncounterModel>> getCrossedPaths() async {
    final response = await _client.get(ApiConstants.crossedPaths);
    return (response.data as List)
        .map((e) => EncounterModel.fromJson(e))
        .toList();
  }

  /// Send GPS ping.
  Future<void> sendGpsPing(double lat, double lng) async {
    await _client.post(
      ApiConstants.gpsPing,
      data: {'latitude': lat, 'longitude': lng},
    );
  }
}

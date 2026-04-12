import '../../../core/constants/api_constants.dart';
import '../../../core/network/dio_client.dart';
import '../models/profile_model.dart';

/// Profile repository — fetch/update profile, Spotify, FCM.
class ProfileRepository {
  final DioClient _client;

  ProfileRepository(this._client);

  /// Fetch current user's music profile.
  Future<ProfileModel> getMusicProfile() async {
    final response = await _client.get(ApiConstants.musicProfile);
    return ProfileModel.fromJson(response.data);
  }

  /// Update GPS location.
  Future<void> updateLocation(double lat, double lng) async {
    await _client.put(
      ApiConstants.profileLocation,
      data: {'latitude': lat, 'longitude': lng},
    );
  }

  /// Register FCM device token.
  Future<void> registerFcmToken(String token) async {
    await _client.put(
      ApiConstants.profileFcmToken,
      data: {'token': token},
    );
  }

  /// Get Spotify OAuth URL.
  Future<String> getSpotifyAuthUrl() async {
    final response = await _client.get(ApiConstants.musicAuthUrl);
    return response.data['url'] ?? response.data.toString();
  }
}

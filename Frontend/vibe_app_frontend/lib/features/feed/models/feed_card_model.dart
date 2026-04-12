/// Feed card model — matches backend FeedCardDto.
class FeedCardModel {
  final String userId;
  final String name;
  final int age;
  final String? bio;
  final String? profileImageUrl;
  final double distanceKm;
  final int musicScore;
  final List<String> topArtists;
  final bool inSameEvent;
  final String? intent;

  const FeedCardModel({
    required this.userId,
    required this.name,
    required this.age,
    this.bio,
    this.profileImageUrl,
    required this.distanceKm,
    required this.musicScore,
    this.topArtists = const [],
    this.inSameEvent = false,
    this.intent,
  });

  factory FeedCardModel.fromJson(Map<String, dynamic> json) {
    return FeedCardModel(
      userId: json['userId']?.toString() ?? '',
      name: json['name'] ?? '',
      age: json['age'] ?? 0,
      bio: json['bio'],
      profileImageUrl: json['profileImageUrl'],
      distanceKm: (json['distanceKm'] as num?)?.toDouble() ?? 0.0,
      musicScore: ((json['finalScore'] as num?)?.toDouble() ?? 0.0 * 100).round(),
      topArtists: (json['topArtists'] as List?)
              ?.map((e) => e.toString())
              .toList() ??
          [],
      inSameEvent: json['inSameEvent'] ?? false,
      intent: json['intent'],
    );
  }

  /// Get initials for avatar fallback.
  String get initials {
    final parts = name.split(' ');
    if (parts.length >= 2) {
      return '${parts[0][0]}${parts[1][0]}'.toUpperCase();
    }
    return name.isNotEmpty ? name[0].toUpperCase() : '?';
  }
}

/// Profile model.
class ProfileModel {
  final String id;
  final String name;
  final int age;
  final String? bio;
  final String? intent;
  final String? profileImageUrl;
  final List<String> topArtists;
  final Map<String, double> genreDistribution;
  final bool spotifyConnected;

  const ProfileModel({
    required this.id,
    required this.name,
    required this.age,
    this.bio,
    this.intent,
    this.profileImageUrl,
    this.topArtists = const [],
    this.genreDistribution = const {},
    this.spotifyConnected = false,
  });

  factory ProfileModel.fromJson(Map<String, dynamic> json) {
    return ProfileModel(
      id: json['id']?.toString() ?? '',
      name: json['name'] ?? '',
      age: json['age'] ?? 0,
      bio: json['bio'],
      intent: json['intent'],
      profileImageUrl: json['profileImageUrl'],
      topArtists:
          (json['topArtists'] as List?)?.map((e) => e.toString()).toList() ??
          [],
      genreDistribution:
          (json['genreDistribution'] as Map?)?.map(
            (k, v) => MapEntry(k.toString(), (v as num).toDouble()),
          ) ??
          {},
      spotifyConnected: json['spotifyConnected'] ?? false,
    );
  }

  String get initials {
    final parts = name.split(' ');
    if (parts.length >= 2) {
      return '${parts[0][0]}${parts[1][0]}'.toUpperCase();
    }
    return name.isNotEmpty ? name[0].toUpperCase() : '?';
  }
}

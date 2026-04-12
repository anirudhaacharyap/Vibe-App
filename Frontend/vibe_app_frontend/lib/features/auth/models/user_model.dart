/// User model — matches backend UserDto.
class UserModel {
  final String id;
  final String name;
  final int age;
  final String email;
  final String? intent;
  final String? bio;
  final String? profileImageUrl;
  final double? latitude;
  final double? longitude;

  const UserModel({
    required this.id,
    required this.name,
    required this.age,
    required this.email,
    this.intent,
    this.bio,
    this.profileImageUrl,
    this.latitude,
    this.longitude,
  });

  factory UserModel.fromJson(Map<String, dynamic> json) {
    return UserModel(
      id: json['id']?.toString() ?? '',
      name: json['name'] ?? '',
      age: json['age'] ?? 0,
      email: json['email'] ?? '',
      intent: json['intent'],
      bio: json['bio'],
      profileImageUrl: json['profileImageUrl'],
      latitude: (json['latitude'] as num?)?.toDouble(),
      longitude: (json['longitude'] as num?)?.toDouble(),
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

/// Auth response — matches backend AuthResponse (JWT token).
class AuthResponse {
  final String token;
  final String userId;
  final String name;

  const AuthResponse({
    required this.token,
    required this.userId,
    required this.name,
  });

  factory AuthResponse.fromJson(Map<String, dynamic> json) {
    return AuthResponse(
      token: json['token'] ?? '',
      userId: json['userId']?.toString() ?? '',
      name: json['name'] ?? '',
    );
  }
}

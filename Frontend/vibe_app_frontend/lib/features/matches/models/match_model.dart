/// Match model — matches backend MatchDto.
class MatchModel {
  final String matchId;
  final String userId;
  final String name;
  final String? profileImageUrl;
  final String? lastMessage;
  final DateTime? lastMessageAt;
  final int musicScore;
  final bool isUnread;

  const MatchModel({
    required this.matchId,
    required this.userId,
    required this.name,
    this.profileImageUrl,
    this.lastMessage,
    this.lastMessageAt,
    this.musicScore = 0,
    this.isUnread = false,
  });

  factory MatchModel.fromJson(Map<String, dynamic> json) {
    return MatchModel(
      matchId: json['matchId']?.toString() ?? '',
      userId: json['userId']?.toString() ?? '',
      name: json['name'] ?? '',
      profileImageUrl: json['profileImageUrl'],
      lastMessage: json['lastMessage'],
      lastMessageAt: json['lastMessageAt'] != null
          ? DateTime.tryParse(json['lastMessageAt'])
          : null,
      musicScore: json['musicScore'] ?? 0,
      isUnread: json['isUnread'] ?? false,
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

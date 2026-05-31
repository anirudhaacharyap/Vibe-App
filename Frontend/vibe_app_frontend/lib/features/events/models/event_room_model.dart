/// Event room model — matches backend EventRoomDto.
class EventRoomModel {
  final String eventId;
  final int userCount;
  final DateTime expiresAt;
  final List<EventMember> members;

  const EventRoomModel({
    required this.eventId,
    required this.userCount,
    required this.expiresAt,
    this.members = const [],
  });

  factory EventRoomModel.fromJson(Map<String, dynamic> json) {
    return EventRoomModel(
      eventId: json['eventId']?.toString() ?? '',
      userCount: json['userCount'] ?? 0,
      expiresAt: DateTime.tryParse(json['expiresAt'] ?? '') ?? DateTime.now(),
      members:
          (json['members'] as List?)
              ?.map((e) => EventMember.fromJson(e))
              .toList() ??
          [],
    );
  }

  /// Time remaining until event ends.
  Duration get timeRemaining {
    final remaining = expiresAt.difference(DateTime.now());
    return remaining.isNegative ? Duration.zero : remaining;
  }

  bool get isActive => timeRemaining > Duration.zero;
}

/// Event room member — matches backend EventMemberDto.
class EventMember {
  final String userId;
  final String name;
  final String? profileImageUrl;
  final int musicScore;
  final double? distanceKm;

  const EventMember({
    required this.userId,
    required this.name,
    this.profileImageUrl,
    this.musicScore = 0,
    this.distanceKm,
  });

  factory EventMember.fromJson(Map<String, dynamic> json) {
    return EventMember(
      userId: json['userId']?.toString() ?? '',
      name: json['name'] ?? '',
      profileImageUrl: json['profileImageUrl'],
      musicScore: json['musicScore'] ?? 0,
      distanceKm: (json['distanceKm'] as num?)?.toDouble(),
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

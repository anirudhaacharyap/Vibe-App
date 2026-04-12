/// Encounter model — matches backend CrossedPathDto.
class EncounterModel {
  final String encounterId;
  final String userId;
  final String name;
  final int? age;
  final String? profileImageUrl;
  final bool revealed;
  final DateTime createdAt;
  final DateTime? revealAt;
  final bool matched;
  final int? musicScore;

  const EncounterModel({
    required this.encounterId,
    required this.userId,
    required this.name,
    this.age,
    this.profileImageUrl,
    required this.revealed,
    required this.createdAt,
    this.revealAt,
    this.matched = false,
    this.musicScore,
  });

  factory EncounterModel.fromJson(Map<String, dynamic> json) {
    return EncounterModel(
      encounterId: json['encounterId']?.toString() ?? '',
      userId: json['userId']?.toString() ?? '',
      name: json['name'] ?? '???',
      age: json['age'],
      profileImageUrl: json['profileImageUrl'],
      revealed: json['revealed'] ?? false,
      createdAt:
          DateTime.tryParse(json['createdAt'] ?? '') ?? DateTime.now(),
      revealAt: json['revealAt'] != null
          ? DateTime.tryParse(json['revealAt'])
          : null,
      matched: json['matched'] ?? false,
      musicScore: json['musicScore'],
    );
  }

  /// Time remaining until reveal.
  Duration? get timeUntilReveal {
    if (revealed || revealAt == null) return null;
    final remaining = revealAt!.difference(DateTime.now());
    return remaining.isNegative ? Duration.zero : remaining;
  }

  String get initials {
    if (!revealed) return '?';
    final parts = name.split(' ');
    if (parts.length >= 2) {
      return '${parts[0][0]}${parts[1][0]}'.toUpperCase();
    }
    return name.isNotEmpty ? name[0].toUpperCase() : '?';
  }
}

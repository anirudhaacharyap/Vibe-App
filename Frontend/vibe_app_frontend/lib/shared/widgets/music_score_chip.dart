import 'package:flutter/material.dart';
import '../../app/theme.dart';

/// Music match percentage chip — "♪ 87% MATCH"
///
/// accentVibe background, 2px ink border, Space Mono Bold 12px
class MusicScoreChip extends StatelessWidget {
  final int score;

  const MusicScoreChip({super.key, required this.score});

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
      decoration: BoxDecoration(
        color: VibeColors.accentVibe,
        border: Border.all(color: VibeColors.ink, width: 2),
        borderRadius: BorderRadius.zero,
      ),
      child: Text(
        '♪ $score% MATCH',
        style: VibeTextStyles.labelMd.copyWith(
          color: VibeColors.ink,
        ),
      ),
    );
  }
}

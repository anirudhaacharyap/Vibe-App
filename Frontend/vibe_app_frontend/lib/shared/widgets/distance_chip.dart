import 'package:flutter/material.dart';
import '../../app/theme.dart';

/// Distance chip — "2.3 KM"
///
/// accentHighlight background, 2px ink border, Space Mono Bold 12px
class DistanceChip extends StatelessWidget {
  final String distance;

  const DistanceChip({super.key, required this.distance});

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
      decoration: BoxDecoration(
        color: VibeColors.accentHighlight,
        border: Border.all(color: VibeColors.ink, width: 2),
        borderRadius: BorderRadius.zero,
      ),
      child: Text(
        distance.toUpperCase(),
        style: VibeTextStyles.labelMd.copyWith(
          color: VibeColors.ink,
        ),
      ),
    );
  }
}

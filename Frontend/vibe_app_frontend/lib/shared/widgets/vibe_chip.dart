import 'package:flutter/material.dart';
import '../../app/theme.dart';

/// Square-edged selection chip — neo-brutalist style.
///
/// Selected: accentHighlight fill, 2px border, subtle shadow
/// Unselected: surfaceContainer fill, 2px border, no shadow
class VibeChip extends StatelessWidget {
  final String label;
  final bool isSelected;
  final VoidCallback? onTap;

  const VibeChip({
    super.key,
    required this.label,
    this.isSelected = false,
    this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 100),
        height: 36,
        padding: const EdgeInsets.symmetric(horizontal: 16),
        decoration: BoxDecoration(
          color: isSelected
              ? VibeColors.accentHighlight
              : VibeColors.surfaceContainer,
          border: Border.all(
            color: VibeColors.ink,
            width: isSelected ? 2 : 2,
          ),
          borderRadius: BorderRadius.zero,
          boxShadow: isSelected ? VibeShadows.subtle : null,
        ),
        child: Center(
          child: Text(
            label.toUpperCase(),
            style: VibeTextStyles.labelMd.copyWith(
              color: VibeColors.ink,
            ),
          ),
        ),
      ),
    );
  }
}

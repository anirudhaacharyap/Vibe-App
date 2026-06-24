import 'package:flutter/material.dart';
import '../../app/theme.dart';

/// Bottom navigation bar — 4 tabs: Feed, Matches, Paths, Profile
///
/// 72px height, 2px top border, Space Mono Bold 10px ALL CAPS labels.
/// No Material ripple — custom tap handling.
class VibeBottomNavBar extends StatelessWidget {
  final int currentIndex;
  final ValueChanged<int> onTap;

  const VibeBottomNavBar({
    super.key,
    required this.currentIndex,
    required this.onTap,
  });

  static const _items = [
    _NavItem(icon: Icons.layers, label: 'FEED'),
    _NavItem(icon: Icons.favorite, label: 'MATCHES'),
    _NavItem(icon: Icons.near_me, label: 'PATHS'),
    _NavItem(icon: Icons.person, label: 'PROFILE'),
  ];

  @override
  Widget build(BuildContext context) {
    return Container(
      height: 72,
      decoration: const BoxDecoration(
        color: VibeColors.surfaceLowest,
        border: Border(top: BorderSide(color: VibeColors.ink, width: 2)),
      ),
      child: Row(
        children: List.generate(_items.length, (index) {
          final item = _items[index];
          final isActive = currentIndex == index;

          return Expanded(
            child: Semantics(
              button: true,
              label: '${item.label} tab',
              selected: isActive,
              child: GestureDetector(
                behavior: HitTestBehavior.opaque,
                onTap: () => onTap(index),
                child: Column(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Icon(
                      item.icon,
                      size: 24,
                      color: isActive ? VibeColors.primary : VibeColors.outline,
                    ),
                    const SizedBox(height: 4),
                    Text(
                      item.label,
                      style: VibeTextStyles.labelSm.copyWith(
                        fontSize: 10,
                        color: isActive
                            ? VibeColors.primary
                            : VibeColors.outline,
                      ),
                    ),
                  ],
                ),
              ),
            ),
          );
        }),
      ),
    );
  }
}

class _NavItem {
  final IconData icon;
  final String label;
  const _NavItem({required this.icon, required this.label});
}

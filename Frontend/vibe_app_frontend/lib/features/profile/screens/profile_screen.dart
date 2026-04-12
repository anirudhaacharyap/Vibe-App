import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../../app/theme.dart';
import '../../../shared/widgets/vibe_avatar.dart';
import '../../../shared/widgets/vibe_card.dart';
import '../../../shared/widgets/vibe_chip.dart';
import '../../../features/auth/providers/auth_provider.dart';

/// Profile screen.
class ProfileScreen extends ConsumerWidget {
  const ProfileScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final authState = ref.watch(authProvider);

    return Scaffold(
      backgroundColor: VibeColors.background,
      body: SafeArea(
        child: SingleChildScrollView(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // App bar
              Padding(
                padding: const EdgeInsets.all(16),
                child: Text('PROFILE', style: VibeTextStyles.headlineMd),
              ),

              // Avatar section
              Center(
                child: Stack(
                  children: [
                    const VibeAvatar(
                      size: VibeAvatarSize.large,
                      initials: 'ME',
                    ),
                    Positioned(
                      bottom: 0,
                      right: 0,
                      child: Container(
                        width: 24,
                        height: 24,
                        decoration: BoxDecoration(
                          color: VibeColors.accentHighlight,
                          border: Border.all(
                              color: VibeColors.ink, width: 2),
                          borderRadius: BorderRadius.zero,
                        ),
                        child: const Icon(
                          Icons.edit,
                          size: 14,
                          color: VibeColors.ink,
                        ),
                      ),
                    ),
                  ],
                ),
              ),

              const SizedBox(height: 16),

              // Name + age
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: 24),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      authState.userName ?? 'User',
                      style: VibeTextStyles.headlineLg,
                    ),
                    Text(
                      '21',
                      style: VibeTextStyles.bodyLg.copyWith(
                        color: VibeColors.outline,
                      ),
                    ),
                  ],
                ),
              ),

              const SizedBox(height: 12),

              // Intent chips
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: 24),
                child: Row(
                  children: [
                    VibeChip(label: 'BOTH', isSelected: true),
                  ],
                ),
              ),

              const SizedBox(height: 24),

              // Bio card
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: 16),
                child: VibeCard(
                  child: Text(
                    'Music lover, coffee enthusiast. Looking for people who share the same vibe.',
                    style: VibeTextStyles.bodySm,
                    textAlign: TextAlign.left,
                  ),
                ),
              ),

              const SizedBox(height: 24),

              // Stats row
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: 16),
                child: Row(
                  children: [
                    Expanded(child: _StatCard(value: '12', label: 'MATCHES')),
                    const SizedBox(width: 8),
                    Expanded(child: _StatCard(value: '5', label: 'PATHS')),
                    const SizedBox(width: 8),
                    Expanded(child: _StatCard(value: '87', label: 'SCORE')),
                  ],
                ),
              ),

              const SizedBox(height: 32),

              // Settings list
              _SettingsItem(
                label: 'Edit Profile',
                onTap: () {},
              ),
              _SettingsItem(
                label: 'Music Profile',
                onTap: () => context.push('/profile/music'),
              ),
              _SettingsItem(
                label: 'Notifications',
                onTap: () {},
              ),
              _SettingsItem(
                label: 'Privacy',
                onTap: () {},
              ),
              _SettingsItem(
                label: 'Connect Spotify',
                onTap: () => context.push('/profile/music'),
              ),
              _SettingsItem(
                label: 'Log Out',
                isDestructive: true,
                onTap: () {
                  ref.read(authProvider.notifier).logout();
                  context.go('/auth');
                },
              ),

              const SizedBox(height: 32),
            ],
          ),
        ),
      ),
    );
  }
}

// ─── Stat Card ───────────────────────────────────────────
class _StatCard extends StatelessWidget {
  final String value;
  final String label;

  const _StatCard({required this.value, required this.label});

  @override
  Widget build(BuildContext context) {
    return VibeCard(
      padding: const EdgeInsets.symmetric(vertical: 16, horizontal: 8),
      child: Column(
        children: [
          Text(
            value,
            style: VibeTextStyles.statLg.copyWith(
              color: VibeColors.primary,
            ),
          ),
          const SizedBox(height: 4),
          Text(label, style: VibeTextStyles.labelSm),
        ],
      ),
    );
  }
}

// ─── Settings Item ───────────────────────────────────────
class _SettingsItem extends StatelessWidget {
  final String label;
  final VoidCallback onTap;
  final bool isDestructive;

  const _SettingsItem({
    required this.label,
    required this.onTap,
    this.isDestructive = false,
  });

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      behavior: HitTestBehavior.opaque,
      child: Container(
        height: 52,
        padding: const EdgeInsets.symmetric(horizontal: 24),
        decoration: const BoxDecoration(
          border: Border(
            bottom: BorderSide(
              color: VibeColors.outlineVariant,
              width: 1,
            ),
          ),
        ),
        child: Row(
          children: [
            Expanded(
              child: Text(
                label,
                style: VibeTextStyles.bodyMedium.copyWith(
                  color:
                      isDestructive ? VibeColors.error : VibeColors.ink,
                ),
              ),
            ),
            Icon(
              Icons.chevron_right,
              color: VibeColors.outline,
              size: 20,
            ),
          ],
        ),
      ),
    );
  }
}

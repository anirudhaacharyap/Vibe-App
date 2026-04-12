import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../app/theme.dart';
import '../../../core/utils/date_formatter.dart';
import '../../../shared/widgets/vibe_avatar.dart';
import '../../../shared/widgets/vibe_button.dart';
import '../../../shared/widgets/vibe_card.dart';
import '../models/encounter_model.dart';
import '../providers/encounter_provider.dart';

/// Crossed Paths screen — revealed and unrevealed encounters.
class CrossedPathsScreen extends ConsumerStatefulWidget {
  const CrossedPathsScreen({super.key});

  @override
  ConsumerState<CrossedPathsScreen> createState() =>
      _CrossedPathsScreenState();
}

class _CrossedPathsScreenState extends ConsumerState<CrossedPathsScreen> {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      ref.read(encounterProvider.notifier).loadEncounters();
    });
  }

  @override
  Widget build(BuildContext context) {
    final encounterState = ref.watch(encounterProvider);
    final unrevealed = encounterState.encounters
        .where((e) => !e.revealed)
        .toList();
    final revealed = encounterState.encounters
        .where((e) => e.revealed)
        .toList();

    return Scaffold(
      backgroundColor: VibeColors.background,
      body: SafeArea(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Padding(
              padding: const EdgeInsets.all(16),
              child: Text('CROSSED PATHS',
                  style: VibeTextStyles.headlineMd),
            ),

            Expanded(
              child: encounterState.isLoading
                  ? const Center(
                      child: CircularProgressIndicator(
                          color: VibeColors.primary))
                  : encounterState.encounters.isEmpty
                      ? _buildEmptyState()
                      : ListView(
                          padding:
                              const EdgeInsets.symmetric(horizontal: 16),
                          children: [
                            // Pending reveals banner
                            if (unrevealed.isNotEmpty)
                              _buildPendingBanner(unrevealed.length),

                            const SizedBox(height: 16),

                            // Revealed encounters
                            ...revealed.map((e) => Padding(
                                  padding:
                                      const EdgeInsets.only(bottom: 16),
                                  child:
                                      _RevealedEncounterCard(encounter: e),
                                )),

                            // Unrevealed encounters
                            ...unrevealed.map((e) => Padding(
                                  padding:
                                      const EdgeInsets.only(bottom: 16),
                                  child: _UnrevealedEncounterCard(
                                      encounter: e),
                                )),
                          ],
                        ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildPendingBanner(int count) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: VibeColors.secondary,
        border: Border.all(
            color: VibeColors.accentHighlight, width: 2),
        borderRadius: BorderRadius.zero,
      ),
      child: Row(
        children: [
          Expanded(
            child: Text(
              '$count PATH${count > 1 ? 'S' : ''} REVEALING SOON',
              style: VibeTextStyles.headlineSm.copyWith(
                color: VibeColors.accentHighlight,
                fontSize: 16,
              ),
            ),
          ),
          // Progress bar placeholder
          SizedBox(
            width: 80,
            height: 4,
            child: Container(
              color: VibeColors.primary,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildEmptyState() {
    return Center(
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Container(
            width: 80,
            height: 80,
            decoration: BoxDecoration(
              color: VibeColors.surfaceContainer,
              border: Border.all(color: VibeColors.ink, width: 2),
              borderRadius: BorderRadius.zero,
            ),
            child: const Icon(
              Icons.near_me_outlined,
              color: VibeColors.outline,
              size: 32,
            ),
          ),
          const SizedBox(height: 16),
          Text('NO CROSSED PATHS YET', style: VibeTextStyles.headlineSm),
          const SizedBox(height: 8),
          Text(
            'Go out and explore!',
            style: VibeTextStyles.bodySm,
          ),
        ],
      ),
    );
  }
}

// ─── Revealed encounter card ─────────────────────────────
class _RevealedEncounterCard extends StatelessWidget {
  final EncounterModel encounter;

  const _RevealedEncounterCard({required this.encounter});

  @override
  Widget build(BuildContext context) {
    return VibeCard(
      child: Row(
        children: [
          VibeAvatar(
            size: VibeAvatarSize.medium,
            imageUrl: encounter.profileImageUrl,
            initials: encounter.initials,
          ),
          const SizedBox(width: 16),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(encounter.name, style: VibeTextStyles.titleLg),
                if (encounter.age != null)
                  Text(
                    '${encounter.age}',
                    style: VibeTextStyles.bodySm,
                  ),
                Text(
                  'CROSSED PATHS ${DateFormatter.relativeTime(encounter.createdAt).toUpperCase()}',
                  style: VibeTextStyles.labelSm,
                ),
              ],
            ),
          ),
          if (encounter.matched)
            Container(
              padding: const EdgeInsets.symmetric(
                  horizontal: 10, vertical: 4),
              decoration: BoxDecoration(
                color: VibeColors.accentHighlight,
                border: Border.all(color: VibeColors.ink, width: 2),
                borderRadius: BorderRadius.zero,
              ),
              child: Text(
                'MATCHED',
                style: VibeTextStyles.labelMd,
              ),
            )
          else
            SizedBox(
              height: 32,
              child: VibeButton(
                label: 'SAY HI',
                height: 32,
                onPressed: () {},
              ),
            ),
        ],
      ),
    );
  }
}

// ─── Unrevealed encounter card ───────────────────────────
class _UnrevealedEncounterCard extends StatelessWidget {
  final EncounterModel encounter;

  const _UnrevealedEncounterCard({required this.encounter});

  @override
  Widget build(BuildContext context) {
    final remaining = encounter.timeUntilReveal;

    return Opacity(
      opacity: 0.5,
      child: VibeCard(
        child: Row(
          children: [
            VibeAvatar(
              size: VibeAvatarSize.medium,
              initials: '?',
            ),
            const SizedBox(width: 16),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text('???', style: VibeTextStyles.titleLg),
                  Text(
                    'CROSSED PATHS ${DateFormatter.relativeTime(encounter.createdAt).toUpperCase()}',
                    style: VibeTextStyles.labelSm,
                  ),
                ],
              ),
            ),
            Text(
              remaining != null
                  ? 'REVEALS IN ${DateFormatter.countdown(remaining)}'
                  : 'REVEALING...',
              style: VibeTextStyles.statMd.copyWith(fontSize: 12),
            ),
          ],
        ),
      ),
    );
  }
}

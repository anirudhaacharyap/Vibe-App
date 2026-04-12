import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../../app/theme.dart';
import '../../../core/utils/date_formatter.dart';
import '../../../shared/widgets/vibe_avatar.dart';
import '../../../shared/widgets/vibe_card.dart';
import '../../../shared/widgets/vibe_input_field.dart';
import '../models/match_model.dart';
import '../providers/match_provider.dart';

/// Matches screen — new matches + full match list.
class MatchesScreen extends ConsumerStatefulWidget {
  const MatchesScreen({super.key});

  @override
  ConsumerState<MatchesScreen> createState() => _MatchesScreenState();
}

class _MatchesScreenState extends ConsumerState<MatchesScreen> {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      ref.read(matchProvider.notifier).loadMatches();
    });
  }

  @override
  Widget build(BuildContext context) {
    final matchState = ref.watch(matchProvider);
    final newMatches =
        matchState.matches.where((m) => m.lastMessage == null).toList();
    final chatMatches =
        matchState.matches.where((m) => m.lastMessage != null).toList();

    return Scaffold(
      backgroundColor: VibeColors.background,
      body: SafeArea(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // App bar
            Padding(
              padding: const EdgeInsets.all(16),
              child: Text('MATCHES', style: VibeTextStyles.headlineMd),
            ),

            // Search field
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16),
              child: VibeInputField(
                hint: 'Search matches...',
              ),
            ),

            const SizedBox(height: 20),

            // Content
            Expanded(
              child: matchState.isLoading
                  ? const Center(
                      child: CircularProgressIndicator(
                          color: VibeColors.primary))
                  : matchState.matches.isEmpty
                      ? _buildEmptyState()
                      : ListView(
                          padding: const EdgeInsets.symmetric(horizontal: 16),
                          children: [
                            // New matches horizontal row
                            if (newMatches.isNotEmpty) ...[
                              Text(
                                'NEW',
                                style: VibeTextStyles.labelMd.copyWith(
                                  color: VibeColors.primary,
                                  letterSpacing: 2,
                                ),
                              ),
                              const SizedBox(height: 8),
                              SizedBox(
                                height: 96,
                                child: ListView.separated(
                                  scrollDirection: Axis.horizontal,
                                  itemCount: newMatches.length,
                                  separatorBuilder: (_, __) =>
                                      const SizedBox(width: 12),
                                  itemBuilder: (context, index) {
                                    return _NewMatchItem(
                                      match: newMatches[index],
                                      onTap: () => _openChat(newMatches[index]),
                                    );
                                  },
                                ),
                              ),
                              const SizedBox(height: 24),
                            ],

                            // Chat matches vertical list
                            ...chatMatches.map((match) {
                              return Padding(
                                padding: const EdgeInsets.only(bottom: 16),
                                child: _MatchListItem(
                                  match: match,
                                  onTap: () => _openChat(match),
                                ),
                              );
                            }),
                          ],
                        ),
            ),
          ],
        ),
      ),
    );
  }

  void _openChat(MatchModel match) {
    context.push(
      '/matches/${match.matchId}/chat?name=${match.name}',
    );
  }

  Widget _buildEmptyState() {
    return Center(
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Text('NO MATCHES YET', style: VibeTextStyles.headlineSm),
          const SizedBox(height: 8),
          Text('Keep swiping to connect', style: VibeTextStyles.bodySm),
        ],
      ),
    );
  }
}

// ─── New match item (horizontal) ─────────────────────────
class _NewMatchItem extends StatelessWidget {
  final MatchModel match;
  final VoidCallback onTap;

  const _NewMatchItem({required this.match, required this.onTap});

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Stack(
            children: [
              VibeAvatar(
                size: VibeAvatarSize.small,
                imageUrl: match.profileImageUrl,
                initials: match.initials,
                borderColor: VibeColors.primary,
              ),
              // Unread dot
              Positioned(
                top: 0,
                right: 0,
                child: Container(
                  width: 8,
                  height: 8,
                  color: VibeColors.primary,
                ),
              ),
            ],
          ),
          const SizedBox(height: 6),
          SizedBox(
            width: 56,
            child: Text(
              match.name.split(' ').first,
              style: VibeTextStyles.labelSm.copyWith(
                color: VibeColors.ink,
                fontSize: 11,
              ),
              textAlign: TextAlign.center,
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
            ),
          ),
        ],
      ),
    );
  }
}

// ─── Match list item ────────────────────────────────────
class _MatchListItem extends StatelessWidget {
  final MatchModel match;
  final VoidCallback onTap;

  const _MatchListItem({required this.match, required this.onTap});

  @override
  Widget build(BuildContext context) {
    return VibeCard(
      onTap: onTap,
      padding: const EdgeInsets.all(12),
      border: match.isUnread
          ? Border(
              left: const BorderSide(color: VibeColors.primary, width: 4),
              top: const BorderSide(color: VibeColors.ink, width: 2),
              right: const BorderSide(color: VibeColors.ink, width: 2),
              bottom: const BorderSide(color: VibeColors.ink, width: 2),
            )
          : null,
      shadow: VibeShadows.subtle,
      child: Row(
        children: [
          VibeAvatar(
            size: VibeAvatarSize.small,
            imageUrl: match.profileImageUrl,
            initials: match.initials,
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  match.name,
                  style: VibeTextStyles.titleLg.copyWith(
                    color: match.isUnread
                        ? VibeColors.primary
                        : VibeColors.ink,
                  ),
                ),
                if (match.lastMessage != null)
                  Text(
                    match.lastMessage!,
                    style: VibeTextStyles.bodySm,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
              ],
            ),
          ),
          if (match.lastMessageAt != null)
            Text(
              DateFormatter.relativeTime(match.lastMessageAt!),
              style: VibeTextStyles.labelSm,
            ),
        ],
      ),
    );
  }
}

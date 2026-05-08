import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_card_swiper/flutter_card_swiper.dart';
import 'package:go_router/go_router.dart';
import '../../../app/theme.dart';
import '../../../core/utils/distance_formatter.dart';
import '../../../shared/widgets/vibe_avatar.dart';
import '../../../shared/widgets/vibe_button.dart';
import '../../../shared/widgets/music_score_chip.dart';
import '../../../shared/widgets/distance_chip.dart';
import '../models/feed_card_model.dart';
import '../providers/feed_provider.dart';


/// Feed screen — core swipe card stack.
class FeedScreen extends ConsumerStatefulWidget {
  const FeedScreen({super.key});

  @override
  ConsumerState<FeedScreen> createState() => _FeedScreenState();
}

class _FeedScreenState extends ConsumerState<FeedScreen> {
  final CardSwiperController _swiperController = CardSwiperController();

  @override
  void initState() {
    super.initState();
    // Load feed on init
    WidgetsBinding.instance.addPostFrameCallback((_) {
      ref.read(feedProvider.notifier).loadFeed();
    });
  }

  @override
  void dispose() {
    _swiperController.dispose();
    super.dispose();
  }

  Future<void> _onSwipe(
    int previousIndex,
    int? currentIndex,
    CardSwiperDirection direction,
  ) async {
    final cards = ref.read(feedProvider).cards;
    if (previousIndex >= cards.length) return;
    final card = cards[previousIndex];

    final swipeDirection =
        direction == CardSwiperDirection.right ? 'like' : 'pass';

    final result = await ref.read(feedProvider.notifier).swipe(
          swipedId: card.userId,
          direction: swipeDirection,
        );

    // If matched, show overlay
    if (result != null && result['matched'] == true && mounted) {
      context.push('/match-overlay', extra: {
        'matchName': card.name,
        'matchImageUrl': card.profileImageUrl,
        'musicScore': card.musicScore,
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final feedState = ref.watch(feedProvider);
    final screenWidth = MediaQuery.of(context).size.width;
    final screenHeight = MediaQuery.of(context).size.height;

    return Scaffold(
      backgroundColor: VibeColors.background,
      body: SafeArea(
        child: Column(
          children: [
            // Custom app bar
            _buildAppBar(),

            // Cards area
            Expanded(
              child: feedState.isLoading
                  ? const Center(
                      child: CircularProgressIndicator(
                        color: VibeColors.primary,
                      ),
                    )
                  : feedState.cards.isEmpty
                      ? _buildEmptyState()
                      : _buildSwipeStack(feedState.cards, screenWidth, screenHeight),
            ),

            // Action buttons
            if (feedState.cards.isNotEmpty) ...[
              _buildActionButtons(),
              const SizedBox(height: 16),
            ],
          ],
        ),
      ),
    );
  }

  /// Custom top app bar.
  Widget _buildAppBar() {
    return Container(
      height: 56,
      padding: const EdgeInsets.symmetric(horizontal: 16),
      decoration: const BoxDecoration(
        color: VibeColors.background,
        border: Border(
          bottom: BorderSide(color: VibeColors.ink, width: 2),
        ),
      ),
      child: Row(
        children: [
          Text(
            'VIBE',
            style: VibeTextStyles.headlineMd.copyWith(
              color: VibeColors.primary,
            ),
          ),
          const Spacer(),
          // Notification button
          Semantics(
            button: true,
            label: 'Notifications',
            child: GestureDetector(
              onTap: () {},
              child: Container(
                width: 40,
                height: 40,
                decoration: BoxDecoration(
                  border: Border.all(color: VibeColors.ink, width: 2),
                  borderRadius: BorderRadius.zero,
                ),
                child: const Icon(
                  Icons.notifications_outlined,
                  color: VibeColors.ink,
                  size: 20,
                ),
              ),
            ),
          ),
          const SizedBox(width: 8),
          const VibeAvatar(
            size: VibeAvatarSize.small,
            initials: 'ME',
          ),
        ],
      ),
    );
  }

  /// Swipe card stack.
  Widget _buildSwipeStack(
    List<FeedCardModel> cards,
    double screenWidth,
    double screenHeight,
  ) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
      child: CardSwiper(
        controller: _swiperController,
        cardsCount: cards.length,
        numberOfCardsDisplayed: cards.length < 3 ? cards.length : 3,
        onSwipe: (prev, curr, dir) {
          _onSwipe(prev, curr, dir);
          return true;
        },
        padding: EdgeInsets.zero,
        cardBuilder: (context, index, percentThresholdX, percentThresholdY) {
          if (index >= cards.length) return const SizedBox.shrink();
          return _FeedCardWidget(
            card: cards[index],
            swipeProgress: percentThresholdX / 100,
          );
        },
      ),
    );
  }

  /// Action buttons row.
  Widget _buildActionButtons() {
    return Row(
      mainAxisAlignment: MainAxisAlignment.center,
      children: [
        // Pass button
        Semantics(
          button: true,
          label: 'Pass',
          child: GestureDetector(
            onTap: () => _swiperController.swipe(CardSwiperDirection.left),
            child: Container(
              width: 56,
              height: 56,
              decoration: BoxDecoration(
                color: VibeColors.surfaceLowest,
                border: Border.all(color: VibeColors.ink, width: 2),
                borderRadius: BorderRadius.zero,
                boxShadow: VibeShadows.subtle,
              ),
              child: const Icon(
                Icons.close,
                color: VibeColors.error,
                size: 24,
              ),
            ),
          ),
        ),

        const SizedBox(width: 16),

        // Super like button
        Semantics(
          button: true,
          label: 'Super Like',
          child: GestureDetector(
            onTap: () {},
            child: Container(
              width: 48,
              height: 48,
              decoration: BoxDecoration(
                color: VibeColors.accentHighlight,
                border: Border.all(color: VibeColors.ink, width: 2),
                borderRadius: BorderRadius.zero,
                boxShadow: VibeShadows.subtle,
              ),
              child: const Icon(
                Icons.star,
                color: VibeColors.ink,
                size: 20,
              ),
            ),
          ),
        ),

        const SizedBox(width: 16),

        // Like button
        Semantics(
          button: true,
          label: 'Like',
          child: GestureDetector(
            onTap: () => _swiperController.swipe(CardSwiperDirection.right),
            child: Container(
              width: 64,
              height: 64,
              decoration: BoxDecoration(
                color: VibeColors.primary,
                border: Border.all(color: VibeColors.ink, width: 2),
                borderRadius: BorderRadius.zero,
                boxShadow: VibeShadows.primary,
              ),
              child: const Icon(
                Icons.favorite,
                color: Colors.white,
                size: 28,
              ),
            ),
          ),
        ),
      ],
    );
  }

  /// Empty state.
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
              Icons.music_off,
              color: VibeColors.outline,
              size: 32,
            ),
          ),
          const SizedBox(height: 16),
          Text('NO MORE VIBES', style: VibeTextStyles.headlineSm),
          const SizedBox(height: 8),
          Text('Check back later', style: VibeTextStyles.bodySm),
          const SizedBox(height: 24),
          VibeButton(
            label: 'REFRESH',
            variant: VibeButtonVariant.ghost,
            onPressed: () => ref.read(feedProvider.notifier).loadFeed(),
            width: 160,
          ),
        ],
      ),
    );
  }
}

// ─── Feed Card Widget ────────────────────────────────────
class _FeedCardWidget extends StatelessWidget {
  final FeedCardModel card;
  final double swipeProgress;

  const _FeedCardWidget({
    required this.card,
    this.swipeProgress = 0,
  });

  @override
  Widget build(BuildContext context) {
    return Container(
      decoration: BoxDecoration(
        color: VibeColors.surfaceLowest,
        border: Border.all(color: VibeColors.ink, width: 2),
        borderRadius: BorderRadius.zero,
        boxShadow: VibeShadows.primary,
      ),
      clipBehavior: Clip.antiAlias,
      child: Stack(
        children: [
          // Full card layout
          Column(
            children: [
              // Photo area — 65%
              Expanded(
                flex: 65,
                child: Stack(
                  fit: StackFit.expand,
                  children: [
                    // Photo or gradient placeholder
                    Container(
                      decoration: BoxDecoration(
                        gradient: LinearGradient(
                          begin: Alignment.topLeft,
                          end: Alignment.bottomRight,
                          colors: [
                            VibeColors.accentVibe,
                            VibeColors.primary,
                          ],
                        ),
                      ),
                      child: Center(
                        child: Text(
                          card.initials,
                          style: VibeTextStyles.displayLg.copyWith(
                            color: Colors.white.withOpacity(0.3),
                            fontSize: 80,
                          ),
                        ),
                      ),
                    ),

                    // Bottom gradient overlay
                    Positioned(
                      left: 0,
                      right: 0,
                      bottom: 0,
                      height: 120,
                      child: Container(
                        decoration: BoxDecoration(
                          gradient: LinearGradient(
                            begin: Alignment.topCenter,
                            end: Alignment.bottomCenter,
                            colors: [
                              Colors.transparent,
                              VibeColors.ink.withOpacity(0.8),
                            ],
                          ),
                        ),
                      ),
                    ),

                    // Name + chips over gradient
                    Positioned(
                      left: 16,
                      bottom: 16,
                      right: 16,
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            '${card.name}, ${card.age}',
                            style: VibeTextStyles.headlineMd.copyWith(
                              color: Colors.white,
                            ),
                          ),
                          const SizedBox(height: 8),
                          Row(
                            children: [
                              DistanceChip(
                                distance: DistanceFormatter.formatKm(
                                    card.distanceKm),
                              ),
                              const SizedBox(width: 8),
                              MusicScoreChip(score: card.musicScore),
                            ],
                          ),
                        ],
                      ),
                    ),

                    // Event badge
                    if (card.inSameEvent)
                      Positioned(
                        top: 12,
                        right: 12,
                        child: Container(
                          padding: const EdgeInsets.symmetric(
                              horizontal: 10, vertical: 4),
                          decoration: BoxDecoration(
                            color: VibeColors.primary,
                            border: Border.all(
                                color: VibeColors.ink, width: 2),
                            borderRadius: BorderRadius.zero,
                          ),
                          child: Text(
                            'AT THIS EVENT',
                            style: VibeTextStyles.labelSm.copyWith(
                              color: VibeColors.ink,
                              fontSize: 10,
                            ),
                          ),
                        ),
                      ),
                  ],
                ),
              ),

              // Info area — 35%
              Expanded(
                flex: 35,
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      // Bio
                      if (card.bio != null)
                        Text(
                          card.bio!,
                          style: VibeTextStyles.bodySm,
                          maxLines: 2,
                          overflow: TextOverflow.ellipsis,
                        ),

                      const Spacer(),

                      // Artist pills
                      if (card.topArtists.isNotEmpty)
                        SizedBox(
                          height: 30,
                          child: ListView.separated(
                            scrollDirection: Axis.horizontal,
                            itemCount: card.topArtists.length,
                            separatorBuilder: (_, __) =>
                                const SizedBox(width: 6),
                            itemBuilder: (context, index) {
                              return Container(
                                padding: const EdgeInsets.symmetric(
                                    horizontal: 10, vertical: 4),
                                decoration: BoxDecoration(
                                  color: VibeColors.surfaceContainer,
                                  border: Border.all(
                                      color: VibeColors.ink, width: 2),
                                  borderRadius: BorderRadius.zero,
                                ),
                                child: Text(
                                  card.topArtists[index],
                                  style: VibeTextStyles.labelSm.copyWith(
                                    color: VibeColors.ink,
                                    fontSize: 11,
                                  ),
                                ),
                              );
                            },
                          ),
                        ),
                    ],
                  ),
                ),
              ),
            ],
          ),

          // ─── Swipe overlays ───────────────────────────
          // LIKE overlay (swiping right)
          if (swipeProgress > 0.1)
            Positioned.fill(
              child: Opacity(
                opacity: (swipeProgress.abs()).clamp(0.0, 1.0),
                child: Center(
                  child: Transform.rotate(
                    angle: -0.26, // -15 degrees
                    child: Container(
                      padding: const EdgeInsets.symmetric(
                          horizontal: 20, vertical: 8),
                      decoration: BoxDecoration(
                        border: Border.all(
                          color: const Color(0xFF4CAF50),
                          width: 4,
                        ),
                        borderRadius: BorderRadius.zero,
                      ),
                      child: Text(
                        'LIKE',
                        style: VibeTextStyles.displayLg.copyWith(
                          fontSize: 48,
                          color: const Color(0xFF4CAF50),
                        ),
                      ),
                    ),
                  ),
                ),
              ),
            ),

          // NOPE overlay (swiping left)
          if (swipeProgress < -0.1)
            Positioned.fill(
              child: Opacity(
                opacity: (swipeProgress.abs()).clamp(0.0, 1.0),
                child: Center(
                  child: Transform.rotate(
                    angle: 0.26, // 15 degrees
                    child: Container(
                      padding: const EdgeInsets.symmetric(
                          horizontal: 20, vertical: 8),
                      decoration: BoxDecoration(
                        border: Border.all(
                          color: VibeColors.error,
                          width: 4,
                        ),
                        borderRadius: BorderRadius.zero,
                      ),
                      child: Text(
                        'NOPE',
                        style: VibeTextStyles.displayLg.copyWith(
                          fontSize: 48,
                          color: VibeColors.error,
                        ),
                      ),
                    ),
                  ),
                ),
              ),
            ),
        ],
      ),
    );
  }
}

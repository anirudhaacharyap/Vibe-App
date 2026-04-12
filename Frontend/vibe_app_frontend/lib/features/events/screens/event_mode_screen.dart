import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../app/theme.dart';
import '../../../core/utils/date_formatter.dart';
import '../../../core/utils/distance_formatter.dart';
import '../../../shared/widgets/vibe_avatar.dart';
import '../models/event_room_model.dart';
import '../providers/event_provider.dart';

/// Event Mode screen — dark venue aesthetic.
class EventModeScreen extends ConsumerStatefulWidget {
  const EventModeScreen({super.key});

  @override
  ConsumerState<EventModeScreen> createState() => _EventModeScreenState();
}

class _EventModeScreenState extends ConsumerState<EventModeScreen>
    with TickerProviderStateMixin {
  // Equalizer animation controllers
  late final List<AnimationController> _eqControllers;
  late final List<Animation<double>> _eqAnimations;

  // Pulsing LIVE dot
  late AnimationController _pulseController;
  late Animation<double> _pulseAnimation;

  @override
  void initState() {
    super.initState();

    // Load event data
    WidgetsBinding.instance.addPostFrameCallback((_) {
      ref.read(eventProvider.notifier).loadActiveEvent();
    });

    // Bottom equalizer — 5 bars
    _eqControllers = List.generate(5, (index) {
      return AnimationController(
        duration: Duration(milliseconds: 400 + index * 120),
        vsync: this,
      );
    });

    _eqAnimations = _eqControllers.map((c) {
      return Tween<double>(begin: 4, end: 48).animate(
        CurvedAnimation(parent: c, curve: Curves.easeInOut),
      );
    }).toList();

    for (int i = 0; i < _eqControllers.length; i++) {
      Future.delayed(Duration(milliseconds: i * 150), () {
        if (mounted) _eqControllers[i].repeat(reverse: true);
      });
    }

    // Pulsing LIVE dot
    _pulseController = AnimationController(
      duration: const Duration(milliseconds: 1000),
      vsync: this,
    )..repeat(reverse: true);

    _pulseAnimation = Tween<double>(begin: 0.3, end: 1.0).animate(
      CurvedAnimation(parent: _pulseController, curve: Curves.easeInOut),
    );
  }

  @override
  void dispose() {
    for (final c in _eqControllers) {
      c.dispose();
    }
    _pulseController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final eventState = ref.watch(eventProvider);
    final screenWidth = MediaQuery.of(context).size.width;

    return Scaffold(
      backgroundColor: VibeColors.secondary,
      body: SafeArea(
        child: eventState.activeEvent == null
            ? _buildNoEventState()
            : Column(
                children: [
                  // Custom app bar
                  _buildAppBar(eventState.activeEvent!),

                  const SizedBox(height: 16),

                  // Stats banner
                  _buildStatsBanner(eventState.activeEvent!),

                  const SizedBox(height: 16),

                  // People grid
                  Expanded(
                    child: _buildPeopleGrid(eventState.members),
                  ),

                  // Equalizer animation
                  _buildEqualizer(screenWidth),
                ],
              ),
      ),
    );
  }

  /// Custom dark app bar.
  Widget _buildAppBar(EventRoomModel event) {
    final remaining = event.timeRemaining;

    return Padding(
      padding: const EdgeInsets.all(16),
      child: Row(
        children: [
          Text(
            'EVENT MODE',
            style: VibeTextStyles.headlineSm.copyWith(
              color: VibeColors.accentHighlight,
              letterSpacing: 2,
            ),
          ),
          const SizedBox(width: 12),

          // LIVE indicator
          AnimatedBuilder(
            animation: _pulseAnimation,
            builder: (context, _) {
              return Opacity(
                opacity: _pulseAnimation.value,
                child: Container(
                  width: 8,
                  height: 8,
                  color: const Color(0xFFFF3B30),
                ),
              );
            },
          ),
          const SizedBox(width: 4),
          Text(
            'LIVE',
            style: VibeTextStyles.labelMd.copyWith(
              color: const Color(0xFFFF3B30),
            ),
          ),

          const Spacer(),

          Text(
            'ENDS IN ${DateFormatter.countdown(remaining)}',
            style: VibeTextStyles.labelMd.copyWith(
              color: VibeColors.accentVibe,
            ),
          ),
        ],
      ),
    );
  }

  /// Stats banner.
  Widget _buildStatsBanner(EventRoomModel event) {
    return Container(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
      decoration: BoxDecoration(
        color: VibeColors.surfaceLowest.withOpacity(0.1),
        border: Border.all(
          color: VibeColors.surfaceLowest.withOpacity(0.2),
          width: 1,
        ),
        borderRadius: BorderRadius.zero,
      ),
      child: Text(
        '${event.userCount} PEOPLE HERE',
        style: VibeTextStyles.headlineSm.copyWith(
          color: VibeColors.accentHighlight,
          fontSize: 16,
        ),
      ),
    );
  }

  /// People grid.
  Widget _buildPeopleGrid(List<EventMember> members) {
    return GridView.builder(
      padding: const EdgeInsets.all(16),
      gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
        crossAxisCount: 2,
        mainAxisSpacing: 12,
        crossAxisSpacing: 12,
        childAspectRatio: 0.85,
      ),
      itemCount: members.length,
      itemBuilder: (context, index) {
        return _PersonTile(member: members[index]);
      },
    );
  }

  /// Bottom equalizer.
  Widget _buildEqualizer(double screenWidth) {
    final barColors = [
      VibeColors.primary,
      VibeColors.accentVibe,
      VibeColors.accentHighlight,
      VibeColors.primary,
      VibeColors.accentVibe,
    ];

    return Container(
      height: 56,
      padding: const EdgeInsets.symmetric(horizontal: 16),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.end,
        children: List.generate(5, (index) {
          return Expanded(
            child: AnimatedBuilder(
              animation: _eqAnimations[index],
              builder: (context, _) {
                return Container(
                  margin: const EdgeInsets.symmetric(horizontal: 2),
                  height: _eqAnimations[index].value,
                  color: barColors[index],
                );
              },
            ),
          );
        }),
      ),
    );
  }

  /// No event state.
  Widget _buildNoEventState() {
    return Center(
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Container(
            width: 80,
            height: 80,
            decoration: BoxDecoration(
              color: VibeColors.surfaceLowest.withOpacity(0.1),
              border: Border.all(
                color: VibeColors.surfaceLowest.withOpacity(0.2),
              ),
              borderRadius: BorderRadius.zero,
            ),
            child: Icon(
              Icons.event_busy,
              color: VibeColors.accentHighlight.withOpacity(0.5),
              size: 32,
            ),
          ),
          const SizedBox(height: 16),
          Text(
            'NO ACTIVE EVENT',
            style: VibeTextStyles.headlineSm.copyWith(
              color: VibeColors.accentHighlight,
            ),
          ),
          const SizedBox(height: 8),
          Text(
            'Events activate when enough\npeople are nearby',
            style: VibeTextStyles.bodySm.copyWith(
              color: VibeColors.outline,
            ),
            textAlign: TextAlign.center,
          ),
        ],
      ),
    );
  }
}

// ─── Person Tile ─────────────────────────────────────────
class _PersonTile extends StatelessWidget {
  final EventMember member;

  const _PersonTile({required this.member});

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: VibeColors.surfaceLowest.withOpacity(0.1),
        border: Border.all(
          color: VibeColors.surfaceLowest.withOpacity(0.2),
          width: 1,
        ),
        borderRadius: BorderRadius.zero,
      ),
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          VibeAvatar(
            size: VibeAvatarSize.medium,
            imageUrl: member.profileImageUrl,
            initials: member.initials,
            borderColor: VibeColors.primary,
          ),
          const SizedBox(height: 8),
          Text(
            member.name.split(' ').first,
            style: VibeTextStyles.headlineSm.copyWith(
              color: Colors.white,
              fontSize: 14,
            ),
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
          ),
          const SizedBox(height: 2),
          Text(
            '${member.musicScore}% match',
            style: VibeTextStyles.labelSm.copyWith(
              color: VibeColors.accentVibe,
            ),
          ),
          if (member.distanceKm != null)
            Text(
              DistanceFormatter.formatKm(member.distanceKm!),
              style: VibeTextStyles.labelSm,
            ),
        ],
      ),
    );
  }
}

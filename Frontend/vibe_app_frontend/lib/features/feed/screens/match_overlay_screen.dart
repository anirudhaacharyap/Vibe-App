import 'dart:math';
import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import '../../../app/theme.dart';
import '../../../shared/widgets/vibe_avatar.dart';
import '../../../shared/widgets/vibe_button.dart';

/// Match overlay — full-screen celebration on mutual match.
class MatchOverlayScreen extends StatefulWidget {
  final String matchName;
  final String? matchImageUrl;
  final int musicScore;

  const MatchOverlayScreen({
    super.key,
    required this.matchName,
    this.matchImageUrl,
    required this.musicScore,
  });

  @override
  State<MatchOverlayScreen> createState() => _MatchOverlayScreenState();
}

class _MatchOverlayScreenState extends State<MatchOverlayScreen>
    with TickerProviderStateMixin {
  late AnimationController _confettiController;

  @override
  void initState() {
    super.initState();
    _confettiController = AnimationController(
      duration: const Duration(seconds: 3),
      vsync: this,
    )..repeat();
  }

  @override
  void dispose() {
    _confettiController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final screenWidth = MediaQuery.of(context).size.width;

    return Scaffold(
      backgroundColor: VibeColors.secondary,
      body: SafeArea(
        child: Stack(
          children: [
            // Confetti effect — animated colored squares
            ...List.generate(20, (index) {
              return AnimatedBuilder(
                animation: _confettiController,
                builder: (context, _) {
                  final y =
                      (_confettiController.value *
                          MediaQuery.of(context).size.height *
                          1.5) -
                      (index * 40.0);
                  final x = (index * 19.0) % screenWidth;
                  final colors = [
                    VibeColors.primary,
                    VibeColors.accentHighlight,
                    VibeColors.accentVibe,
                  ];

                  return Positioned(
                    left: x,
                    top: y % MediaQuery.of(context).size.height,
                    child: Transform.rotate(
                      angle: _confettiController.value * pi * 2,
                      child: Container(
                        width: 8 + (index % 3) * 4.0,
                        height: 8 + (index % 3) * 4.0,
                        color: colors[index % colors.length],
                      ),
                    ),
                  );
                },
              );
            }),

            // Main content
            Center(
              child: Padding(
                padding: const EdgeInsets.symmetric(horizontal: 32),
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      "IT'S A",
                      style: VibeTextStyles.headlineMd.copyWith(
                        color: VibeColors.accentHighlight,
                      ),
                    ),
                    Text(
                      'MATCH',
                      style: VibeTextStyles.displayLg.copyWith(
                        fontSize: 72,
                        fontWeight: FontWeight.w900,
                        color: VibeColors.accentHighlight,
                      ),
                    ),
                    const SizedBox(height: 8),
                    Text(
                      'You and ${widget.matchName} vibed',
                      style: VibeTextStyles.bodyLg.copyWith(
                        color: Colors.white,
                      ),
                    ),

                    const SizedBox(height: 32),

                    // Overlapping avatars
                    SizedBox(
                      width: 100,
                      height: 56,
                      child: Stack(
                        children: [
                          Positioned(
                            left: 0,
                            child: VibeAvatar(
                              size: VibeAvatarSize.medium,
                              initials: 'ME',
                              borderColor: VibeColors.accentHighlight,
                            ),
                          ),
                          Positioned(
                            left: 36,
                            child: VibeAvatar(
                              size: VibeAvatarSize.medium,
                              imageUrl: widget.matchImageUrl,
                              initials: widget.matchName.isNotEmpty
                                  ? widget.matchName[0]
                                  : '?',
                              borderColor: VibeColors.accentHighlight,
                            ),
                          ),
                        ],
                      ),
                    ),

                    const SizedBox(height: 24),

                    // Music match bar
                    Column(
                      children: [
                        Text(
                          'MUSIC MATCH',
                          style: VibeTextStyles.labelMd.copyWith(
                            color: VibeColors.accentHighlight,
                          ),
                        ),
                        const SizedBox(height: 8),
                        Stack(
                          children: [
                            Container(
                              width: double.infinity,
                              height: 8,
                              color: VibeColors.surfaceLowest.withOpacity(0.2),
                            ),
                            FractionallySizedBox(
                              widthFactor: widget.musicScore / 100,
                              child: Container(
                                height: 8,
                                color: VibeColors.accentHighlight,
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 8),
                        Text(
                          '${widget.musicScore}%',
                          style: VibeTextStyles.statLg.copyWith(
                            color: VibeColors.accentHighlight,
                          ),
                        ),
                      ],
                    ),

                    const SizedBox(height: 40),

                    SizedBox(
                      width: double.infinity,
                      child: VibeButton(
                        label: 'SEND A MESSAGE',
                        onPressed: () {
                          context.pop();
                          context.push('/matches');
                        },
                      ),
                    ),
                    const SizedBox(height: 12),
                    SizedBox(
                      width: double.infinity,
                      child: VibeButtonDark(
                        label: 'KEEP SWIPING',
                        onPressed: () => context.pop(),
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

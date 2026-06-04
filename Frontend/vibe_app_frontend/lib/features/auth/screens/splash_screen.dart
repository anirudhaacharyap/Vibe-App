import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../../app/theme.dart';
import '../../../core/constants/app_constants.dart';
import '../providers/auth_provider.dart';

/// Splash screen — dark background, "VIBE" hero, animated equalizer.
class SplashScreen extends ConsumerStatefulWidget {
  const SplashScreen({super.key});

  @override
  ConsumerState<SplashScreen> createState() => _SplashScreenState();
}

class _SplashScreenState extends ConsumerState<SplashScreen>
    with TickerProviderStateMixin {
  late final List<AnimationController> _barControllers;
  late final List<Animation<double>> _barAnimations;

  @override
  void initState() {
    super.initState();

    // Animated equalizer — 3 bars with staggered timing
    _barControllers = List.generate(3, (index) {
      return AnimationController(
        duration: Duration(milliseconds: 500 + index * 150),
        vsync: this,
      );
    });

    _barAnimations = _barControllers.map((controller) {
      return Tween<double>(
        begin: 8,
        end: 32,
      ).animate(CurvedAnimation(parent: controller, curve: Curves.easeInOut));
    }).toList();

    // Stagger animation starts
    for (int i = 0; i < _barControllers.length; i++) {
      Future.delayed(Duration(milliseconds: i * 200), () {
        if (mounted) _barControllers[i].repeat(reverse: true);
      });
    }

    // Navigate after splash duration
    _navigateAfterDelay();
  }

  Future<void> _navigateAfterDelay() async {
    await Future.delayed(AppConstants.splashDuration);
    if (!mounted) return;

    // Check if user has a stored JWT
    final storage = ref.read(secureStorageProvider);
    final hasToken = await storage.hasToken();

    if (!mounted) return;

    if (hasToken) {
      context.go('/feed');
    } else {
      context.go('/onboarding');
    }
  }

  @override
  void dispose() {
    for (final c in _barControllers) {
      c.dispose();
    }
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: VibeColors.secondary,
      body: SafeArea(
        child: Column(
          children: [
            const Spacer(),

            // Center content
            Center(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  // "VIBE" hero text
                  Text(
                    'VIBE',
                    style: VibeTextStyles.displayLg.copyWith(
                      color: VibeColors.primary,
                    ),
                  ),

                  const SizedBox(height: 8),

                  // Tagline
                  Text(
                    'find your frequency'.toUpperCase(),
                    style: VibeTextStyles.labelMd.copyWith(
                      color: VibeColors.accentHighlight,
                      letterSpacing: 3,
                    ),
                  ),

                  const SizedBox(height: 24),

                  // Animated equalizer
                  Row(
                    mainAxisSize: MainAxisSize.min,
                    crossAxisAlignment: CrossAxisAlignment.end,
                    children: List.generate(3, (index) {
                      return AnimatedBuilder(
                        animation: _barAnimations[index],
                        builder: (context, _) {
                          return Container(
                            width: 4,
                            height: _barAnimations[index].value,
                            margin: const EdgeInsets.symmetric(horizontal: 3),
                            color: VibeColors.accentVibe,
                          );
                        },
                      );
                    }),
                  ),
                ],
              ),
            ),

            const Spacer(),

            // Bottom progress indicator
            SizedBox(
              width: double.infinity,
              child: LinearProgressIndicator(
                backgroundColor: VibeColors.secondary,
                valueColor: const AlwaysStoppedAnimation<Color>(
                  VibeColors.primary,
                ),
                borderRadius: BorderRadius.zero,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

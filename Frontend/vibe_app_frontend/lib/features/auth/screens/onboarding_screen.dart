import 'dart:math';
import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import '../../../app/theme.dart';
import '../../../shared/widgets/vibe_button.dart';

/// Onboarding — 3-slide PageView with geometric illustrations.
class OnboardingScreen extends StatefulWidget {
  const OnboardingScreen({super.key});

  @override
  State<OnboardingScreen> createState() => _OnboardingScreenState();
}

class _OnboardingScreenState extends State<OnboardingScreen> {
  final _pageController = PageController();
  int _currentPage = 0;

  final _slides = const [
    _SlideData(
      title: 'MATCH BY MUSIC',
      body:
          'Connect Spotify and find people who vibe with your taste',
      type: _SlideType.music,
    ),
    _SlideData(
      title: 'PEOPLE AROUND YOU',
      body:
          'Discover people nearby — see who crosses your path',
      type: _SlideType.proximity,
    ),
    _SlideData(
      title: 'EVENT MODE',
      body:
          'When your crew is at a fest or concert, Vibe goes live',
      type: _SlideType.event,
    ),
  ];

  @override
  void dispose() {
    _pageController.dispose();
    super.dispose();
  }

  void _nextPage() {
    if (_currentPage < _slides.length - 1) {
      _pageController.nextPage(
        duration: const Duration(milliseconds: 300),
        curve: Curves.easeOut,
      );
    } else {
      context.go('/auth');
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: VibeColors.background,
      body: SafeArea(
        child: Column(
          children: [
            // Skip button — top right
            Align(
              alignment: Alignment.centerRight,
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: GestureDetector(
                  onTap: () => context.go('/auth'),
                  child: Text(
                    'SKIP',
                    style: VibeTextStyles.bodySm.copyWith(
                      color: VibeColors.outline,
                    ),
                  ),
                ),
              ),
            ),

            // PageView
            Expanded(
              child: PageView.builder(
                controller: _pageController,
                onPageChanged: (index) =>
                    setState(() => _currentPage = index),
                itemCount: _slides.length,
                itemBuilder: (context, index) {
                  return _SlideWidget(data: _slides[index]);
                },
              ),
            ),

            // Dot indicators — SQUARE (0px radius)
            Padding(
              padding: const EdgeInsets.symmetric(vertical: 24),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.center,
                children: List.generate(_slides.length, (index) {
                  return Container(
                    width: 8,
                    height: 8,
                    margin: const EdgeInsets.symmetric(horizontal: 4),
                    decoration: BoxDecoration(
                      color: _currentPage == index
                          ? VibeColors.primary
                          : VibeColors.outlineVariant,
                      borderRadius: BorderRadius.zero,
                    ),
                  );
                }),
              ),
            ),

            // Next / Get Started button
            Padding(
              padding: const EdgeInsets.fromLTRB(24, 0, 24, 32),
              child: SizedBox(
                width: double.infinity,
                child: VibeButton(
                  label: _currentPage == _slides.length - 1
                      ? 'GET STARTED'
                      : 'NEXT',
                  onPressed: _nextPage,
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

// ─── Slide Data ──────────────────────────────────────────
enum _SlideType { music, proximity, event }

class _SlideData {
  final String title;
  final String body;
  final _SlideType type;

  const _SlideData({
    required this.title,
    required this.body,
    required this.type,
  });
}

// ─── Slide Widget ────────────────────────────────────────
class _SlideWidget extends StatelessWidget {
  final _SlideData data;

  const _SlideWidget({required this.data});

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 24),
      child: Column(
        children: [
          // Illustration area — top 55%
          Expanded(
            flex: 55,
            child: Center(
              child: _buildIllustration(),
            ),
          ),

          // Text area — bottom 45%
          Expanded(
            flex: 45,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  data.title,
                  style: VibeTextStyles.headlineLg,
                ),
                const SizedBox(height: 16),
                Text(
                  data.body,
                  style: VibeTextStyles.bodyLg.copyWith(
                    color: VibeColors.outline,
                  ),
                  textAlign: TextAlign.left,
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildIllustration() {
    switch (data.type) {
      case _SlideType.music:
        return _MusicIllustration();
      case _SlideType.proximity:
        return _ProximityIllustration();
      case _SlideType.event:
        return _EventIllustration();
    }
  }
}

// ─── Geometric Illustrations (Flutter-built) ─────────────

/// Slide 1: Two overlapping rotated squares (record sleeves)
class _MusicIllustration extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: 240,
      height: 240,
      child: Stack(
        alignment: Alignment.center,
        children: [
          // Square 1 — rotated -8deg
          Transform.rotate(
            angle: -8 * pi / 180,
            child: Container(
              width: 160,
              height: 160,
              decoration: BoxDecoration(
                color: VibeColors.primary,
                border: Border.all(color: VibeColors.ink, width: 2),
                borderRadius: BorderRadius.zero,
              ),
            ),
          ),
          // Square 2 — rotated 8deg
          Transform.rotate(
            angle: 8 * pi / 180,
            child: Container(
              width: 160,
              height: 160,
              decoration: BoxDecoration(
                color: VibeColors.accentVibe,
                border: Border.all(color: VibeColors.ink, width: 2),
                borderRadius: BorderRadius.zero,
              ),
            ),
          ),
          // Highlight in overlap zone
          Container(
            width: 40,
            height: 40,
            decoration: BoxDecoration(
              color: VibeColors.accentHighlight,
              borderRadius: BorderRadius.zero,
            ),
          ),
        ],
      ),
    );
  }
}

/// Slide 2: Concentric squares radiating from center
class _ProximityIllustration extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: 240,
      height: 240,
      child: Stack(
        alignment: Alignment.center,
        children: [
          // Outermost — 20% opacity
          Container(
            width: 200,
            height: 200,
            decoration: BoxDecoration(
              color: VibeColors.primary.withOpacity(0.2),
              border: Border.all(
                color: VibeColors.primary.withOpacity(0.3),
                width: 2,
              ),
              borderRadius: BorderRadius.zero,
            ),
          ),
          // Middle — 40% opacity
          Container(
            width: 140,
            height: 140,
            decoration: BoxDecoration(
              color: VibeColors.primary.withOpacity(0.4),
              border: Border.all(
                color: VibeColors.primary.withOpacity(0.5),
                width: 2,
              ),
              borderRadius: BorderRadius.zero,
            ),
          ),
          // Inner — 80% opacity
          Container(
            width: 80,
            height: 80,
            decoration: BoxDecoration(
              color: VibeColors.primary.withOpacity(0.8),
              border: Border.all(color: VibeColors.ink, width: 2),
              borderRadius: BorderRadius.zero,
            ),
          ),
          // Center dot
          Container(
            width: 16,
            height: 16,
            color: VibeColors.ink,
          ),
        ],
      ),
    );
  }
}

/// Slide 3: Asymmetric blocks (festival poster layout)
class _EventIllustration extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: 240,
      height: 240,
      child: Stack(
        children: [
          // Base block
          Positioned(
            left: 20,
            top: 40,
            child: Container(
              width: 140,
              height: 180,
              decoration: BoxDecoration(
                color: VibeColors.secondary,
                border: Border.all(color: VibeColors.ink, width: 2),
                borderRadius: BorderRadius.zero,
              ),
            ),
          ),
          // Accent block 1
          Positioned(
            left: 100,
            top: 20,
            child: Container(
              width: 100,
              height: 80,
              decoration: BoxDecoration(
                color: VibeColors.accentHighlight,
                border: Border.all(color: VibeColors.ink, width: 2),
                borderRadius: BorderRadius.zero,
              ),
            ),
          ),
          // Accent block 2
          Positioned(
            left: 120,
            top: 120,
            child: Container(
              width: 80,
              height: 100,
              decoration: BoxDecoration(
                color: VibeColors.accentVibe,
                border: Border.all(color: VibeColors.ink, width: 2),
                borderRadius: BorderRadius.zero,
              ),
            ),
          ),
          // Small primary accent
          Positioned(
            left: 40,
            top: 60,
            child: Container(
              width: 40,
              height: 40,
              color: VibeColors.primary,
            ),
          ),
        ],
      ),
    );
  }
}

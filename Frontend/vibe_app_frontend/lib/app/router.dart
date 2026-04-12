import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';


import '../features/auth/screens/splash_screen.dart';
import '../features/auth/screens/onboarding_screen.dart';
import '../features/auth/screens/auth_screen.dart';
import '../features/feed/screens/feed_screen.dart';
import '../features/feed/screens/match_overlay_screen.dart';
import '../features/matches/screens/matches_screen.dart';
import '../features/chat/screens/chat_screen.dart';
import '../features/encounters/screens/crossed_paths_screen.dart';
import '../features/events/screens/event_mode_screen.dart';
import '../features/profile/screens/profile_screen.dart';
import '../features/profile/screens/music_profile_screen.dart';
import '../shared/widgets/bottom_nav_bar.dart';


/// Shell wrapper that adds BottomNavBar to main tabs.
class _ShellScreen extends StatelessWidget {
  final Widget child;
  final int currentIndex;

  const _ShellScreen({
    required this.child,
    required this.currentIndex,
  });

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: child,
      bottomNavigationBar: VibeBottomNavBar(
        currentIndex: currentIndex,
        onTap: (index) {
          switch (index) {
            case 0:
              context.go('/feed');
              break;
            case 1:
              context.go('/matches');
              break;
            case 2:
              context.go('/paths');
              break;
            case 3:
              context.go('/profile');
              break;
          }
        },
      ),
    );
  }
}

/// App router configuration.
final routerProvider = Provider<GoRouter>((ref) {
  return GoRouter(
    initialLocation: '/splash',
    routes: [
      // ─── Unauthenticated routes ───────────────────
      GoRoute(
        path: '/splash',
        builder: (context, state) => const SplashScreen(),
      ),
      GoRoute(
        path: '/onboarding',
        builder: (context, state) => const OnboardingScreen(),
      ),
      GoRoute(
        path: '/auth',
        builder: (context, state) => const AuthScreen(),
      ),

      // ─── Main app shell with bottom nav ───────────
      ShellRoute(
        builder: (context, state, child) {
          // Determine which tab is active
          int index = 0;
          final location = state.uri.path;
          if (location.startsWith('/feed')) {
            index = 0;
          } else if (location.startsWith('/matches')) {
            index = 1;
          } else if (location.startsWith('/paths') ||
              location.startsWith('/events')) {
            index = 2;
          } else if (location.startsWith('/profile')) {
            index = 3;
          }

          return _ShellScreen(
            currentIndex: index,
            child: child,
          );
        },
        routes: [
          GoRoute(
            path: '/feed',
            builder: (context, state) => const FeedScreen(),
          ),
          GoRoute(
            path: '/matches',
            builder: (context, state) => const MatchesScreen(),
          ),
          GoRoute(
            path: '/paths',
            builder: (context, state) => const CrossedPathsScreen(),
          ),
          GoRoute(
            path: '/events',
            builder: (context, state) => const EventModeScreen(),
          ),
          GoRoute(
            path: '/profile',
            builder: (context, state) => const ProfileScreen(),
          ),
        ],
      ),

      // ─── Detail routes (no bottom nav) ────────────
      GoRoute(
        path: '/matches/:matchId/chat',
        builder: (context, state) {
          final matchId = state.pathParameters['matchId']!;
          final matchName =
              state.uri.queryParameters['name'] ?? 'Chat';
          return ChatScreen(
            matchId: matchId,
            matchName: matchName,
          );
        },
      ),
      GoRoute(
        path: '/profile/music',
        builder: (context, state) => const MusicProfileScreen(),
      ),
      GoRoute(
        path: '/match-overlay',
        builder: (context, state) {
          final extras = state.extra as Map<String, dynamic>? ?? {};
          return MatchOverlayScreen(
            matchName: extras['matchName'] ?? '',
            matchImageUrl: extras['matchImageUrl'],
            musicScore: extras['musicScore'] ?? 0,
          );
        },
      ),
    ],
  );
});

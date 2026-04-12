import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:url_launcher/url_launcher.dart';
import 'package:go_router/go_router.dart';
import '../../../app/theme.dart';
import '../../../shared/widgets/vibe_card.dart';
import '../providers/profile_provider.dart';

/// Music profile — Spotify connection + top artists.
class MusicProfileScreen extends ConsumerStatefulWidget {
  const MusicProfileScreen({super.key});

  @override
  ConsumerState<MusicProfileScreen> createState() =>
      _MusicProfileScreenState();
}

class _MusicProfileScreenState extends ConsumerState<MusicProfileScreen> {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      ref.read(profileProvider.notifier).loadMusicProfile();
    });
  }

  @override
  Widget build(BuildContext context) {
    final profileState = ref.watch(profileProvider);

    return Scaffold(
      backgroundColor: VibeColors.background,
      body: SafeArea(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // App bar
            Padding(
              padding: const EdgeInsets.all(16),
              child: Row(
                children: [
                  GestureDetector(
                    onTap: () => context.pop(),
                    child: const Icon(Icons.arrow_back,
                        color: VibeColors.ink),
                  ),
                  const SizedBox(width: 16),
                  Text('MUSIC PROFILE',
                      style: VibeTextStyles.headlineMd),
                ],
              ),
            ),

            Expanded(
              child: profileState.isLoading
                  ? const Center(
                      child: CircularProgressIndicator(
                          color: VibeColors.primary))
                  : SingleChildScrollView(
                      padding:
                          const EdgeInsets.symmetric(horizontal: 16),
                      child: profileState.profile?.spotifyConnected == true
                          ? _buildConnectedView(profileState)
                          : _buildConnectView(),
                    ),
            ),
          ],
        ),
      ),
    );
  }

  /// Spotify NOT connected — show connect card.
  Widget _buildConnectView() {
    return Column(
      children: [
        const SizedBox(height: 32),
        VibeCard(
          onTap: _connectSpotify,
          child: Row(
            children: [
              Container(
                width: 48,
                height: 48,
                decoration: BoxDecoration(
                  color: VibeColors.primary.withOpacity(0.1),
                  borderRadius: BorderRadius.zero,
                ),
                child: const Icon(
                  Icons.music_note,
                  color: VibeColors.primary,
                  size: 32,
                ),
              ),
              const SizedBox(width: 16),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      'CONNECT SPOTIFY',
                      style: VibeTextStyles.headlineSm.copyWith(
                        fontSize: 16,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(
                      'Show the world your taste',
                      style: VibeTextStyles.bodySm,
                    ),
                  ],
                ),
              ),
              const Icon(
                Icons.chevron_right,
                color: VibeColors.outline,
              ),
            ],
          ),
        ),
      ],
    );
  }

  /// Spotify connected — show top artists + genre distribution.
  Widget _buildConnectedView(ProfileState state) {
    final profile = state.profile!;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        // Top artists
        Text(
          'YOUR TOP ARTISTS',
          style: VibeTextStyles.labelMd.copyWith(
            color: VibeColors.primary,
          ),
        ),
        const SizedBox(height: 12),

        SizedBox(
          height: 44,
          child: ListView.separated(
            scrollDirection: Axis.horizontal,
            itemCount: profile.topArtists.length,
            separatorBuilder: (_, __) => const SizedBox(width: 8),
            itemBuilder: (context, index) {
              return Container(
                padding: const EdgeInsets.symmetric(
                    horizontal: 16, vertical: 8),
                decoration: BoxDecoration(
                  color: VibeColors.surfaceLowest,
                  border: Border.all(color: VibeColors.ink, width: 2),
                  borderRadius: BorderRadius.zero,
                  boxShadow: VibeShadows.subtle,
                ),
                child: Text(
                  profile.topArtists[index],
                  style: VibeTextStyles.titleLg.copyWith(fontSize: 14),
                ),
              );
            },
          ),
        ),

        const SizedBox(height: 32),

        // Genre distribution
        if (profile.genreDistribution.isNotEmpty) ...[
          Text(
            'GENRE DISTRIBUTION',
            style: VibeTextStyles.labelMd.copyWith(
              color: VibeColors.primary,
            ),
          ),
          const SizedBox(height: 16),
          _buildGenreEqualizer(profile.genreDistribution),
        ],
      ],
    );
  }

  /// Static genre equalizer visualization.
  Widget _buildGenreEqualizer(Map<String, double> genres) {
    final genreColors = [
      VibeColors.primary,
      VibeColors.accentVibe,
      VibeColors.accentHighlight,
      VibeColors.primary,
      VibeColors.accentVibe,
    ];

    final entries = genres.entries.take(5).toList();

    return SizedBox(
      height: 120,
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.end,
        children: List.generate(entries.length, (index) {
          final entry = entries[index];
          final height = 20 + (entry.value * 80);

          return Expanded(
            child: Column(
              mainAxisAlignment: MainAxisAlignment.end,
              children: [
                Container(
                  height: height,
                  margin: const EdgeInsets.symmetric(horizontal: 4),
                  color: genreColors[index % genreColors.length],
                ),
                const SizedBox(height: 4),
                Text(
                  entry.key.toUpperCase(),
                  style: VibeTextStyles.labelSm.copyWith(fontSize: 8),
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                ),
              ],
            ),
          );
        }),
      ),
    );
  }

  Future<void> _connectSpotify() async {
    final url = await ref
        .read(profileProvider.notifier)
        .getSpotifyAuthUrl();
    if (url != null) {
      final uri = Uri.parse(url);
      if (await canLaunchUrl(uri)) {
        await launchUrl(uri, mode: LaunchMode.externalApplication);
      }
    }
  }
}

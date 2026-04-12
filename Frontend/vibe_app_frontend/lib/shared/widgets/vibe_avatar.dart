import 'package:flutter/material.dart';
import 'package:cached_network_image/cached_network_image.dart';
import '../../app/theme.dart';

/// Square avatar — neo-brutalist style (0px border radius).
///
/// Sizes: small (40px), medium (52px), large (96px)
/// Falls back to initials on Space Grotesk Bold.
enum VibeAvatarSize { small, medium, large }

class VibeAvatar extends StatelessWidget {
  final String? imageUrl;
  final String? initials;
  final VibeAvatarSize size;
  final Color? borderColor;

  const VibeAvatar({
    super.key,
    this.imageUrl,
    this.initials,
    this.size = VibeAvatarSize.medium,
    this.borderColor,
  });

  double get _dimension {
    switch (size) {
      case VibeAvatarSize.small:
        return 40;
      case VibeAvatarSize.medium:
        return 52;
      case VibeAvatarSize.large:
        return 96;
    }
  }

  double get _borderWidth {
    switch (size) {
      case VibeAvatarSize.small:
      case VibeAvatarSize.medium:
        return 2;
      case VibeAvatarSize.large:
        return 3;
    }
  }

  double get _fontSize {
    switch (size) {
      case VibeAvatarSize.small:
        return 14;
      case VibeAvatarSize.medium:
        return 18;
      case VibeAvatarSize.large:
        return 32;
    }
  }

  @override
  Widget build(BuildContext context) {
    return Container(
      width: _dimension,
      height: _dimension,
      decoration: BoxDecoration(
        color: VibeColors.surfaceContainer,
        border: Border.all(
          color: borderColor ?? VibeColors.ink,
          width: _borderWidth,
        ),
        borderRadius: BorderRadius.zero,
        boxShadow: size == VibeAvatarSize.large ? VibeShadows.card : null,
      ),
      clipBehavior: Clip.antiAlias,
      child: _buildContent(),
    );
  }

  Widget _buildContent() {
    if (imageUrl != null && imageUrl!.isNotEmpty) {
      return CachedNetworkImage(
        imageUrl: imageUrl!,
        fit: BoxFit.cover,
        width: _dimension,
        height: _dimension,
        placeholder: (_, __) => _buildInitials(),
        errorWidget: (_, __, ___) => _buildInitials(),
      );
    }
    return _buildInitials();
  }

  Widget _buildInitials() {
    final text = initials ?? '?';
    return Container(
      color: VibeColors.surfaceContainer,
      child: Center(
        child: Text(
          text.toUpperCase(),
          style: VibeTextStyles.headlineSm.copyWith(
            fontSize: _fontSize,
            color: VibeColors.ink,
          ),
        ),
      ),
    );
  }
}

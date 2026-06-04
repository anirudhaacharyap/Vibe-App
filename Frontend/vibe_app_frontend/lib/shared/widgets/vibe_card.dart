import 'package:flutter/material.dart';
import '../../app/theme.dart';

/// Base card component — feels like a record sleeve.
///
/// Square, 2px ink border, 4px hard shadow, tap scale animation.
class VibeCard extends StatefulWidget {
  final Widget child;
  final EdgeInsetsGeometry padding;
  final VoidCallback? onTap;
  final Color? backgroundColor;
  final List<BoxShadow>? shadow;
  final Border? border;

  const VibeCard({
    super.key,
    required this.child,
    this.padding = const EdgeInsets.all(16),
    this.onTap,
    this.backgroundColor,
    this.shadow,
    this.border,
  });

  @override
  State<VibeCard> createState() => _VibeCardState();
}

class _VibeCardState extends State<VibeCard> {
  bool _isPressed = false;

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTapDown: widget.onTap != null
          ? (_) => setState(() => _isPressed = true)
          : null,
      onTapUp: widget.onTap != null
          ? (_) {
              setState(() => _isPressed = false);
              widget.onTap?.call();
            }
          : null,
      onTapCancel: widget.onTap != null
          ? () => setState(() => _isPressed = false)
          : null,
      child: AnimatedScale(
        scale: _isPressed ? 0.98 : 1.0,
        duration: const Duration(milliseconds: 100),
        child: Container(
          padding: widget.padding,
          decoration: BoxDecoration(
            color: widget.backgroundColor ?? VibeColors.surfaceLowest,
            border: widget.border ?? VibeBorders.standard,
            borderRadius: BorderRadius.zero,
            boxShadow: widget.shadow ?? VibeShadows.card,
          ),
          child: widget.child,
        ),
      ),
    );
  }
}

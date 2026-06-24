import 'package:flutter/material.dart';
import '../../app/theme.dart';

/// Neo-brutalist button with physical press animation.
///
/// Variants: [VibeButtonVariant.primary], [VibeButtonVariant.secondary],
/// [VibeButtonVariant.ghost], [VibeButtonVariant.danger]
///
/// Press interaction: button shifts +2px down-right, shadow shrinks.
enum VibeButtonVariant { primary, secondary, ghost, danger }

class VibeButton extends StatefulWidget {
  final String label;
  final VoidCallback? onPressed;
  final VibeButtonVariant variant;
  final bool isLoading;
  final double? width;
  final double height;
  final IconData? icon;

  const VibeButton({
    super.key,
    required this.label,
    this.onPressed,
    this.variant = VibeButtonVariant.primary,
    this.isLoading = false,
    this.width,
    this.height = 56,
    this.icon,
  });

  @override
  State<VibeButton> createState() => _VibeButtonState();
}

class _VibeButtonState extends State<VibeButton> {
  bool _isPressed = false;

  Color get _backgroundColor {
    switch (widget.variant) {
      case VibeButtonVariant.primary:
        return VibeColors.primary;
      case VibeButtonVariant.secondary:
        return VibeColors.surfaceLowest;
      case VibeButtonVariant.ghost:
        return Colors.transparent;
      case VibeButtonVariant.danger:
        return VibeColors.error;
    }
  }

  Color get _textColor {
    switch (widget.variant) {
      case VibeButtonVariant.primary:
      case VibeButtonVariant.secondary:
        return VibeColors.ink;
      case VibeButtonVariant.ghost:
        return VibeColors.ink;
      case VibeButtonVariant.danger:
        return Colors.white;
    }
  }

  double get _borderWidth {
    switch (widget.variant) {
      case VibeButtonVariant.ghost:
        return 2;
      default:
        return 2;
    }
  }

  List<BoxShadow>? get _shadow {
    if (widget.variant == VibeButtonVariant.ghost) return null;
    return _isPressed ? VibeShadows.pressed : VibeShadows.card;
  }

  double get _translateX => _isPressed ? 2 : 0;
  double get _translateY => _isPressed ? 2 : 0;

  @override
  Widget build(BuildContext context) {
    final bool isDisabled = widget.onPressed == null || widget.isLoading;

    return Semantics(
      button: true,
      label: widget.label,
      enabled: !isDisabled,
      child: GestureDetector(
        onTapDown: isDisabled ? null : (_) => setState(() => _isPressed = true),
        onTapUp: isDisabled
            ? null
            : (_) {
                setState(() => _isPressed = false);
                widget.onPressed?.call();
              },
        onTapCancel: isDisabled
            ? null
            : () => setState(() => _isPressed = false),
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 80),
          curve: Curves.easeOut,
          transform: Matrix4.translationValues(_translateX, _translateY, 0),
          width: widget.width,
          height: widget.height,
          decoration: BoxDecoration(
            color: isDisabled
                ? _backgroundColor.withOpacity(0.5)
                : _backgroundColor,
            border: Border.all(color: VibeColors.ink, width: _borderWidth),
            borderRadius: BorderRadius.zero,
            boxShadow: isDisabled ? null : _shadow,
          ),
          child: Center(
            child: widget.isLoading
                ? SizedBox(
                    width: 24,
                    height: 24,
                    child: CircularProgressIndicator(
                      strokeWidth: 3,
                      color: _textColor,
                    ),
                  )
                : Row(
                    mainAxisAlignment: MainAxisAlignment.center,
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      if (widget.icon != null) ...[
                        Icon(widget.icon, color: _textColor, size: 20),
                        const SizedBox(width: 8),
                      ],
                      Text(
                        widget.label,
                        style: VibeTextStyles.headlineSm.copyWith(
                          color: _textColor,
                          fontSize: 16,
                        ),
                      ),
                    ],
                  ),
          ),
        ),
      ),
    );
  }
}

/// Ghost button variant that works on dark backgrounds
class VibeButtonDark extends StatefulWidget {
  final String label;
  final VoidCallback? onPressed;
  final double height;

  const VibeButtonDark({
    super.key,
    required this.label,
    this.onPressed,
    this.height = 56,
  });

  @override
  State<VibeButtonDark> createState() => _VibeButtonDarkState();
}

class _VibeButtonDarkState extends State<VibeButtonDark> {
  bool _isPressed = false;

  @override
  Widget build(BuildContext context) {
    return Semantics(
      button: true,
      label: widget.label,
      child: GestureDetector(
        onTapDown: (_) => setState(() => _isPressed = true),
        onTapUp: (_) {
          setState(() => _isPressed = false);
          widget.onPressed?.call();
        },
        onTapCancel: () => setState(() => _isPressed = false),
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 80),
          curve: Curves.easeOut,
          transform: Matrix4.translationValues(
            _isPressed ? 2 : 0,
            _isPressed ? 2 : 0,
            0,
          ),
          height: widget.height,
          decoration: BoxDecoration(
            color: Colors.transparent,
            border: Border.all(color: Colors.white, width: 2),
            borderRadius: BorderRadius.zero,
          ),
          child: Center(
            child: Text(
              widget.label,
              style: VibeTextStyles.headlineSm.copyWith(
                color: Colors.white,
                fontSize: 16,
              ),
            ),
          ),
        ),
      ),
    );
  }
}

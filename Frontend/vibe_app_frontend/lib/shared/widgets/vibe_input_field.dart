import 'package:flutter/material.dart';
import '../../app/theme.dart';

/// Neo-brutalist input field.
///
/// - Space Mono Bold ALL CAPS label above field
/// - 2px ink border, focus shadow via Container decoration
/// - Error state with red border + message
class VibeInputField extends StatefulWidget {
  final String? label;
  final String? hint;
  final TextEditingController? controller;
  final bool isPassword;
  final String? errorText;
  final TextInputType? keyboardType;
  final ValueChanged<String>? onChanged;
  final int maxLines;
  final bool enabled;

  const VibeInputField({
    super.key,
    this.label,
    this.hint,
    this.controller,
    this.isPassword = false,
    this.errorText,
    this.keyboardType,
    this.onChanged,
    this.maxLines = 1,
    this.enabled = true,
  });

  @override
  State<VibeInputField> createState() => _VibeInputFieldState();
}

class _VibeInputFieldState extends State<VibeInputField> {
  late FocusNode _focusNode;
  bool _isFocused = false;
  bool _obscureText = true;

  @override
  void initState() {
    super.initState();
    _focusNode = FocusNode()
      ..addListener(() {
        setState(() => _isFocused = _focusNode.hasFocus);
      });
  }

  @override
  void dispose() {
    _focusNode.dispose();
    super.dispose();
  }

  bool get _hasError => widget.errorText != null && widget.errorText!.isNotEmpty;

  List<BoxShadow>? get _shadow {
    if (_hasError) {
      return const [
        BoxShadow(
          color: VibeColors.errorBright,
          offset: Offset(2, 2),
          blurRadius: 0,
        ),
      ];
    }
    if (_isFocused) return VibeShadows.inputFocus;
    return null;
  }

  Color get _borderColor {
    if (_hasError) return VibeColors.errorBright;
    if (_isFocused) return VibeColors.primary;
    return VibeColors.ink;
  }

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      mainAxisSize: MainAxisSize.min,
      children: [
        // Label — Space Mono Bold ALL CAPS
        if (widget.label != null) ...[
          Text(
            widget.label!.toUpperCase(),
            style: VibeTextStyles.labelMd,
          ),
          const SizedBox(height: 8),
        ],

        // Input container with shadow
        AnimatedContainer(
          duration: const Duration(milliseconds: 120),
          decoration: BoxDecoration(
            color: VibeColors.surfaceLowest,
            border: Border.all(color: _borderColor, width: 2),
            borderRadius: BorderRadius.zero,
            boxShadow: _shadow,
          ),
          child: TextField(
            controller: widget.controller,
            focusNode: _focusNode,
            obscureText: widget.isPassword && _obscureText,
            keyboardType: widget.keyboardType,
            onChanged: widget.onChanged,
            maxLines: widget.isPassword ? 1 : widget.maxLines,
            enabled: widget.enabled,
            style: VibeTextStyles.bodyMd,
            decoration: InputDecoration(
              hintText: widget.hint?.toUpperCase(),
              hintStyle: VibeTextStyles.bodySm.copyWith(
                color: VibeColors.outline.withOpacity(0.5),
              ),
              contentPadding: const EdgeInsets.symmetric(
                horizontal: 16,
                vertical: 14,
              ),
              border: InputBorder.none,
              enabledBorder: InputBorder.none,
              focusedBorder: InputBorder.none,
              errorBorder: InputBorder.none,
              suffixIcon: widget.isPassword
                  ? Semantics(
                      button: true,
                      label: _obscureText ? 'Show password' : 'Hide password',
                      child: GestureDetector(
                        onTap: () =>
                            setState(() => _obscureText = !_obscureText),
                        child: Icon(
                          _obscureText
                              ? Icons.visibility_off
                              : Icons.visibility,
                          color: VibeColors.outline,
                          size: 20,
                        ),
                      ),
                    )
                  : null,
            ),
          ),
        ),

        // Error text
        if (_hasError) ...[
          const SizedBox(height: 6),
          Text(
            widget.errorText!,
            style: VibeTextStyles.bodySm.copyWith(
              color: VibeColors.errorBright,
              fontSize: 12,
            ),
          ),
        ],
      ],
    );
  }
}

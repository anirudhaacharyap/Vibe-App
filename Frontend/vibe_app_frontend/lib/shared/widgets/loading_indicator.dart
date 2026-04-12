import 'package:flutter/material.dart';
import '../../app/theme.dart';

/// Neo-brutalist loading indicator — animated equalizer bars.
class VibeLoadingIndicator extends StatefulWidget {
  final double height;
  final Color? color;

  const VibeLoadingIndicator({
    super.key,
    this.height = 40,
    this.color,
  });

  @override
  State<VibeLoadingIndicator> createState() => _VibeLoadingIndicatorState();
}

class _VibeLoadingIndicatorState extends State<VibeLoadingIndicator>
    with TickerProviderStateMixin {
  late final List<AnimationController> _controllers;
  late final List<Animation<double>> _animations;

  @override
  void initState() {
    super.initState();
    _controllers = List.generate(3, (index) {
      return AnimationController(
        duration: Duration(milliseconds: 400 + index * 100),
        vsync: this,
      );
    });

    _animations = _controllers.map((controller) {
      return Tween<double>(begin: 0.3, end: 1.0).animate(
        CurvedAnimation(parent: controller, curve: Curves.easeInOut),
      );
    }).toList();

    // Stagger start times
    for (int i = 0; i < _controllers.length; i++) {
      Future.delayed(Duration(milliseconds: i * 200), () {
        if (mounted) _controllers[i].repeat(reverse: true);
      });
    }
  }

  @override
  void dispose() {
    for (final c in _controllers) {
      c.dispose();
    }
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final color = widget.color ?? VibeColors.primary;

    return Row(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.end,
      children: List.generate(3, (index) {
        return AnimatedBuilder(
          animation: _animations[index],
          builder: (context, _) {
            return Container(
              width: 4,
              height: widget.height * _animations[index].value,
              margin: const EdgeInsets.symmetric(horizontal: 2),
              decoration: BoxDecoration(
                color: color,
                borderRadius: BorderRadius.zero,
              ),
            );
          },
        );
      }),
    );
  }
}

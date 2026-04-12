import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

// =============================================================
// Sonic Neo-Brutalism Design System
// =============================================================
// Ported from Stitch DESIGN.md — "The Analog Disruptor"
//
// RULES:
//   0px border radius EVERYWHERE — no exceptions
//   Hard offset shadows only — blurRadius: 0 always
//   No 1px gray lines — 2-3px solid #1A1A2E only
//   Left-align body text — never center long text blocks
// =============================================================

// -----------------------------------------------------------
// COLORS
// -----------------------------------------------------------
class VibeColors {
  VibeColors._(); // non-instantiable

  /// High-energy actions — CTAs that "pop" against navy
  static const primary = Color(0xFFFF6B35);

  /// "Ink" — borders, hard shadows, primary text
  static const secondary = Color(0xFF1A1A2E);

  /// "Highlight" — discovery features, live indicators
  static const accentHighlight = Color(0xFFE8FF58);

  /// "Vibe" — social features, mood tags
  static const accentVibe = Color(0xFFC77DFF);

  /// Warm paper-like background
  static const background = Color(0xFFFEF9F1);

  /// Pure white — card surface
  static const surfaceLowest = Color(0xFFFFFFFF);

  /// Warm off-white — container surface
  static const surfaceContainer = Color(0xFFF2EDE5);

  static const error = Color(0xFFBA1A1A);
  static const errorContainer = Color(0xFFFFDAD6);

  /// Stitch component lib uses #FF3B30 for input errors
  static const errorBright = Color(0xFFFF3B30);

  static const outline = Color(0xFF8D7168);
  static const outlineVariant = Color(0xFFE1BFB5);
  static const surfaceVariant = Color(0xFFE7E2DA);

  /// Alias for secondary — used semantically for borders/text
  static const ink = Color(0xFF1A1A2E);
}

// -----------------------------------------------------------
// SHADOWS — Hard Offset, NEVER blurred
// -----------------------------------------------------------
class VibeShadows {
  VibeShadows._();

  /// 6px — high-impact (main feed card, hero elements)
  static List<BoxShadow> primary = const [
    BoxShadow(
      color: VibeColors.ink,
      offset: Offset(6, 6),
      blurRadius: 0,
    ),
  ];

  /// 4px — standard (buttons, cards)
  static List<BoxShadow> card = const [
    BoxShadow(
      color: VibeColors.ink,
      offset: Offset(4, 4),
      blurRadius: 0,
    ),
  ];

  /// 3px — subtle (chips, small elements)
  static List<BoxShadow> subtle = const [
    BoxShadow(
      color: VibeColors.ink,
      offset: Offset(3, 3),
      blurRadius: 0,
    ),
  ];

  /// 2px — pressed state / input focus / message bubbles
  static List<BoxShadow> pressed = const [
    BoxShadow(
      color: VibeColors.ink,
      offset: Offset(2, 2),
      blurRadius: 0,
    ),
  ];

  /// Focus shadow in primary color for inputs
  static List<BoxShadow> inputFocus = const [
    BoxShadow(
      color: VibeColors.primary,
      offset: Offset(2, 2),
      blurRadius: 0,
    ),
  ];
}

// -----------------------------------------------------------
// TYPOGRAPHY — Triple-threat font system
// -----------------------------------------------------------
class VibeTextStyles {
  VibeTextStyles._();

  // ─── Space Grotesk — "The Loud Voice" ───
  // Display + Headlines — architectural, heavy

  static TextStyle displayLg = GoogleFonts.spaceGrotesk(
    fontSize: 56,
    fontWeight: FontWeight.w700,
    letterSpacing: -0.02 * 56,
    color: VibeColors.ink,
    height: 1.1,
  );

  static TextStyle headlineLg = GoogleFonts.spaceGrotesk(
    fontSize: 32,
    fontWeight: FontWeight.w700,
    letterSpacing: -0.02 * 32,
    color: VibeColors.ink,
    height: 1.2,
  );

  static TextStyle headlineMd = GoogleFonts.spaceGrotesk(
    fontSize: 28,
    fontWeight: FontWeight.w700,
    letterSpacing: -0.02 * 28,
    color: VibeColors.ink,
  );

  static TextStyle headlineSm = GoogleFonts.spaceGrotesk(
    fontSize: 20,
    fontWeight: FontWeight.w700,
    letterSpacing: -0.02 * 20,
    color: VibeColors.ink,
  );

  static TextStyle titleLg = GoogleFonts.spaceGrotesk(
    fontSize: 18,
    fontWeight: FontWeight.w600,
    color: VibeColors.ink,
  );

  // ─── Inter — "The Utility Voice" ───
  // Body text — legibility for feeds and bios

  static TextStyle bodyLg = GoogleFonts.inter(
    fontSize: 16,
    fontWeight: FontWeight.w400,
    color: VibeColors.ink,
    height: 1.6,
  );

  static TextStyle bodyMd = GoogleFonts.inter(
    fontSize: 15,
    fontWeight: FontWeight.w400,
    color: VibeColors.ink,
    height: 1.5,
  );

  static TextStyle bodySm = GoogleFonts.inter(
    fontSize: 14,
    fontWeight: FontWeight.w400,
    color: VibeColors.outline,
    height: 1.5,
  );

  static TextStyle bodyMedium = GoogleFonts.inter(
    fontSize: 15,
    fontWeight: FontWeight.w500,
    color: VibeColors.ink,
  );

  // ─── Space Mono — "The Technical Voice" ───
  // Stats, labels, timestamps — data-driven aesthetic

  static TextStyle labelMd = GoogleFonts.spaceMono(
    fontSize: 12,
    fontWeight: FontWeight.w700,
    letterSpacing: 0.08,
    color: VibeColors.ink,
  );

  static TextStyle labelSm = GoogleFonts.spaceMono(
    fontSize: 10,
    fontWeight: FontWeight.w700,
    letterSpacing: 0.08,
    color: VibeColors.outline,
  );

  static TextStyle statLg = GoogleFonts.spaceMono(
    fontSize: 24,
    fontWeight: FontWeight.w700,
    color: VibeColors.ink,
  );

  static TextStyle statMd = GoogleFonts.spaceMono(
    fontSize: 14,
    fontWeight: FontWeight.w700,
    color: VibeColors.primary,
  );
}

// -----------------------------------------------------------
// BORDERS — constants for consistency
// -----------------------------------------------------------
class VibeBorders {
  VibeBorders._();

  static const double thin = 2.0;
  static const double thick = 3.0;

  static Border standard = Border.all(
    color: VibeColors.ink,
    width: thin,
  );

  static Border heavy = Border.all(
    color: VibeColors.ink,
    width: thick,
  );
}

// -----------------------------------------------------------
// THEME DATA
// -----------------------------------------------------------
ThemeData vibeTheme() {
  return ThemeData(
    useMaterial3: true,
    scaffoldBackgroundColor: VibeColors.background,
    colorScheme: const ColorScheme(
      brightness: Brightness.light,
      primary: VibeColors.primary,
      onPrimary: VibeColors.ink,
      secondary: VibeColors.accentVibe,
      onSecondary: VibeColors.ink,
      error: VibeColors.error,
      onError: Colors.white,
      surface: VibeColors.surfaceLowest,
      onSurface: VibeColors.ink,
    ),
    textTheme: GoogleFonts.interTextTheme(),
    appBarTheme: AppBarTheme(
      backgroundColor: VibeColors.background,
      elevation: 0,
      scrolledUnderElevation: 0,
      centerTitle: false,
      titleTextStyle: VibeTextStyles.headlineMd,
      iconTheme: const IconThemeData(color: VibeColors.ink),
      toolbarHeight: 56,
    ),
    inputDecorationTheme: const InputDecorationTheme(
      filled: true,
      fillColor: VibeColors.surfaceLowest,
      contentPadding: EdgeInsets.symmetric(horizontal: 16, vertical: 14),
      border: OutlineInputBorder(
        borderRadius: BorderRadius.zero,
        borderSide: BorderSide(color: VibeColors.ink, width: 2),
      ),
      enabledBorder: OutlineInputBorder(
        borderRadius: BorderRadius.zero,
        borderSide: BorderSide(color: VibeColors.ink, width: 2),
      ),
      focusedBorder: OutlineInputBorder(
        borderRadius: BorderRadius.zero,
        borderSide: BorderSide(color: VibeColors.primary, width: 2),
      ),
      errorBorder: OutlineInputBorder(
        borderRadius: BorderRadius.zero,
        borderSide: BorderSide(color: VibeColors.errorBright, width: 2),
      ),
      focusedErrorBorder: OutlineInputBorder(
        borderRadius: BorderRadius.zero,
        borderSide: BorderSide(color: VibeColors.errorBright, width: 2),
      ),
    ),
    cardTheme: const CardThemeData(
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.zero,
      ),
      elevation: 0,
    ),
    chipTheme: const ChipThemeData(
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.zero,
      ),
    ),
    dialogTheme: const DialogThemeData(
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.zero,
      ),
    ),
    bottomSheetTheme: const BottomSheetThemeData(
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.zero,
      ),
    ),
    snackBarTheme: const SnackBarThemeData(
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.zero,
      ),
    ),
  );
}

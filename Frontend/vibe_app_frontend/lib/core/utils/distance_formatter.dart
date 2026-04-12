/// Distance formatting — km or m.
class DistanceFormatter {
  DistanceFormatter._();

  /// Formats distance in meters to a human-readable string.
  /// e.g., 2300 → "2.3 KM", 150 → "150 M"
  static String format(double meters) {
    if (meters >= 1000) {
      final km = meters / 1000;
      return '${km.toStringAsFixed(1)} KM';
    }
    return '${meters.round()} M';
  }

  /// Formats distance from km value.
  static String formatKm(double km) {
    if (km < 1) {
      return '${(km * 1000).round()} M';
    }
    return '${km.toStringAsFixed(1)} KM';
  }
}

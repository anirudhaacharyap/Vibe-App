import 'package:intl/intl.dart';

/// Relative time formatting for timestamps.
class DateFormatter {
  DateFormatter._();

  /// Returns "Just now", "5m ago", "2h ago", "Yesterday", or date string.
  static String relativeTime(DateTime dateTime) {
    final now = DateTime.now();
    final diff = now.difference(dateTime);

    if (diff.inSeconds < 60) return 'Just now';
    if (diff.inMinutes < 60) return '${diff.inMinutes}m ago';
    if (diff.inHours < 24) return '${diff.inHours}h ago';
    if (diff.inDays == 1) return 'Yesterday';
    if (diff.inDays < 7) return '${diff.inDays}d ago';

    return DateFormat('MMM d').format(dateTime);
  }

  /// "3:45 PM" format for chat timestamps.
  static String time(DateTime dateTime) {
    return DateFormat('h:mm a').format(dateTime);
  }

  /// "Mon, Apr 12" for chat date separators.
  static String chatDate(DateTime dateTime) {
    final now = DateTime.now();
    final diff = now.difference(dateTime);

    if (diff.inDays == 0) return 'Today';
    if (diff.inDays == 1) return 'Yesterday';
    return DateFormat('EEE, MMM d').format(dateTime);
  }

  /// "3H 12M" countdown format.
  static String countdown(Duration duration) {
    final hours = duration.inHours;
    final minutes = duration.inMinutes.remainder(60);
    if (hours > 0) return '${hours}H ${minutes}M';
    return '${minutes}M';
  }
}

import 'package:flutter/foundation.dart';

/// Placeholder Firebase options — regenerate with:
///   flutterfire configure
///
/// This stub allows the app to compile without a real
/// Firebase project. Replace before enabling FCM.
class DefaultFirebaseOptions {
  static const firebaseOptions = null;

  static get currentPlatform {
    // TODO: Run `flutterfire configure` to generate real options
    if (kDebugMode) {
      print(
        '⚠️ Using placeholder Firebase options. '
        'Run `flutterfire configure` to generate real config.',
      );
    }
    throw UnsupportedError(
      'DefaultFirebaseOptions have not been configured for this platform. '
      'Run `flutterfire configure` to generate firebase_options.dart.',
    );
  }
}

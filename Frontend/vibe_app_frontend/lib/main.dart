import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

// Firebase — uncomment when firebase_options.dart is real:
// import 'package:firebase_core/firebase_core.dart';
// import 'package:firebase_messaging/firebase_messaging.dart';
// import 'firebase_options.dart';

import 'app/router.dart';
import 'app/theme.dart';

void main() async {
  WidgetsFlutterBinding.ensureInitialized();

  // Set status bar style for the warm background
  SystemChrome.setSystemUIOverlayStyle(const SystemUiOverlayStyle(
    statusBarColor: Colors.transparent,
    statusBarIconBrightness: Brightness.dark,
  ));

  // ─── Firebase initialization ─────────────────────────
  // TODO: Uncomment after running `flutterfire configure`
  //
  // await Firebase.initializeApp(
  //   options: DefaultFirebaseOptions.currentPlatform,
  // );
  //
  // // FCM token registration
  // final fcmToken = await FirebaseMessaging.instance.getToken();
  // if (fcmToken != null) {
  //   print('📱 FCM Token: $fcmToken');
  //   // Token will be sent to server after auth
  // }
  //
  // // Foreground message handler
  // FirebaseMessaging.onMessage.listen((message) {
  //   final type = message.data['type'];
  //   switch (type) {
  //     case 'MATCH':
  //       // Show match overlay or snackbar
  //       break;
  //     case 'ENCOUNTER_REVEAL':
  //       // Show snackbar + badge on Paths tab
  //       break;
  //     case 'EVENT_MODE':
  //       // Navigate to /events
  //       break;
  //     case 'NEW_MESSAGE':
  //       // Show snackbar with preview
  //       break;
  //   }
  // });
  //
  // // Background + terminated message handler
  // FirebaseMessaging.onMessageOpenedApp.listen((message) {
  //   final navigate = message.data['navigate'];
  //   // Router navigation handled in app
  // });

  runApp(
    const ProviderScope(
      child: VibeApp(),
    ),
  );
}

class VibeApp extends ConsumerWidget {
  const VibeApp({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final router = ref.watch(routerProvider);

    return MaterialApp.router(
      title: 'Vibe',
      debugShowCheckedModeBanner: false,
      theme: vibeTheme(),
      routerConfig: router,
    );
  }
}

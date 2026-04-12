package com.vibeapp.backend.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;

/**
 * FirebaseConfig — Initializes the Firebase Admin SDK at startup.
 *
 * WHAT THIS DOES:
 * 1. Reads the service account JSON key from the classpath
 * 2. Creates OAuth2 credentials (Firebase HTTP v1 API requires OAuth2)
 * 3. Initializes the global FirebaseApp singleton
 *
 * WHY CHECK getApps().isEmpty()?
 * Firebase throws an error if you call initializeApp() twice.
 * During Spring context refresh (e.g., DevTools restart), the
 * bean factory runs again — this guard prevents the crash.
 *
 * WHY ClassPathResource?
 * When running from IntelliJ, the working directory varies.
 * ClassPathResource always resolves relative to src/main/resources/
 * regardless of how you start the app.
 */
@Configuration
public class FirebaseConfig {

    private static final Logger logger = LoggerFactory.getLogger(FirebaseConfig.class);

    @Bean
    public FirebaseApp firebaseApp() {
        try {
            ClassPathResource resource = new ClassPathResource("firebase-service-account.json");
            InputStream serviceAccount = resource.getInputStream();

            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();

            if (FirebaseApp.getApps().isEmpty()) {
                logger.info("Initializing Firebase Admin SDK");
                return FirebaseApp.initializeApp(options);
            }
            return FirebaseApp.getInstance();

        } catch (IOException e) {
            logger.error("Failed to initialize Firebase — is firebase-service-account.json " +
                    "in src/main/resources/? Error: {}", e.getMessage());
            throw new RuntimeException("Failed to initialize Firebase", e);
        }
    }
}

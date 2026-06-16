package com.example.vaultstore.security;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Log;

import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;

import javax.crypto.KeyGenerator;

public class SecurityAnalyzer {
    private static final String TAG = "SecurityAnalyzer";
    private final Context context;

    public SecurityAnalyzer(Context context) {
        this.context = context;
    }

    public List<Risk> analyze() {
        List<Risk> risks = new ArrayList<>();
        checkBackup(risks);
        checkDebuggable(risks);
        checkEmulator(risks);
        checkStrongBox(risks);
        return risks;
    }

    private void checkBackup(List<Risk> risks) {
        try {
            ApplicationInfo info = context.getPackageManager()
                    .getApplicationInfo(context.getPackageName(), 0);
            if ((info.flags & ApplicationInfo.FLAG_ALLOW_BACKUP) != 0) {
                risks.add(new Risk(
                        "Backup activé",
                        "Les données peuvent être extraites via adb backup.",
                        "Ajouter android:allowBackup=\"false\" dans le manifest.",
                        Risk.Level.HIGH));
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, e.getMessage());
        }
    }

    private void checkDebuggable(List<Risk> risks) {
        try {
            ApplicationInfo info = context.getPackageManager()
                    .getApplicationInfo(context.getPackageName(), 0);
            if ((info.flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
                risks.add(new Risk(
                        "App déboggable",
                        "Le débogage permet d'extraire des données sensibles.",
                        "Désactiver debuggable en production dans build.gradle.",
                        Risk.Level.HIGH));
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, e.getMessage());
        }
    }

    private void checkEmulator(List<Risk> risks) {
        boolean isEmu = Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.BRAND.startsWith("generic");

        if (isEmu) {
            risks.add(new Risk(
                    "Émulateur détecté",
                    "L'environnement d'émulation est moins sécurisé.",
                    "Tester sur appareil physique en production.",
                    Risk.Level.LOW));
        }
    }

    private void checkStrongBox(List<Risk> risks) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            risks.add(new Risk(
                    "StrongBox non disponible",
                    "API < 28, pas de module de sécurité matériel.",
                    "Utiliser PBKDF2 comme alternative.",
                    Risk.Level.MEDIUM));
            return;
        }
        try {
            KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                    "sb_test",
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .setIsStrongBoxBacked(true)
                    .build();

            KeyGenerator kg = KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            kg.init(spec);
            kg.generateKey();

            KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
            ks.load(null);
            ks.deleteEntry("sb_test");

        } catch (Exception e) {
            risks.add(new Risk(
                    "StrongBox non disponible",
                    "Cet appareil ne dispose pas de module matériel StrongBox.",
                    "Utiliser PBKDF2 comme alternative.",
                    Risk.Level.MEDIUM));
        }
    }

    // ── Risk ──────────────────────────────────────────────────────────────

    public static class Risk {
        public enum Level { LOW, MEDIUM, HIGH }

        public final String title;
        public final String description;
        public final String recommendation;
        public final Level  level;

        public Risk(String title, String description,
                    String recommendation, Level level) {
            this.title          = title;
            this.description    = description;
            this.recommendation = recommendation;
            this.level          = level;
        }

        public String emoji() {
            switch (level) {
                case HIGH:   return "🔴";
                case MEDIUM: return "🟡";
                default:     return "🟢";
            }
        }
    }
}
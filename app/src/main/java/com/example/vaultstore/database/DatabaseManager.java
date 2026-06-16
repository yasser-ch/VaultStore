package com.example.vaultstore.database;

import android.content.Context;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class DatabaseManager {
    private static final String TAG        = "DatabaseManager";
    private static final String PREFS_NAME = "vault_db_prefs";
    private static final String KEY_PASS   = "db_passphrase";
    private static final int    PASS_LEN   = 32;

    private final Context  context;
    private final Executor executor = Executors.newSingleThreadExecutor();
    private AppDatabase db;

    public DatabaseManager(Context context) {
        this.context = context;
        init();
    }

    private void init() {
        try {
            char[] pass = getOrCreatePassphrase();
            db = AppDatabase.getInstance(context, pass);
            Log.d(TAG, "DB initialisée");
        } catch (Exception e) {
            Log.e(TAG, "Erreur init DB : " + e.getMessage());
        }
    }

    private char[] getOrCreatePassphrase() throws GeneralSecurityException, IOException {
        MasterKey masterKey = new MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();

        EncryptedSharedPreferences prefs = (EncryptedSharedPreferences)
                EncryptedSharedPreferences.create(
                        context, PREFS_NAME, masterKey,
                        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);

        String stored = prefs.getString(KEY_PASS, null);
        if (stored == null) {
            String generated = generatePassphrase(PASS_LEN);
            prefs.edit().putString(KEY_PASS, generated).apply();
            Log.d(TAG, "Nouvelle passphrase générée");
            return generated.toCharArray();
        }
        return stored.toCharArray();
    }

    private String generatePassphrase(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
        SecureRandom rng = new SecureRandom();
        StringBuilder sb  = new StringBuilder(length);
        for (int i = 0; i < length; i++)
            sb.append(chars.charAt(rng.nextInt(chars.length())));
        return sb.toString();
    }

    // ── Users ──────────────────────────────────────────────────────────────

    public void insertUser(User user, Callback<Long> cb) {
        executor.execute(() -> {
            try { cb.onSuccess(db.userDao().insert(user)); }
            catch (Exception e) { cb.onError(e); }
        });
    }

    public void getUserByUsername(String username, Callback<User> cb) {
        executor.execute(() -> {
            try { cb.onSuccess(db.userDao().getByUsername(username)); }
            catch (Exception e) { cb.onError(e); }
        });
    }

    public void getAllUsers(Callback<List<User>> cb) {
        executor.execute(() -> {
            try { cb.onSuccess(db.userDao().getAll()); }
            catch (Exception e) { cb.onError(e); }
        });
    }

    // ── Notes ──────────────────────────────────────────────────────────────

    public void insertNote(Note note, Callback<Long> cb) {
        executor.execute(() -> {
            try { cb.onSuccess(db.noteDao().insert(note)); }
            catch (Exception e) { cb.onError(e); }
        });
    }

    public void getNotesByUser(int userId, Callback<List<Note>> cb) {
        executor.execute(() -> {
            try { cb.onSuccess(db.noteDao().getByUserId(userId)); }
            catch (Exception e) { cb.onError(e); }
        });
    }

    public void getAllNotes(Callback<List<Note>> cb) {
        executor.execute(() -> {
            try { cb.onSuccess(db.noteDao().getAll()); }
            catch (Exception e) { cb.onError(e); }
        });
    }

    // ── Callback ───────────────────────────────────────────────────────────

    public interface Callback<T> {
        void onSuccess(T result);
        void onError(Exception e);
    }
}
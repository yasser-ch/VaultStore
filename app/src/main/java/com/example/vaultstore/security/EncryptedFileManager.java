package com.example.vaultstore.security;

import android.content.Context;
import android.util.Log;

import androidx.security.crypto.EncryptedFile;
import androidx.security.crypto.MasterKey;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;

public class EncryptedFileManager {
    private static final String TAG = "EncryptedFileManager";
    private final Context   context;
    private       MasterKey masterKey;

    public EncryptedFileManager(Context context) {
        this.context = context;
        initKey();
    }

    private void initKey() {
        try {
            masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            Log.d(TAG, "MasterKey initialisée");
        } catch (GeneralSecurityException | IOException e) {
            Log.e(TAG, "Erreur MasterKey : " + e.getMessage());
        }
    }

    public boolean write(String filename, String content) {
        if (masterKey == null) return false;
        try {
            File file = new File(context.getFilesDir(), filename);
            if (file.exists()) file.delete();

            EncryptedFile ef = new EncryptedFile.Builder(
                    context, file, masterKey,
                    EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB)
                    .build();

            try (OutputStream os = ef.openFileOutput()) {
                os.write(content.getBytes(StandardCharsets.UTF_8));
            }
            Log.d(TAG, "Fichier chiffré écrit : " + filename);
            return true;
        } catch (GeneralSecurityException | IOException e) {
            Log.e(TAG, "Erreur écriture : " + e.getMessage());
            return false;
        }
    }

    public String read(String filename) {
        if (masterKey == null) return null;
        try {
            File file = new File(context.getFilesDir(), filename);
            if (!file.exists()) return null;

            EncryptedFile ef = new EncryptedFile.Builder(
                    context, file, masterKey,
                    EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB)
                    .build();

            try (InputStream is = ef.openFileInput();
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[1024];
                int n;
                while ((n = is.read(buf)) != -1) baos.write(buf, 0, n);
                return baos.toString(StandardCharsets.UTF_8.name());
            }
        } catch (GeneralSecurityException | IOException e) {
            Log.e(TAG, "Erreur lecture : " + e.getMessage());
            return null;
        }
    }

    public boolean delete(String filename) {
        File file = new File(context.getFilesDir(), filename);
        return file.delete();
    }

    public String[] list() {
        return context.fileList();
    }
}
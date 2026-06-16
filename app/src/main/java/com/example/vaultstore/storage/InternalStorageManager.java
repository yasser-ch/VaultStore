package com.example.vaultstore.storage;

import android.content.Context;
import android.util.Log;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;

public class InternalStorageManager {
    private static final String TAG = "InternalStorageManager";
    private final Context context;

    public InternalStorageManager(Context context) {
        this.context = context;
    }

    public boolean write(String filename, String content) {
        try (FileOutputStream fos = context.openFileOutput(filename, Context.MODE_PRIVATE)) {
            fos.write(content.getBytes());
            Log.d(TAG, "Écrit : " + filename);
            return true;
        } catch (IOException e) {
            Log.e(TAG, "Erreur écriture : " + e.getMessage());
            return false;
        }
    }

    public String read(String filename) {
        try (FileInputStream fis = context.openFileInput(filename);
             BufferedReader br = new BufferedReader(new InputStreamReader(fis))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append("\n");
            Log.d(TAG, "Lu : " + filename);
            return sb.toString();
        } catch (IOException e) {
            Log.e(TAG, "Erreur lecture : " + e.getMessage());
            return null;
        }
    }

    public boolean delete(String filename) {
        boolean result = context.deleteFile(filename);
        Log.d(TAG, (result ? "Supprimé : " : "Échec suppression : ") + filename);
        return result;
    }

    public String[] list() {
        return context.fileList();
    }
}
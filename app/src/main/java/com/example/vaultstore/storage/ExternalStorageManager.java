package com.example.vaultstore.storage;

import android.content.Context;
import android.os.Environment;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;

public class ExternalStorageManager {
    private static final String TAG = "ExternalStorageManager";
    private final Context context;

    public ExternalStorageManager(Context context) {
        this.context = context;
    }

    public boolean isWritable() {
        return Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState());
    }

    public boolean isReadable() {
        String state = Environment.getExternalStorageState();
        return Environment.MEDIA_MOUNTED.equals(state)
                || Environment.MEDIA_MOUNTED_READ_ONLY.equals(state);
    }

    private File getDir(String type) {
        return context.getExternalFilesDir(type);
    }

    public boolean write(String filename, String content, String type) {
        if (!isWritable()) {
            Log.e(TAG, "Stockage externe non accessible");
            return false;
        }
        File dir = getDir(type);
        if (dir != null && !dir.exists()) dir.mkdirs();
        File file = new File(dir, filename);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(content.getBytes());
            Log.d(TAG, "Écrit : " + file.getAbsolutePath());
            return true;
        } catch (IOException e) {
            Log.e(TAG, "Erreur écriture : " + e.getMessage());
            return false;
        }
    }

    public String read(String filename, String type) {
        if (!isReadable()) return null;
        File file = new File(getDir(type), filename);
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file)))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append("\n");
            return sb.toString();
        } catch (IOException e) {
            Log.e(TAG, "Erreur lecture : " + e.getMessage());
            return null;
        }
    }

    public boolean delete(String filename, String type) {
        File file = new File(getDir(type), filename);
        return file.delete();
    }

    public String[] list(String type) {
        File dir = getDir(type);
        if (dir != null && dir.exists()) return dir.list();
        return new String[0];
    }
}
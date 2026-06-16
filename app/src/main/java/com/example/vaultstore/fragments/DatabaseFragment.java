package com.example.vaultstore.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.vaultstore.R;
import com.example.vaultstore.database.DatabaseManager;
import com.example.vaultstore.database.Note;
import com.example.vaultstore.database.User;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class DatabaseFragment extends Fragment {

    private DatabaseManager db;
    private TextInputEditText etFilename, etContent;
    private TextView tvResult;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_storage, container, false);

        db         = new DatabaseManager(requireContext());
        etFilename = v.findViewById(R.id.etFilename);
        etContent  = v.findViewById(R.id.etContent);
        tvResult   = v.findViewById(R.id.tvResult);

        etFilename.setHint("Nom d'utilisateur");
        etContent.setHint("Contenu de la note");
        etFilename.setText("vault_user");

        TextView tvDesc = v.findViewById(R.id.tvStorageDesc);
        tvDesc.setText("🗃️ Base de données Room + SQLCipher\n\n" +
                "SQLite chiffré AES-256. La passphrase est générée aléatoirement " +
                "et stockée dans EncryptedSharedPreferences. " +
                "Les entités User et Note sont liées par clé étrangère.");

        // Sauver = créer user + note
        v.findViewById(R.id.btnSave).setOnClickListener(x -> insertUserAndNote());
        // Lire = lister toutes les notes
        v.findViewById(R.id.btnLoad).setOnClickListener(x -> loadAllNotes());
        // Supprimer = afficher users
        v.findViewById(R.id.btnDelete).setOnClickListener(x -> loadAllUsers());
        // Lister = stats
        v.findViewById(R.id.btnList).setOnClickListener(x -> showStats());

        return v;
    }

    private String getUsername() {
        return etFilename.getText() != null
                ? etFilename.getText().toString().trim() : "";
    }

    private String getNoteContent() {
        return etContent.getText() != null
                ? etContent.getText().toString().trim() : "";
    }

    private void insertUserAndNote() {
        String username = getUsername();
        String content  = getNoteContent();
        if (username.isEmpty() || content.isEmpty()) {
            Toast.makeText(requireContext(), "Remplir les deux champs", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = new User(username, username + "@vault.com", "hashed_pwd");
        db.insertUser(user, new DatabaseManager.Callback<Long>() {
            @Override public void onSuccess(Long userId) {
                Note note = new Note(userId.intValue(), "Note de " + username, content);
                db.insertNote(note, new DatabaseManager.Callback<Long>() {
                    @Override public void onSuccess(Long noteId) {
                        requireActivity().runOnUiThread(() -> {
                            tvResult.setText("✅ User #" + userId + " créé\n✅ Note #" + noteId + " insérée");
                            etContent.setText("");
                        });
                    }
                    @Override public void onError(Exception e) {
                        requireActivity().runOnUiThread(() ->
                                tvResult.setText("❌ Erreur note : " + e.getMessage()));
                    }
                });
            }
            @Override public void onError(Exception e) {
                requireActivity().runOnUiThread(() ->
                        tvResult.setText("❌ Erreur user : " + e.getMessage()));
            }
        });
    }

    private void loadAllNotes() {
        db.getAllNotes(new DatabaseManager.Callback<List<Note>>() {
            @Override public void onSuccess(List<Note> notes) {
                requireActivity().runOnUiThread(() -> {
                    if (notes.isEmpty()) { tvResult.setText("Aucune note"); return; }
                    StringBuilder sb = new StringBuilder("📋 Notes :\n\n");
                    for (Note n : notes)
                        sb.append("• [").append(n.getId()).append("] ")
                                .append(n.getTitle()).append("\n  ")
                                .append(n.getContent()).append("\n\n");
                    tvResult.setText(sb.toString());
                });
            }
            @Override public void onError(Exception e) {
                requireActivity().runOnUiThread(() ->
                        tvResult.setText("❌ Erreur : " + e.getMessage()));
            }
        });
    }

    private void loadAllUsers() {
        db.getAllUsers(new DatabaseManager.Callback<List<User>>() {
            @Override public void onSuccess(List<User> users) {
                requireActivity().runOnUiThread(() -> {
                    if (users.isEmpty()) { tvResult.setText("Aucun utilisateur"); return; }
                    StringBuilder sb = new StringBuilder("👤 Utilisateurs :\n\n");
                    for (User u : users)
                        sb.append("• [").append(u.getId()).append("] ")
                                .append(u.getUsername()).append("\n");
                    tvResult.setText(sb.toString());
                });
            }
            @Override public void onError(Exception e) {
                requireActivity().runOnUiThread(() ->
                        tvResult.setText("❌ Erreur : " + e.getMessage()));
            }
        });
    }

    private void showStats() {
        db.getAllNotes(new DatabaseManager.Callback<List<Note>>() {
            @Override public void onSuccess(List<Note> notes) {
                db.getAllUsers(new DatabaseManager.Callback<List<User>>() {
                    @Override public void onSuccess(List<User> users) {
                        requireActivity().runOnUiThread(() ->
                                tvResult.setText("📊 Stats DB\n\n" +
                                        "• Utilisateurs : " + users.size() + "\n" +
                                        "• Notes : " + notes.size() + "\n" +
                                        "• Chiffrement : SQLCipher AES-256\n" +
                                        "• Passphrase : EncryptedSharedPreferences"));
                    }
                    @Override public void onError(Exception e) {}
                });
            }
            @Override public void onError(Exception e) {
                requireActivity().runOnUiThread(() ->
                        tvResult.setText("❌ Erreur : " + e.getMessage()));
            }
        });
    }
}
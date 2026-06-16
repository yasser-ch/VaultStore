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
import com.example.vaultstore.storage.InternalStorageManager;
import com.google.android.material.textfield.TextInputEditText;

public class InternalStorageFragment extends Fragment {

    private InternalStorageManager manager;
    private TextInputEditText etFilename, etContent;
    private TextView tvResult;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_storage, container, false);

        manager    = new InternalStorageManager(requireContext());
        etFilename = v.findViewById(R.id.etFilename);
        etContent  = v.findViewById(R.id.etContent);
        tvResult   = v.findViewById(R.id.tvResult);

        etFilename.setText("vault_note.txt");

        TextView tvDesc = v.findViewById(R.id.tvStorageDesc);
        tvDesc.setText("📁 Stockage Interne\n\nFichiers privés dans /data/data/<pkg>/files — " +
                "inaccessibles aux autres apps. Supprimés à la désinstallation. " +
                "MODE_PRIVATE garantit l'exclusivité d'accès.");

        v.findViewById(R.id.btnSave).setOnClickListener(x -> save());
        v.findViewById(R.id.btnLoad).setOnClickListener(x -> load());
        v.findViewById(R.id.btnDelete).setOnClickListener(x -> delete());
        v.findViewById(R.id.btnList).setOnClickListener(x -> list());

        return v;
    }

    private String filename() {
        String f = etFilename.getText() != null
                ? etFilename.getText().toString().trim() : "";
        if (f.isEmpty()) {
            Toast.makeText(requireContext(), "Nom de fichier requis", Toast.LENGTH_SHORT).show();
        }
        return f;
    }

    private void save() {
        String f = filename(); if (f.isEmpty()) return;
        String c = etContent.getText() != null ? etContent.getText().toString() : "";
        if (c.isEmpty()) { Toast.makeText(requireContext(), "Contenu requis", Toast.LENGTH_SHORT).show(); return; }
        boolean ok = manager.write(f, c);
        tvResult.setText(ok ? "✅ Sauvegardé : " + f : "❌ Erreur lors de la sauvegarde");
        if (ok) etContent.setText("");
    }

    private void load() {
        String f = filename(); if (f.isEmpty()) return;
        String content = manager.read(f);
        tvResult.setText(content != null ? content : "❌ Fichier introuvable : " + f);
    }

    private void delete() {
        String f = filename(); if (f.isEmpty()) return;
        boolean ok = manager.delete(f);
        tvResult.setText(ok ? "✅ Supprimé : " + f : "❌ Erreur suppression : " + f);
    }

    private void list() {
        String[] files = manager.list();
        if (files.length == 0) {
            tvResult.setText("Aucun fichier trouvé");
            return;
        }
        StringBuilder sb = new StringBuilder("📋 Fichiers :\n\n");
        for (String f : files) sb.append("• ").append(f).append("\n");
        tvResult.setText(sb.toString());
    }
}
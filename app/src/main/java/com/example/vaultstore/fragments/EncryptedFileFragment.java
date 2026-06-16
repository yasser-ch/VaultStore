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
import com.example.vaultstore.security.EncryptedFileManager;
import com.example.vaultstore.security.SecurityAnalyzer;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class EncryptedFileFragment extends Fragment {

    private EncryptedFileManager manager;
    private TextInputEditText    etFilename, etContent;
    private TextView             tvResult;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_storage, container, false);

        manager    = new EncryptedFileManager(requireContext());
        etFilename = v.findViewById(R.id.etFilename);
        etContent  = v.findViewById(R.id.etContent);
        tvResult   = v.findViewById(R.id.tvResult);

        etFilename.setText("secret.enc");

        TextView tvDesc = v.findViewById(R.id.tvStorageDesc);
        tvDesc.setText("🔐 Fichiers Chiffrés (Jetpack Security)\n\n" +
                "AES256-GCM-HKDF-4KB via EncryptedFile. " +
                "Clé dans Android Keystore. " +
                "Bouton Lister lance l'audit de sécurité SecurityAnalyzer.");

        v.findViewById(R.id.btnSave).setOnClickListener(x -> save());
        v.findViewById(R.id.btnLoad).setOnClickListener(x -> load());
        v.findViewById(R.id.btnDelete).setOnClickListener(x -> delete());
        v.findViewById(R.id.btnList).setOnClickListener(x -> audit());

        return v;
    }

    private String filename() {
        String f = etFilename.getText() != null
                ? etFilename.getText().toString().trim() : "";
        if (f.isEmpty())
            Toast.makeText(requireContext(), "Nom requis", Toast.LENGTH_SHORT).show();
        return f;
    }

    private void save() {
        String f = filename(); if (f.isEmpty()) return;
        String c = etContent.getText() != null ? etContent.getText().toString() : "";
        if (c.isEmpty()) { Toast.makeText(requireContext(), "Contenu requis", Toast.LENGTH_SHORT).show(); return; }
        boolean ok = manager.write(f, c);
        tvResult.setText(ok ? "✅ Fichier chiffré écrit : " + f
                : "❌ Erreur lors du chiffrement");
        if (ok) etContent.setText("");
    }

    private void load() {
        String f = filename(); if (f.isEmpty()) return;
        String content = manager.read(f);
        tvResult.setText(content != null ? "🔓 Déchiffré :\n\n" + content
                : "❌ Fichier introuvable ou erreur déchiffrement");
    }

    private void delete() {
        String f = filename(); if (f.isEmpty()) return;
        boolean ok = manager.delete(f);
        tvResult.setText(ok ? "✅ Supprimé : " + f : "❌ Erreur suppression");
    }

    private void audit() {
        SecurityAnalyzer analyzer = new SecurityAnalyzer(requireContext());
        List<SecurityAnalyzer.Risk> risks = analyzer.analyze();

        StringBuilder sb = new StringBuilder("🔍 Audit de Sécurité\n\n");
        for (SecurityAnalyzer.Risk r : risks) {
            sb.append(r.emoji()).append(" ").append(r.title).append("\n");
            sb.append("   ").append(r.description).append("\n");
            sb.append("   💡 ").append(r.recommendation).append("\n\n");
        }
        if (risks.isEmpty()) sb.append("✅ Aucun risque détecté");
        tvResult.setText(sb.toString());
    }
}
# 🗄️ VaultStore

Application Android de démonstration des modes de stockage sécurisé — développée en Java avec Material Design 3.

<img width="316" height="580" alt="image" src="https://github.com/user-attachments/assets/308cc678-7e79-4f6b-903b-6247a0bfd5bd" />


---

## 📱 Aperçu

| Onglet | Description |
|---|---|
| 📁 Interne | Lecture/écriture dans `/data/data/<pkg>/files` |
| 💾 Externe | Stockage dans `/Android/data/<pkg>/files` sans permission API 29+ |
| 🗃️ Base de données | Room + SQLCipher AES-256 avec passphrase chiffrée |
| 🔐 Fichiers Chiffrés | EncryptedFile Jetpack Security + audit SecurityAnalyzer |

---

## ✨ Fonctionnalités

- **Internal Storage** — `MODE_PRIVATE`, inaccessible aux autres apps, supprimé à la désinstallation
- **External Storage** — répertoire spécifique à l'app, pas de permission requise sur API 29+
- **Room + SQLCipher** — base de données SQLite chiffrée AES-256, passphrase générée aléatoirement et stockée dans `EncryptedSharedPreferences`
- **EncryptedFile** — fichiers chiffrés AES256-GCM-HKDF-4KB via Jetpack Security, clé dans Android Keystore
- **SecurityAnalyzer** — audit runtime : backup, debuggable, émulateur, StrongBox
- **`allowBackup="false"`** — bloque l'extraction via `adb backup`

---

## 🗂️ Structure

```
app/src/main/java/com/example/vaultstore/
├── MainActivity.java                    # TabLayout + ViewPager2
├── StoragePagerAdapter.java             # Adaptateur 4 fragments
├── storage/
│   ├── InternalStorageManager.java      # Stockage interne MODE_PRIVATE
│   └── ExternalStorageManager.java      # Stockage externe API 29+
├── database/
│   ├── User.java                        # Entité Room
│   ├── Note.java                        # Entité Room + clé étrangère
│   ├── UserDao.java                     # DAO utilisateurs
│   ├── NoteDao.java                     # DAO notes
│   ├── AppDatabase.java                 # Room + SQLCipher SupportFactory
│   └── DatabaseManager.java            # Passphrase EncryptedSharedPreferences
├── security/
│   ├── EncryptedFileManager.java        # EncryptedFile Jetpack Security
│   └── SecurityAnalyzer.java           # Audit sécurité runtime
└── fragments/
    ├── InternalStorageFragment.java
    ├── ExternalStorageFragment.java
    ├── DatabaseFragment.java
    └── EncryptedFileFragment.java
```

---

## 🛡️ Mesures de Sécurité

| Risque | Contre-mesure | Implémentation |
|---|---|---|
| Extraction via backup | `allowBackup="false"` | AndroidManifest.xml |
| Accès fichiers par autre app | `MODE_PRIVATE` | `openFileOutput()` |
| Base de données lisible | SQLCipher AES-256 | `SupportFactory` + passphrase |
| Passphrase en clair | Chiffrement passphrase | `EncryptedSharedPreferences` |
| Fichiers sensibles lisibles | Chiffrement fichiers | `EncryptedFile` AES256-GCM |
| Clé exposée | Android Keystore | `MasterKey.KeyScheme.AES256_GCM` |
| App en mode debug | Détection runtime | `SecurityAnalyzer.checkDebuggable()` |

---

## 🔑 Chaîne de Chiffrement

```
Mot de passe → PBKDF2WithHmacSHA256 → Passphrase SQLCipher
                    ↓
            EncryptedSharedPreferences (AES256-SIV / AES256-GCM)
                    ↓
            Android Keystore (MasterKey AES256-GCM)
                    ↓
            EncryptedFile (AES256-GCM-HKDF-4KB)
```

---

## 🛠️ Stack

| Outil | Version |
|---|---|
| Java | 11 |
| Android SDK min | API 24 (Android 7.0) |
| `androidx.room` | 2.5.2 |
| `android-database-sqlcipher` | 4.5.3 |
| `security-crypto` | 1.1.0-alpha06 |
| `tink-android` | 1.8.0 |
| `viewpager2` | 1.0.0 |
| `material` | 1.9.0 |

---

## 🚀 Lancer le projet

```bash
git clone https://github.com/yasser-ch/VaultStore.git
```

Ouvrir dans Android Studio → **Run** sur émulateur ou appareil physique (API 24+).

---

## 📚 Contexte

TP réalisé dans le cadre du cursus **Génie Cyberdéfense & Télécommunications Embarquées** à l'ENSA Marrakech.  
Concepts abordés : Internal/External/Scoped Storage, Room DAO, SQLCipher, Jetpack Security Crypto, Android Keystore, StrongBox, PBKDF2.

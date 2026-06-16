package com.example.vaultstore.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import net.sqlcipher.database.SQLiteDatabase;
import net.sqlcipher.database.SupportFactory;

@Database(entities = {User.class, Note.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DB_NAME = "vault_store.db";
    private static AppDatabase instance;

    public abstract UserDao userDao();
    public abstract NoteDao noteDao();

    public static synchronized AppDatabase getInstance(Context context, char[] passphrase) {
        if (instance == null) {
            byte[] bytes   = SQLiteDatabase.getBytes(passphrase);
            SupportFactory factory = new SupportFactory(bytes);

            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DB_NAME)
                    .openHelperFactory(factory)
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
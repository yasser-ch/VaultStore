package com.example.vaultstore;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.vaultstore.fragments.DatabaseFragment;
import com.example.vaultstore.fragments.EncryptedFileFragment;
import com.example.vaultstore.fragments.ExternalStorageFragment;
import com.example.vaultstore.fragments.InternalStorageFragment;

public class StoragePagerAdapter extends FragmentStateAdapter {

    public StoragePagerAdapter(@NonNull FragmentActivity fa) {
        super(fa);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0: return new InternalStorageFragment();
            case 1: return new ExternalStorageFragment();
            case 2: return new DatabaseFragment();
            case 3: return new EncryptedFileFragment();
            default: return new InternalStorageFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 4;
    }
}
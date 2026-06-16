package com.example.vaultstore;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import android.os.Bundle;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewPager2  viewPager  = findViewById(R.id.viewPager);
        TabLayout   tabLayout  = findViewById(R.id.tabLayout);

        StoragePagerAdapter adapter = new StoragePagerAdapter(this);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0: tab.setText("📁 Interne");          break;
                case 1: tab.setText("💾 Externe");          break;
                case 2: tab.setText("🗃️ Base de données");  break;
                case 3: tab.setText("🔐 Chiffrés");         break;
            }
        }).attach();
    }
}
package com.example.tp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewPager = findViewById(R.id.viewPager);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        MainPagerAdapter adapter = new MainPagerAdapter(this);
        viewPager.setAdapter(adapter);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_sensors) {
                viewPager.setCurrentItem(0, true);
                return true;
            } else if (itemId == R.id.nav_temperature) {
                viewPager.setCurrentItem(1, true);
                return true;
            } else if (itemId == R.id.nav_tools) {
                viewPager.setCurrentItem(2, true);
                return true;
            } else if (itemId == R.id.nav_shake) {
                viewPager.setCurrentItem(3, true);
                return true;
            }
            return false;
        });

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                switch (position) {
                    case 0:
                        bottomNavigation.setSelectedItemId(R.id.nav_sensors);
                        break;
                    case 1:
                        bottomNavigation.setSelectedItemId(R.id.nav_temperature);
                        break;
                    case 2:
                        bottomNavigation.setSelectedItemId(R.id.nav_tools);
                        break;
                    case 3:
                        bottomNavigation.setSelectedItemId(R.id.nav_shake);
                        break;
                }
            }
        });
    }
}
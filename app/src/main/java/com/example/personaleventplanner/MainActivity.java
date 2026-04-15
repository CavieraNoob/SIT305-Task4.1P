package com.example.personaleventplanner;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    public static AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = androidx.room.Room.databaseBuilder(
                getApplicationContext(),
                AppDatabase.class,
                "event-database"
        ).allowMainThreadQueries().build();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new EventListFragment())
                .commit();

        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_list) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new EventListFragment())
                        .commit();
                return true;
            } else if (item.getItemId() == R.id.nav_add) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new AddEventFragment())
                        .commit();
                return true;
            }
            return false;
        });
    }
}
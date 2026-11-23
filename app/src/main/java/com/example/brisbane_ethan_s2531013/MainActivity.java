/*  Starter project for Mobile Platform Development - 1st diet 26/27
    You should use this project as the starting point for your assignment.
    This project simply reads the data from the required source and displays the
    raw data in a TextField
*/

//
// Name                 Ethan Brisbane
// Student ID           S2531013
// Programme of Study   Software Development
//

// UPDATE THE PACKAGE NAME to include your Student Identifier

package com.example.brisbane_ethan_s2531013;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.navigation.NavigationBarView;

import com.example.brisbane_ethan_s2531013.ui.incidents.IncidentsFragment;
import com.example.brisbane_ethan_s2531013.ui.roadworks.RoadworksFragment;
import com.example.brisbane_ethan_s2531013.ui.nearby.NearbyFragment;
import com.example.brisbane_ethan_s2531013.ui.MapFragment;

public class MainActivity extends AppCompatActivity {

    private NavigationBarView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Display the default screen
        if (savedInstanceState == null) {
            loadFragment(new IncidentsFragment());
        }

        // Handle navigation selections
        bottomNavigation.setOnItemSelectedListener(item -> {

            Fragment selectedFragment;

            int itemId = item.getItemId();

            if (itemId == R.id.nav_incidents) {
                selectedFragment = new IncidentsFragment();

            } else if (itemId == R.id.nav_roadworks) {
                selectedFragment = new RoadworksFragment();

            } else if (itemId == R.id.nav_nearby) {
                selectedFragment = new NearbyFragment();

            } else if (itemId == R.id.navigation_map) {
                selectedFragment = new MapFragment();

            } else {
                return false;
            }

            loadFragment(selectedFragment);
            return true;
        });

        // Select Incidents by default
        bottomNavigation.setSelectedItemId(R.id.nav_incidents);
    }

    private void loadFragment(Fragment fragment) {

        getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer, fragment).commit();
    }

}


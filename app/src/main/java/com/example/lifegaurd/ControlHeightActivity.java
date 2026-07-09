package com.example.lifegaurd;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.lifegaurd.helper.Utils;
import com.example.lifegaurd.model.ControlHeight;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class ControlHeightActivity extends AppCompatActivity {

    private ControlHeight cHeightModel;
    private TextView heightValueText;
    private SeekBar heightSeekBar;
    private Dialog loadingDialog;
    private boolean doorStatus = false;
    private TextView openDoorButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_control_height);

        TextView adjustButton = findViewById(R.id.adjustButton);
        cHeightModel = new ControlHeight();

        loadingDialog = new Dialog(this, R.style.DialogCustomTheme);
        loadingDialog.setContentView(R.layout.loading_dialog);

        openDoorButton = findViewById(R.id.openDoorButton);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.nav_control_height);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_alerts) {// Handle Alerts navigation
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                startActivity(intent);
                finish();
                return true;
            } else if (itemId == R.id.nav_control_height) {// Handle Pools navigation
                Intent intent = new Intent(getApplicationContext(), ControlHeightActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                startActivity(intent);
                finish();
                return true;
            } else if (itemId == R.id.nav_users) {// Handle Profile navigation
                Intent intent = new Intent(getApplicationContext(), UsersActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                startActivity(intent);
                finish();

                return true;
            }
            return false;
        });

        heightSeekBar = findViewById(R.id.heightSeekBar);
        heightValueText = findViewById(R.id.txtHeight);

        heightSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (checkPermeation()) {
                    heightValueText.setText(progress + " cm");
                }

            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // Optional: Handle event
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // Optional: Handle event
            }
        });

        adjustButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkPermeation()) {
                    loadingDialog.show();
                    cHeightModel.setHeight(heightSeekBar.getProgress());
                    saveControlHeight();
                }

            }
        });


        DrawerLayout drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navView);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        View headerView = navigationView.getHeaderView(0);

        TextView textViewName = headerView.findViewById(R.id.textViewName);
        TextView textView = headerView.findViewById(R.id.textView);
        SharedPreferences sh = getSharedPreferences("Session", MODE_PRIVATE);
        String NAME = sh.getString("name", "UserName");
        String EMAIL = sh.getString("email", "email@gmail.com");
        textViewName.setText(NAME);
        textView.setText(EMAIL);
        ImageView menuIcon = findViewById(R.id.menuIcon);
        menuIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.open();
            }
        });

        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_about_us) {
                    // Open About Us activity
                    startActivity(new Intent(getApplicationContext(), AboutUsActivity.class));

                } else if (itemId == R.id.nav_contact_us) {
                    startActivity(new Intent(getApplicationContext(), ContactActivity.class));

                } else if (itemId == R.id.nav_faqs) {
                    startActivity(new Intent(getApplicationContext(), FAQActivity.class));

                }
                drawerLayout.closeDrawers();
                return false;
            }
        });

    }

    public void Logout(View view) {
        FirebaseAuth.getInstance().signOut();
        SharedPreferences sh = getSharedPreferences("Session", MODE_PRIVATE);
        SharedPreferences.Editor editor = sh.edit();
        // Clear all data
        editor.clear();
        // Apply the changes
        editor.apply();

        Utils.longToastShow(getApplicationContext(), "Logout!");
        Intent intent = new Intent(getApplicationContext(), SigninActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(intent);
        finish();
    }

    private void saveControlHeight() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference heightRef = database.getReference("ControlHeight");
        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        cHeightModel.setParent_email(email);

        // Update only the 'status' field in the existing record
        Map<String, Object> updateMap = new HashMap<>();
        updateMap.put("height", cHeightModel.getHeight());  // Assuming 'getStatus()' returns the status to be updated
        updateMap.put("parent_email", email);
        heightRef.updateChildren(updateMap).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                Utils.longToastShow(ControlHeightActivity.this, "Update Height Success");
                loadingDialog.dismiss();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_LONG).show();
                loadingDialog.dismiss();
            }
        });

    }

    //get cuurent control data from firebase
    private void getControlData() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference heightRef = database.getReference("ControlHeight");
        loadingDialog.show();
        heightRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                loadingDialog.dismiss();
                if (dataSnapshot.exists()) {
                    ControlHeight cHeightModel = dataSnapshot.getValue(ControlHeight.class);
                    if (cHeightModel != null) {
                        doorStatus = cHeightModel.getStatus1();
                        if (doorStatus) {
                            ImageView doorImage = findViewById(R.id.doorImage);
                            doorImage.setImageResource(R.drawable.baseline_lock_open_24);
                            openDoorButton.setText("CLOSE DOOR LOCK");
                        } else {
                            ImageView doorImage = findViewById(R.id.doorImage);
                            doorImage.setImageResource(R.drawable.baseline_lock_24);
                            openDoorButton.setText("OPEN DOOR LOCK");
                        }
                        int heightValue = cHeightModel.getHeight(); // Convert to integer if necessary
                        heightSeekBar.setProgress(heightValue); // Set the SeekBar value
                        heightValueText.setText(heightValue + " cm");

                    }
                } else {
                    Toast.makeText(getApplicationContext(), "No data found", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(getApplicationContext(), databaseError.getMessage(), Toast.LENGTH_LONG).show();
                loadingDialog.dismiss();
            }
        });
    }


    @Override
    protected void onResume() {
        super.onResume();
        getControlData();

    }

    //check current user permmeation
    private boolean checkPermeation() {
        SharedPreferences sh = getSharedPreferences("Session", MODE_PRIVATE);
        String type = sh.getString("type", "No");
        if (type.equals("Parent")) {
            return true;
        } else {
            Utils.longToastShow(getApplicationContext(), "You Don't Have permission to Update Control");
            getControlData();
            return false;
        }
    }


    //
    public void openDoor(View view) {
        if (checkPermeation()) {
            if (doorStatus) {
                doorStatus = false;
                ImageView doorImage = findViewById(R.id.doorImage);
                doorImage.setImageResource(R.drawable.baseline_lock_24);
                saveControlDoor();
                openDoorButton.setText("OPEN DOOR LOCK");

            } else {
                doorStatus = true;
                ImageView doorImage = findViewById(R.id.doorImage);
                doorImage.setImageResource(R.drawable.baseline_lock_open_24);
                saveControlDoor();
                openDoorButton.setText("ClOSE DOOR LOCK");

            }
        }

    }


    //for update door status in firebase
    private void saveControlDoor() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference heightRef = database.getReference("ControlHeight");
        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();


        cHeightModel.setParent_email(email);

        // Update only the 'status' field in the existing record
        Map<String, Object> updateMap = new HashMap<>();
        updateMap.put("status1", doorStatus);  // Assuming 'getStatus()' returns the status to be updated
        updateMap.put("parent_email", email);
        heightRef.updateChildren(updateMap).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                Utils.longToastShow(ControlHeightActivity.this, "Door Status Updated Successfully");
                loadingDialog.dismiss();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_LONG).show();
                loadingDialog.dismiss();
            }
        });


    }
}
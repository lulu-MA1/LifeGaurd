package com.example.lifegaurd;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lifegaurd.adapter.NotificationAdapter;
import com.example.lifegaurd.helper.Utils;
import com.example.lifegaurd.model.AlertData;
import com.example.lifegaurd.model.AlertsGroup;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.messaging.FirebaseMessaging;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private RecyclerView recyclerView;
    private NotificationAdapter adapter;
    private List<AlertsGroup> groupedNotifications;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        // Initialize Firestore
        firestore = FirebaseFirestore.getInstance();
        listenToControlHeight();


        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        groupedNotifications = new ArrayList<>();
        // Bind data to RecyclerView
        listDbAlerts();

        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.nav_alerts);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_alerts) {// Handle Alerts navigation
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


        DrawerLayout drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navigationView);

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
                drawerLayout.closeDrawers(); // Close the drawer after selection
                return false;
            }
        });


    }

    private void saveAlertToFirestore() {
        // Get current date and time
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);
        String currentDate = dateFormat.format(new Date());
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.ENGLISH);
        String currentTime = timeFormat.format(new Date()); // Get time in AM/PM format
        Map<String, Object> alertData = new HashMap<>();
        alertData.put("date", currentDate);
        alertData.put("time", currentTime);
        alertData.put("message", "Someone is trying to enter the pool area.");  // This can be customized if needed
        // Save to Firestore
        firestore.collection("alerts")
                .add(alertData)
                .addOnSuccessListener(documentReference -> {
                    Log.d("Firestore", "Alert successfully written!");
                })
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "Error writing alert", e);
                });
    }

    private void listenToControlHeight() {
        DatabaseReference controlHeightRef = FirebaseDatabase.getInstance().getReference("ControlHeight/vibration_door");

        controlHeightRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {

                    Boolean isDoorVibrating = snapshot.getValue(Boolean.class);
                    Log.d("FirebaseListener", "Vibration Door value: " + isDoorVibrating);  // Add this for debugging

                    if (isDoorVibrating != null && isDoorVibrating) {

                        Log.d("FirebaseListener", "Sending notification"); // Add this for debugging
                        sendNotification("WARNING!", "Someone is trying to enter the pool area.");
                        saveAlertToFirestore();

                    }
                } else {
                    Log.d("FirebaseListener", "Snapshot does not exist");  // Add this for debugging
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseListener", "Database error: " + error.getMessage());  // Add this for debugging
                Toast.makeText(getApplicationContext(), "Failed to listen to database", Toast.LENGTH_LONG).show();
            }
        });
    }
    private void sendNotification(String title, String message) {
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel("CHANNEL_ID", "تنبيهات الاهتزاز", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("تنبيهات عند اهتزاز الباب");
            notificationManager.createNotificationChannel(channel);
        }


        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "CHANNEL_ID")
                .setSmallIcon(R.drawable.logo)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);


        notificationManager.notify(1, builder.build());
    }


    private void listDbAlerts() {
        List<AlertData> alertList = new ArrayList<>();
        firestore.collection("alerts")
                .orderBy("date", Query.Direction.DESCENDING) //
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        alertList.clear();
                        groupedNotifications.clear();

                        for (QueryDocumentSnapshot document : task.getResult()) {
                            AlertData alert = document.toObject(AlertData.class);
                            alertList.add(alert);
                        }
                        groupedNotifications = groupAlertsByDate(alertList);

                        updateRecyclerView();
                    } else {
                        Toast.makeText(getApplicationContext(), "فشل في جلب التنبيهات من Firestore", Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "خطأ في جلب المستندات", e);
                    Toast.makeText(getApplicationContext(), "خطأ في جلب التنبيهات من Firestore", Toast.LENGTH_LONG).show();
                });
    }



    private void updateRecyclerView() {
        adapter = new NotificationAdapter(groupedNotifications);
        recyclerView.setAdapter(adapter);
    }

    private List<AlertsGroup> groupAlertsByDate(List<AlertData> alerts) {
        List<AlertsGroup> groupedAlerts = new ArrayList<>();

        String currentDate = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH).format(new Date());

        for (AlertData alert : alerts) {

            if (alert.getDate().equals(currentDate)) {
                alert.setDate("Today");
            }
        }
        String lastDate = "";
        for (AlertData alert : alerts) {
            if (!alert.getDate().equals(lastDate)) {
                groupedAlerts.add(new AlertsGroup(alert.getDate()));
                lastDate = alert.getDate();
            }
            groupedAlerts.add(new AlertsGroup(alert));
        }

        return groupedAlerts;
    }


    public void Logout(View view) {
        FirebaseAuth.getInstance().signOut();
        SharedPreferences sh = getSharedPreferences("Session", MODE_PRIVATE);
        SharedPreferences.Editor editor = sh.edit();

        editor.clear();

        editor.apply();

        Utils.longToastShow(getApplicationContext(), "Logout!");
        Intent intent = new Intent(getApplicationContext(), SigninActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(intent);
        finish();
    }


}




package com.example.lifegaurd;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lifegaurd.adapter.UserAdapter;
import com.example.lifegaurd.helper.Utils;
import com.example.lifegaurd.model.Users;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class UsersActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.nav_users);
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
        ImageView newUser = findViewById(R.id.newUser);
        newUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkPermeation()) {
                    showUserDialog();
                }
            }
        });

        RecyclerView recyclerView = findViewById(R.id.rcvUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<Users> users = new ArrayList<>();

        UserAdapter adapter = new UserAdapter(users);
        recyclerView.setAdapter(adapter);

        // Initialize Firebase Database
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Users");

        // Fetch data from Firebase
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                users.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Users user = snapshot.getValue(Users.class);
                    users.add(user);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }

        });

        DrawerLayout drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navigationView1);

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

    private void showUserDialog() {
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.user_add_layout, null);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        Users newUserData = new Users();
        dialog.show();

        Spinner userTypeDropdown = dialogView.findViewById(R.id.userTypeDropdown);
        TextView confirmButton = dialogView.findViewById(R.id.addUserButton);
        userTypeDropdown.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                newUserData.setType(adapterView.getItemAtPosition(i).toString());
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        EditText fullNameField = dialogView.findViewById(R.id.fullNameField);
        EditText phoneNumberField = dialogView.findViewById(R.id.phoneNumberField);
        EditText emailField = dialogView.findViewById(R.id.emailField);
        EditText passwordField = dialogView.findViewById(R.id.passwordField);

        TextInputLayout lName = dialogView.findViewById(R.id.lName);
        TextInputLayout lPhone = dialogView.findViewById(R.id.lPhone);
        TextInputLayout lEmail = dialogView.findViewById(R.id.lEmail);
        TextInputLayout lPassword = dialogView.findViewById(R.id.lPassword);

        emailField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                Utils.validateEmail(emailField, lEmail);
            }
        });
        passwordField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
            @Override
            public void afterTextChanged(Editable s) {

                Utils.validatePassword(passwordField, lPassword);
            }
        });
        confirmButton.setOnClickListener(v -> {

            if (Utils.validateName(fullNameField, lName) && Utils.validatePhone(phoneNumberField, lPhone) && Utils.validateEmail(emailField, lEmail) && Utils.validatePassword(passwordField, lPassword)) {
                if (Utils.isConnected(UsersActivity.this)) {

                    newUserData.setName(fullNameField.getText().toString().trim());
                    newUserData.setPhone(phoneNumberField.getText().toString().trim());
                    newUserData.setEmail(emailField.getText().toString().trim());
                    newUserData.setPassword(passwordField.getText().toString().trim());

                    registerNewUser(newUserData);
                    dialog.dismiss();

                } else {
                    Utils.longToastShow(UsersActivity.this, "No Internet Connection!");
                }

            }

        });
    }

    private void registerNewUser(Users mUser) {

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String currentUserEmail = currentUser.getEmail();
        SharedPreferences sh = getSharedPreferences("Session", MODE_PRIVATE);
        String currentUserPassword = sh.getString("password", " "); // You must have the current user's password

        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.createUserWithEmailAndPassword(mUser.getEmail(), mUser.getPassword()).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                FirebaseUser newUser = auth.getCurrentUser();
                assert newUser != null;
                String uid = newUser.getUid();


                FirebaseDatabase database = FirebaseDatabase.getInstance();
                DatabaseReference usersRef = database.getReference("Users");
                usersRef.child(uid).setValue(mUser).addOnCompleteListener(task1 -> {
                    if (task1.isSuccessful()) {
                        auth.signOut();
                        auth.signInWithEmailAndPassword(currentUserEmail, currentUserPassword).addOnCompleteListener(task2 -> {
                            if (task2.isSuccessful()) {
                                Toast.makeText(this, "New user registered ", Toast.LENGTH_LONG).show();
                                // Continue with the original user signed in
                            } else {
                                Toast.makeText(this, "Failed to sign back in as original user", Toast.LENGTH_LONG).show();
                            }
                        });
                    } else {
                        Toast.makeText(this, "Failed to save new user data", Toast.LENGTH_LONG).show();
                    }
                });
            } else {
                // Registration failed
                Toast.makeText(this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private boolean checkPermeation() {
        SharedPreferences sh = getSharedPreferences("Session", MODE_PRIVATE);
        String type = sh.getString("type", "No");
        if (type.equals("Parent")) {
            return true;
        } else {
            Utils.longToastShow(getApplicationContext(), "You Don't Have Permeation to Add User");
            return false;
        }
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
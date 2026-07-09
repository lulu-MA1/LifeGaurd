package com.example.lifegaurd;

import android.Manifest;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.lifegaurd.helper.Utils;
import com.example.lifegaurd.model.Users;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.messaging.FirebaseMessaging;

public class SigninActivity extends AppCompatActivity {

    private EditText emailField, passwordField;
    private TextInputLayout lEmail, lPassword;
    private FirebaseAuth mAuth;
    private static final String TAG = "GoogleActivity";
    private static final int RC_SIGN_IN = 9001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signin);
        Button loginButton = findViewById(R.id.btnLogin);



        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);
        lEmail = findViewById(R.id.lEmail);
        lPassword = findViewById(R.id.lPassword);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();


        Dialog loadingDialog = new Dialog(this, R.style.DialogCustomTheme);
        loadingDialog.setContentView(R.layout.loading_dialog);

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

        System.out.println("error-signin:Login page ");
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                System.out.println("error-signin:button clicked");
                if (Utils.validateEmail(emailField, lEmail) && Utils.validatePassword(passwordField, lPassword)) {
                    if (Utils.isConnected(SigninActivity.this)) {
                        loadingDialog.show();
                        FirebaseAuth.getInstance().signInWithEmailAndPassword(emailField.getText().toString().trim(), passwordField.getText().toString().trim()).addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                            @Override
                            public void onSuccess(AuthResult authResult) {
                                Toast.makeText(SigninActivity.this, "Login Successful", Toast.LENGTH_LONG).show();
                                createSession();
                                loadingDialog.dismiss();
                                startActivity(new Intent(SigninActivity.this, MainActivity.class));
                                finish();

                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                loadingDialog.dismiss();
                                Toast.makeText(SigninActivity.this, "Invalid  Email or Password", Toast.LENGTH_LONG).show();
                            }
                        });
                    } else {
                        Toast.makeText(SigninActivity.this, "No Internet Connection!", Toast.LENGTH_LONG).show();
                    }
                }
                else {
                    Toast.makeText(SigninActivity.this, "Invalid  Email or Password", Toast.LENGTH_LONG).show();
                    System.out.println("error-signin:button clicked");
                }
            }
        });


    }

    public void back(View view) {
        finish();
    }

    public void signup(View view) {
        Intent intent = new Intent(getApplicationContext(), SignupActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(intent);
    }

    private void createSession() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            String uid = currentUser.getUid();
            FirebaseDatabase database = FirebaseDatabase.getInstance();
            DatabaseReference userRef = database.getReference("Users").child(uid);

            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        // Assuming you have a User model class
                        Users user = dataSnapshot.getValue(Users.class);
                        if (user != null) {
                            SharedPreferences sh = getSharedPreferences("Session", MODE_PRIVATE);
                            SharedPreferences.Editor myEdit = sh.edit();
                            myEdit.putString("type", user.getType());
                            myEdit.putString("name", user.getName());
                            myEdit.putString("email", user.getEmail());

                            myEdit.putString("phone", user.getPhone());
                            myEdit.putString("password", user.getPassword());
                            myEdit.apply();


                        }
                    }
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Utils.longToastShow(getApplicationContext(), "UserData Canceled");
                }
            });
        } else {

            Utils.longToastShow(getApplicationContext(), "No user is currently signed in.");
        }
    }

    public void forgetPassword(View view) {
        Intent intent = new Intent(getApplicationContext(), ForgotPasswordActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(intent);

    }

    @Override
    protected void onResume() {
        super.onResume();
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseMessaging.getInstance().subscribeToTopic("poolAlerts")
                .addOnCompleteListener(task -> {
                    String msg = "Subscribed to poolAlerts";
                    if (!task.isSuccessful()) {
                        msg = "Subscription failed";
                    }

                    System.out.println(msg);
                });
        if (mAuth.getCurrentUser() != null) {
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
            startActivity(intent);

            finish();
        }
    }
}
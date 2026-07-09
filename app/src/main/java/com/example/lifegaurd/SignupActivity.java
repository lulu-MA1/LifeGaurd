package com.example.lifegaurd;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lifegaurd.helper.Utils;
import com.example.lifegaurd.model.Users;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SignupActivity extends AppCompatActivity {

    private EditText fullNameField, phoneNumberField, emailField, passwordField, codeField;
    private TextInputLayout lName, lPhone, lEmail, lPassword, lCode;
    private Dialog loadingDialog;
    private Users mUserModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        fullNameField = findViewById(R.id.fullNameField);
        phoneNumberField = findViewById(R.id.phoneNumberField);
        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);
        codeField = findViewById(R.id.codeField);

        loadingDialog = new Dialog(this, R.style.DialogCustomTheme);
        loadingDialog.setContentView(R.layout.loading_dialog);
        lName = findViewById(R.id.lName);
        lPhone = findViewById(R.id.lPhone);
        lEmail = findViewById(R.id.lEmail);
        lPassword = findViewById(R.id.lPassword);
        lCode = findViewById(R.id.lCode);

        TextView createAccountButton = findViewById(R.id.createAccountButton);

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

        createAccountButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Utils.validateName(fullNameField, lName) && Utils.validatePhone(phoneNumberField, lPhone) && Utils.validateEmail(emailField, lEmail) && Utils.validatePassword(passwordField, lPassword) && Utils.validateName(codeField, lCode)) {

                    if (Utils.isConnected(SignupActivity.this)) {
                        String email = emailField.getText().toString().trim();
                        String password = passwordField.getText().toString().trim();
                        String name = fullNameField.getText().toString().trim();
                        String phone = phoneNumberField.getText().toString().trim();
                        long code = Long.parseLong(codeField.getText().toString().trim());
                        loadingDialog.show();
                        // Check if the code already exists in the database
                        checkIfCodeExists(code).addOnSuccessListener(exists -> {
                            loadingDialog.dismiss();
                            if (exists) {
                                // Code already exists
                                Utils.longToastShow(SignupActivity.this, "Code already exists!");
                            } else {
                                // Code does not exist, proceed with account creation
                                FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password).addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                                    @Override
                                    public void onSuccess(AuthResult authResult) {
                                        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                                        UserProfileChangeRequest profileUpdate = new UserProfileChangeRequest.Builder().setDisplayName(name).build();

                                        if (user != null) {
                                            user.updateProfile(profileUpdate).addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void aVoid) {
                                                    mUserModel = new Users();
                                                    mUserModel.setName(name);
                                                    mUserModel.setPhone(phone);
                                                    mUserModel.setEmail(email);
                                                    mUserModel.setPassword(password);
                                                    mUserModel.setUser_id(user.getUid());
                                                    mUserModel.setCode(code);

                                                    saveUserToRealtimeDB(); // Call your method to save user data
                                                }
                                            }).addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {
                                                    loadingDialog.dismiss();
                                                    Utils.longToastShow(SignupActivity.this, e.getMessage());
                                                }
                                            });
                                        }
                                    }
                                }).addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        loadingDialog.dismiss();
                                        Utils.longToastShow(SignupActivity.this, e.getMessage());
                                    }
                                });
                            }
                        }).addOnFailureListener(e -> {
                            loadingDialog.dismiss();
                            Utils.longToastShow(SignupActivity.this, "Error checking code existence: " + e.getMessage());
                        });
                    } else {
                        Utils.longToastShow(SignupActivity.this, "No Internet Connection!");
                    }
                }
            }
        });

    }

    private void saveUserToRealtimeDB() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference usersRef = database.getReference("Users");
        mUserModel.setType("Parent");

        usersRef.child(mUserModel.getUser_id()).setValue(mUserModel).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                Utils.longToastShow(SignupActivity.this, "Register Successful");
                loadingDialog.dismiss();
                FirebaseAuth.getInstance().signOut();
                Intent mainIntent = new Intent(SignupActivity.this, SigninActivity.class);
                mainIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                mainIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(mainIntent);
                finish();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_LONG).show();
                loadingDialog.dismiss();
            }
        });

    }

    public void back(View view) {
        finish();
    }

    public void login(View view) {
        Intent intent = new Intent(getApplicationContext(), SigninActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(intent);
        finish();
    }

    private Task<Boolean> checkIfCodeExists(long code) {
        TaskCompletionSource<Boolean> taskCompletionSource = new TaskCompletionSource<>();
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("Users"); // Adjust this reference as needed

        usersRef.orderByChild("code").equalTo(code).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // If the data snapshot exists, it means the code already exists
                taskCompletionSource.setResult(dataSnapshot.exists());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // In case of error, set the result to false (code does not exist)
                taskCompletionSource.setResult(false);
            }
        });

        return taskCompletionSource.getTask();
    }


}
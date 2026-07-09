package com.example.lifegaurd.helper;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputLayout;

import java.util.regex.Pattern;

public class Utils {
    public static void longToastShow(Context context, String msg) {
        Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
    }

    public static boolean validatePassword(EditText edPassword, TextInputLayout edPasswordL) {
        if (edPassword.getText().toString().trim().isEmpty()) {
            edPasswordL.setError("Required");
            return false;
        }

        if (edPassword.getText().toString().trim().length() < 6) {
            edPasswordL.setError("Password must be more than 6 Character!");
            return false;
        }

        edPasswordL.setError(null);
        return true;
    }

    public static boolean validateEmail(EditText edEmail, TextInputLayout edEmailL) {
        String emailPattern = "[a-zA-Z\\d._-]+@[a-z]+\\.+[a-z]+";
        if (edEmail.getText().toString().trim().isEmpty()) {
            edEmailL.setError("Required");
            return false;
        }

        if (!Pattern.matches(emailPattern, edEmail.getText().toString().trim())) {
            edEmailL.setError("InValid E-mail");
            return false;
        }

        edEmailL.setError(null);
        return true;
    }

    public static boolean validateName(EditText edName, TextInputLayout edNameL) {
        if (edName.getText().toString().trim().isEmpty()) {
            edNameL.setError("Required");
            return false;
        }

        edNameL.setError(null);
        return true;
    }

    public static boolean validatePhone(EditText edPhone, TextInputLayout edPhoneL) {
        if (edPhone.getText().toString().trim().isEmpty()) {
            edPhoneL.setError("Required");
            return false;
        }

        edPhoneL.setError(null);
        return true;
    }

    public static boolean isConnected(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(connectivityManager.getActiveNetwork());
            if (capabilities != null) {
                if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                    return true;
                }
            }
            return false;
        } else {
            android.net.NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
            if (activeNetworkInfo != null && activeNetworkInfo.isConnected()) {
                return true;
            }
            return false;
        }
    }
}

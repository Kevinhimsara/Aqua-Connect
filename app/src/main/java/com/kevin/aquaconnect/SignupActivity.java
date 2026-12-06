package com.kevin.aquaconnect;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SignupActivity extends AppCompatActivity {

    EditText full_name, email, mobile_number, password, confirm_password;
    Button signup_btn, login_btn;
    FirebaseAuth fAuth;
    FirebaseFirestore fStore;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        full_name = findViewById(R.id.full_name);
        email = findViewById(R.id.email);
        mobile_number = findViewById(R.id.mobile_number);
        password = findViewById(R.id.password);
        confirm_password = findViewById(R.id.confirm_password);

        signup_btn = findViewById(R.id.signup_btn);
        login_btn = findViewById(R.id.login_btn);
        progressBar = findViewById(R.id.progressBar);

        fAuth = FirebaseAuth.getInstance();
        fStore = FirebaseFirestore.getInstance();

        signup_btn.setOnClickListener(view -> registerUser());

        login_btn.setOnClickListener(view ->
                startActivity(new Intent(this, LoginActivity.class)));
    }

    private void registerUser() {

        String Full_Name = full_name.getText().toString().trim();
        String Email = email.getText().toString().trim();
        String Mobile_Number = mobile_number.getText().toString().trim();
        String Password = password.getText().toString().trim();
        String Confirm_Password = confirm_password.getText().toString().trim();

        // 1. Validations
        if (TextUtils.isEmpty(Full_Name)) {
            full_name.setError("Required");
            return;
        }
        if (TextUtils.isEmpty(Email)) {
            email.setError("Required");
            return;
        }
        if (TextUtils.isEmpty(Mobile_Number)) {
            mobile_number.setError("Required");
            return;
        }
        if (TextUtils.isEmpty(Password)) {
            password.setError("Required");
            return;
        }

        // Firebase requires passwords to be at least 6 characters
        if (Password.length() < 6) {
            password.setError("Password must be >= 6 Characters");
            return;
        }
        if (!Password.equals(Confirm_Password)) {
            confirm_password.setError("Passwords do not match");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        // 2. Create the user in Firebase Auth
        fAuth.createUserWithEmailAndPassword(Email, Password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {

                        String uid = fAuth.getCurrentUser().getUid();

                        Map<String, Object> userMap = new HashMap<>();
                        userMap.put("fullName", Full_Name);
                        userMap.put("email", Email);
                        userMap.put("mobileNumber", Mobile_Number);
                        userMap.put("role", "customer"); // DEFAULT ROLE

                        // 3. Save the user data in Firestore (Capital "U" to match LoginActivity)
                        fStore.collection("Users")
                                .document(uid)
                                .set(userMap)
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(this, "Registered Successfully", Toast.LENGTH_SHORT).show();
                                    progressBar.setVisibility(View.GONE);

                                    startActivity(new Intent(this, CustomerDashboardActivity.class));
                                    finish();

                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(this, "Firestore Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    progressBar.setVisibility(View.GONE);
                                });

                    } else {
                        Toast.makeText(this, "Auth Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        progressBar.setVisibility(View.GONE);
                    }
                });
    }
}
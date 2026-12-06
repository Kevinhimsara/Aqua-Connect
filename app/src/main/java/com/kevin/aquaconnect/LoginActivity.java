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

public class LoginActivity extends AppCompatActivity {

    EditText email, password;
    Button signup_btn, login_btn;
    FirebaseAuth fAuth;
    FirebaseFirestore fStore;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        signup_btn = findViewById(R.id.signup_btn);
        login_btn = findViewById(R.id.login_btn);
        progressBar = findViewById(R.id.progressBar);

        fAuth = FirebaseAuth.getInstance();
        fStore = FirebaseFirestore.getInstance();

        login_btn.setOnClickListener(view -> loginUser());

        signup_btn.setOnClickListener(view ->
                startActivity(new Intent(this, SignupActivity.class)));
    }

    private void loginUser() {

        String Email = email.getText().toString().trim();
        String Password = password.getText().toString().trim();

        if (TextUtils.isEmpty(Email)) {
            email.setError("Required");
            return;
        }
        if (TextUtils.isEmpty(Password)) {
            password.setError("Required");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        fAuth.signInWithEmailAndPassword(Email, Password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        String uid = fAuth.getCurrentUser().getUid();

                        fStore.collection("Users")
                                .document(uid)
                                .get()
                                .addOnSuccessListener(documentSnapshot -> {

                                    if (documentSnapshot.exists()) {

                                        String role = documentSnapshot.getString("role");

                                        if ("admin".equals(role)) {
                                            startActivity(new Intent(this, AdminDashboardActivity.class));
                                        } else if ("employee".equals(role)) {
                                            startActivity(new Intent(this, EmployeeDashboardActivity.class));
                                        } else {
                                            startActivity(new Intent(this, CustomerDashboardActivity.class));
                                        }

                                        finish();

                                    } else {
                                        Toast.makeText(this, "User data not found!", Toast.LENGTH_SHORT).show();
                                    }

                                    // Hide progress bar on success
                                    progressBar.setVisibility(View.GONE);
                                })

                                .addOnFailureListener(e -> {
                                    Toast.makeText(this, "Database Error: " + e.getMessage(), Toast.LENGTH_LONG).show();

                                    progressBar.setVisibility(View.GONE);
                                });

                    } else {
                        Toast.makeText(this, "Login Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        progressBar.setVisibility(View.GONE);
                    }
                });
    }
}
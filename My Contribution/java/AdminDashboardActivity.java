package com.s23010225.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvTotalCount, tvPendingCount;
    private ConstraintLayout cardEmployees, cardRequests;
    private ImageButton btnLogout, notificationBtn;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // 1. Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // 2. Connect Views
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        cardEmployees = findViewById(R.id.cardEmployees);
        cardRequests = findViewById(R.id.constraintLayout8); // "Manage Requests" card ID
        btnLogout = findViewById(R.id.btnLogout);
        notificationBtn = findViewById(R.id.notification_btn);

        // 3. Load Data
        loadDashboardCounts();

        // 4. Set Click Listeners
        cardEmployees.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, ManageEmployeesActivity.class);
            startActivity(intent);
        });

        cardRequests.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, ManageRequestsActivity.class);
            startActivity(intent);
        });

        // Logout -> Goes back to Main Activity
        btnLogout.setOnClickListener(v -> logout());

        notificationBtn.setOnClickListener(v ->
                Toast.makeText(this, "No new notifications", Toast.LENGTH_SHORT).show()
        );
    }

    private void loadDashboardCounts() {
        // 1. Total Requests (Collection: "Requests")
        db.collection("Requests")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot != null) {
                        tvTotalCount.setText(String.valueOf(querySnapshot.size()));
                    } else {
                        tvTotalCount.setText("0");
                    }
                })
                .addOnFailureListener(e -> tvTotalCount.setText("0"));

        // 2. Pending Requests (Collection: "Requests", Field: "Status")
        db.collection("Requests")
                .whereEqualTo("Status", "Pending")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot != null) {
                        tvPendingCount.setText(String.valueOf(querySnapshot.size()));
                    } else {
                        tvPendingCount.setText("0");
                    }
                })
                .addOnFailureListener(e -> tvPendingCount.setText("0"));
    }

    private void logout() {
        if (mAuth.getCurrentUser() != null) {
            mAuth.signOut();
        }
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
package com.kevin.aquaconnect;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminDashboardActivity extends AppCompatActivity {

    // Removed tvRole from here
    private TextView tvTotalCount, tvPendingCount, tvAdminName;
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

        // 2. Connect Views (Removed tvRole findViewById)
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        cardEmployees = findViewById(R.id.cardEmployees);
        cardRequests = findViewById(R.id.constraintLayout8);
        btnLogout = findViewById(R.id.btnLogout);
        notificationBtn = findViewById(R.id.notification_btn);
        tvAdminName = findViewById(R.id.tvAdminName);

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

        btnLogout.setOnClickListener(v -> logout());

        notificationBtn.setOnClickListener(v ->
                Toast.makeText(this, "No new notifications", Toast.LENGTH_SHORT).show()
        );

        // 5. Update Admin Name
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null && currentUser.getEmail() != null) {
            String email = currentUser.getEmail();

            if (tvAdminName != null) {
                tvAdminName.setText(email);
            }

            Log.d("Dashboard", "Loading stats for: " + email);

            // setupRealtimeStats(email);
        } else {
            if (tvAdminName != null) {
                tvAdminName.setText("Welcome, Admin");
            }
        }

    }

    private void loadDashboardCounts() {

        // 1. Real-time Total Requests
        // Passing 'this' as the first argument automatically stops the listener when the Admin closes the app
        db.collection("service_requests")
                .addSnapshotListener(this, (querySnapshot, error) -> {
                    if (error != null) {
                        tvTotalCount.setText("0");
                        return; // Stop here if there's an error
                    }

                    if (querySnapshot != null) {
                        tvTotalCount.setText(String.valueOf(querySnapshot.size()));
                    }
                });

        // 2. Real-time Pending Requests
        db.collection("service_requests")
                .whereEqualTo("status", "Pending")
                .addSnapshotListener(this, (querySnapshot, error) -> {
                    if (error != null) {
                        tvPendingCount.setText("0");
                        return; // Stop here if there's an error
                    }

                    if (querySnapshot != null) {
                        tvPendingCount.setText(String.valueOf(querySnapshot.size()));
                    }
                });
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
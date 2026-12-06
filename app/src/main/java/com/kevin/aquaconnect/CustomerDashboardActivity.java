package com.kevin.aquaconnect;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

public class CustomerDashboardActivity extends AppCompatActivity {

    // Views
    private ConstraintLayout btnRequestService, btnRequestHistory, btnContacts;
    private TextView tvActiveCount, tvCompletedCount;
    private TextView tvWelcome, tvCustomerLabel;
    private ImageButton ivLogout; // 2. Declare Variable

    // Data
    private String email;

    // Firebase Variables
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private CollectionReference requestsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_dashboard);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        requestsRef = db.collection("service_requests");

        // Initialize Views
        initViews();

        // Get User Email
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            email = currentUser.getEmail();
        } else {
            email = getIntent().getStringExtra("USER_EMAIL");
        }

        // Update UI
        if (email != null && !email.isEmpty()) {
            tvWelcome.setText("Welcome, ");
            if (tvCustomerLabel != null) {
                tvCustomerLabel.setText(email);
            }
            Log.d("Dashboard", "Loading stats for: " + email);
            setupRealtimeStats(email);
        } else {
            tvWelcome.setText("Welcome, Guest");
            if (tvCustomerLabel != null) {
                tvCustomerLabel.setText("");
            }


            tvActiveCount.setText("-");
            tvCompletedCount.setText("-");
            Toast.makeText(this, "Please Log In to see stats.", Toast.LENGTH_SHORT).show();
        }

        setupNavigation();
    }

    private void initViews() {
        btnRequestService = findViewById(R.id.btnRequestService);
        btnRequestHistory = findViewById(R.id.btnRequestHistory);
        btnContacts = findViewById(R.id.btnContacts);
        tvActiveCount = findViewById(R.id.tvActiveCount);
        tvCompletedCount = findViewById(R.id.tvCompletedCount);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvCustomerLabel = findViewById(R.id.tvCustomerLabel);

        // 3. Initialize the Logout Button
        ivLogout = findViewById(R.id.ivLogout);
    }

    private void setupNavigation() {
        btnRequestService.setOnClickListener(v -> {
            Intent intent = new Intent(CustomerDashboardActivity.this, CreateRequestActivity.class);
            intent.putExtra("USER_EMAIL", email);
            startActivity(intent);
        });

        btnRequestHistory.setOnClickListener(v -> {
            Intent intent = new Intent(CustomerDashboardActivity.this, RequestHistoryActivity.class);
            intent.putExtra("USER_EMAIL", email);
            startActivity(intent);
        });

        btnContacts.setOnClickListener(v -> {
            Intent intent = new Intent(CustomerDashboardActivity.this, ContactsActivity.class);
            intent.putExtra("USER_EMAIL", email);
            startActivity(intent);
        });

        // 4. LOGOUT LOGIC
        if (ivLogout != null) {
            ivLogout.setOnClickListener(v -> {
                // A. Sign out from Firebase
                mAuth.signOut();

                // B. Show message
                Toast.makeText(CustomerDashboardActivity.this, "Logged Out Successfully", Toast.LENGTH_SHORT).show();

                // C. Redirect to Login Activity (Create a clean slate)
                Intent intent = new Intent(CustomerDashboardActivity.this, LoginActivity.class);

                // This flag clears the back stack so the user cannot press "Back" to return to the dashboard
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                startActivity(intent);
                finish(); // Close current activity
            });
        }
    }

    private void setupRealtimeStats(String username) {
        requestsRef.whereEqualTo("userName", username)
                .addSnapshotListener(CustomerDashboardActivity.this, new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            Log.e("Firestore", "Listen failed.", error);
                            return;
                        }

                        int active = 0;
                        int completed = 0;

                        if (value != null) {
                            for (QueryDocumentSnapshot doc : value) {
                                ServiceRequest request = doc.toObject(ServiceRequest.class);

                                if (request != null && request.getStatus() != null) {
                                    String status = request.getStatus();

                                    if ("Completed".equalsIgnoreCase(status)) {
                                        completed++;
                                    } else if (!"Cancelled".equalsIgnoreCase(status)) {
                                        active++;
                                    }
                                }
                            }
                        }
                        tvActiveCount.setText(String.valueOf(active));
                        tvCompletedCount.setText(String.valueOf(completed));
                    }
                });
    }
}
package com.kevin.aquaconnect;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Arrays;

public class EmployeeDashboardActivity extends AppCompatActivity {

    private Button btnAll, btnPending, btnProcessing, btnCompleted;
    private ImageButton btnLogout, btnNotification;
    private TextView tvEmployeeName, tvAssignedCount, tvCompletedCount;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private RecyclerView recyclerView;
    private EmployeeAdapter adapter;
    private ArrayList<Request> requestList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_dashboard);

        // 1. Init Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // 2. Init Views
        btnLogout = findViewById(R.id.btnLogout);
        btnNotification = findViewById(R.id.notification_btn);
        tvEmployeeName = findViewById(R.id.tvEmployeeName);
        tvAssignedCount = findViewById(R.id.tvAssignedCount);
        tvCompletedCount = findViewById(R.id.tvCompletedCount);

        btnAll = findViewById(R.id.btn_filter_emp_all);
        btnPending = findViewById(R.id.btn_filter_emp_pending);
        btnProcessing = findViewById(R.id.btn_filter_emp_processing);
        btnCompleted = findViewById(R.id.btn_filter_emp_completed);

        // 3. Setup RecyclerView
        recyclerView = findViewById(R.id.recyclerEmployeeRequests);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        requestList = new ArrayList<>();

        adapter = new EmployeeAdapter(this, requestList);
        recyclerView.setAdapter(adapter);

        // 4. Setup Header & Counts
        setupHeader();
        loadDashboardCounts();

        // 5. Setup Filter Listeners
        btnAll.setOnClickListener(v -> loadRequests(btnAll, null));
        btnPending.setOnClickListener(v -> loadRequests(btnPending, "Pending"));
        btnProcessing.setOnClickListener(v -> loadRequests(btnProcessing, "Processing"));
        btnCompleted.setOnClickListener(v -> loadRequests(btnCompleted, "Completed"));

        // 6. Load "All" by default
        loadRequests(btnAll, null);
    }

    @SuppressLint("NotifyDataSetChanged")
    private void loadRequests(Button selectedButton, String statusFilter) {
        updateButtonStyles(selectedButton);
        requestList.clear();
        adapter.notifyDataSetChanged();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        // Filter to requests assigned to this employee's UID
        // (If you assign by email instead, change "assignedEmployeeId" to "assignedEmployeeEmail" and currentUser.getUid() to currentUser.getEmail())
        Query query = db.collection("service_requests")
                .whereEqualTo("assignedEmployeeId", currentUser.getUid());

        if (statusFilter != null) {
            query = query.whereEqualTo("status", statusFilter);
        }

        query.get().addOnSuccessListener(queryDocumentSnapshots -> {
            if (!queryDocumentSnapshots.isEmpty()) {
                for (DocumentSnapshot doc : queryDocumentSnapshots) {
                    Request req = doc.toObject(Request.class);
                    if (req != null) {
                        req.setRequestId(doc.getId()); // Store Firestore document ID for status updates
                        requestList.add(req);
                    }
                }
                adapter.notifyDataSetChanged();
            } else {
                Toast.makeText(this, "No assigned requests found", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error loading requests: " + e.getMessage(), Toast.LENGTH_SHORT).show()
        );
    }

    private void loadDashboardCounts() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;
        String uid = currentUser.getUid();

        // Active assigned tasks (Pending + Processing)
        db.collection("service_requests")
                .whereEqualTo("assignedEmployeeId", uid)
                .whereIn("status", Arrays.asList("Pending", "Processing"))
                .addSnapshotListener(this, (querySnapshot, error) -> {
                    if (error != null || querySnapshot == null) {
                        tvAssignedCount.setText("0");
                        return;
                    }
                    tvAssignedCount.setText(String.valueOf(querySnapshot.size()));
                });

        // Completed assigned tasks
        db.collection("service_requests")
                .whereEqualTo("assignedEmployeeId", uid)
                .whereEqualTo("status", "Completed")
                .addSnapshotListener(this, (querySnapshot, error) -> {
                    if (error != null || querySnapshot == null) {
                        tvCompletedCount.setText("0");
                        return;
                    }
                    tvCompletedCount.setText(String.valueOf(querySnapshot.size()));
                });
    }

    private void updateButtonStyles(Button selectedButton) {
        resetBtn(btnAll);
        resetBtn(btnPending);
        resetBtn(btnProcessing);
        resetBtn(btnCompleted);

        selectedButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#006064")));
        selectedButton.setTextColor(Color.WHITE);
    }

    private void resetBtn(Button btn) {
        btn.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
        btn.setTextColor(Color.BLACK);
    }

    private void setupHeader() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null && currentUser.getEmail() != null) {
            tvEmployeeName.setText(currentUser.getEmail());
        } else {
            tvEmployeeName.setText("Guest");
        }

        logout();

        btnNotification.setOnClickListener(v ->
                Toast.makeText(this, "No new notifications", Toast.LENGTH_SHORT).show()
        );
    }

    private void logout() {
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                // A. Sign out from Firebase
                mAuth.signOut();

                // B. Show message
                Toast.makeText(EmployeeDashboardActivity.this, "Logged Out Successfully", Toast.LENGTH_SHORT).show();

                // C. Redirect to Login Activity (Create a clean slate)
                Intent intent = new Intent(EmployeeDashboardActivity.this, LoginActivity.class);

                // This flag clears the back stack so the user cannot press "Back" to return to the dashboard
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                startActivity(intent);
                finish(); // Close current activity
            });
        }
    }
}
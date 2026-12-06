package com.kevin.aquaconnect;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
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

import java.util.ArrayList;

public class ManageEmployeesActivity extends AppCompatActivity {

    private ImageButton btnLogout, btnNotification;
    private TextView tvAdminName;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private RecyclerView recyclerView;
    private ManageEmployeeAdapter adapter;
    private ArrayList<Employee> employeeList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_employees);

        // 1. Init Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // 2. Init Header Views
        btnLogout = findViewById(R.id.logout_btn);
        btnNotification = findViewById(R.id.notification_btn);
        tvAdminName = findViewById(R.id.tvAdminName);

        // 3. Setup RecyclerView
        recyclerView = findViewById(R.id.recyclerEmployees);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        employeeList = new ArrayList<>();

        adapter = new ManageEmployeeAdapter(this, employeeList);
        recyclerView.setAdapter(adapter);

        // 4. Load Data
        setupHeader();
        loadEmployeesFromUsers();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void loadEmployeesFromUsers() {
        employeeList.clear();
        adapter.notifyDataSetChanged();

        // Query Users collection where role == "employee"
        db.collection("Users")
                .whereEqualTo("role", "employee")
                .get()
                .addOnSuccessListener(userSnapshots -> {
                    if (userSnapshots.isEmpty()) {
                        Toast.makeText(this, "No employees found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    for (DocumentSnapshot doc : userSnapshots) {
                        Employee emp = doc.toObject(Employee.class);
                        if (emp != null) {
                            emp.setDocId(doc.getId()); // Document ID in Users is the Auth UID
                            // Fallback if your Users doc uses "userName" or "Name" instead of "name"
                            if (emp.getName() == null) {
                                String altName = doc.getString("userName") != null
                                        ? doc.getString("userName")
                                        : doc.getString("Name");
                                emp.setName(altName != null ? altName : emp.getEmail());
                            }
                            employeeList.add(emp);
                        }
                    }

                    // Count Assigned and Completed requests from service_requests
                    loadRequestCounts();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error loading employees: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    @SuppressLint("NotifyDataSetChanged")
    private void loadRequestCounts() {
        db.collection("service_requests")
                .get()
                .addOnSuccessListener(reqSnapshots -> {
                    for (Employee emp : employeeList) {
                        long assignedCount = 0;
                        long completedCount = 0;
                        String uid = emp.getDocId();

                        for (DocumentSnapshot reqDoc : reqSnapshots) {
                            String assigneeId = reqDoc.getString("assignedEmployeeId");
                            String status = reqDoc.getString("status");

                            if (uid != null && uid.equals(assigneeId)) {
                                if ("Completed".equalsIgnoreCase(status)) {
                                    completedCount++;
                                } else {
                                    assignedCount++;
                                }
                            }
                        }

                        emp.setAssigned(assignedCount);
                        emp.setCompleted(completedCount);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> adapter.notifyDataSetChanged());
    }

    private void setupHeader() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null && currentUser.getEmail() != null) {
            tvAdminName.setText(currentUser.getEmail());
        } else {
            tvAdminName.setText("Guest");
        }

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(ManageEmployeesActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnNotification.setOnClickListener(v ->
                Toast.makeText(this, "No new notifications", Toast.LENGTH_SHORT).show()
        );
    }
}
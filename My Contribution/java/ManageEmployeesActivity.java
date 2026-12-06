
package com.s23010225.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class ManageEmployeesActivity extends AppCompatActivity {

    private TextView empId1, empReq1, empComp1;
    private TextView empId2, empReq2, empComp2;
    private TextView empId3, empReq3, empComp3;

    private ImageButton btnLogout, btnNotification;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_employees);

        db = FirebaseFirestore.getInstance();

        // Initialize Header Buttons
        btnLogout = findViewById(R.id.logout_btn);
        btnNotification = findViewById(R.id.notification_btn);

        // Initialize Employee Cards
        empId1 = findViewById(R.id.emp_id_1);
        empReq1 = findViewById(R.id.emp_req_1);
        empComp1 = findViewById(R.id.emp_comp_1);

        empId2 = findViewById(R.id.emp_id_2);
        empReq2 = findViewById(R.id.emp_req_2);
        empComp2 = findViewById(R.id.emp_comp_2);

        empId3 = findViewById(R.id.emp_id_3);
        empReq3 = findViewById(R.id.emp_req_3);
        empComp3 = findViewById(R.id.emp_comp_3);

        setupHeaderButtons();

        fetchEmployeeData();
    }

    private void fetchEmployeeData() {

        db.collection("Employees")
                .limit(3)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    if (!queryDocumentSnapshots.isEmpty()) {

                        List<DocumentSnapshot> list =
                                queryDocumentSnapshots.getDocuments();

                        if (list.size() > 0) {
                            updateCard(list.get(0),
                                    empId1, empReq1, empComp1);
                        }

                        if (list.size() > 1) {
                            updateCard(list.get(1),
                                    empId2, empReq2, empComp2);
                        }

                        if (list.size() > 2) {
                            updateCard(list.get(2),
                                    empId3, empReq3, empComp3);
                        }

                    } else {
                        Toast.makeText(
                                ManageEmployeesActivity.this,
                                "No employees found",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                })
                .addOnFailureListener(e -> {

                    String errorMessage = e.getMessage();

                    Toast.makeText(
                            ManageEmployeesActivity.this,
                            "Error loading employees: " + errorMessage,
                            Toast.LENGTH_LONG
                    ).show();

                    e.printStackTrace();
                });
    }

    private void updateCard(
            DocumentSnapshot doc,
            TextView idView,
            TextView reqView,
            TextView compView) {

        // Get employee information from Firestore
        String name = doc.getString("Name");

        Long assigned = doc.getLong("Assigned");

        Long completed = doc.getLong("Completed");

        // Display employee information
        idView.setText(name != null ? name : "Unknown");

        reqView.setText(
                "Assigned requests - " +
                        (assigned != null ? assigned : 0)
        );

        compView.setText(
                "Completed - " +
                        (completed != null ? completed : 0)
        );
    }

    private void setupHeaderButtons() {

        // Logout Button
        btnLogout.setOnClickListener(v -> {

            FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(
                    ManageEmployeesActivity.this,
                    MainActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);

            finish();
        });

        // Notification Button
        btnNotification.setOnClickListener(v ->

                Toast.makeText(
                        ManageEmployeesActivity.this,
                        "No new notifications",
                        Toast.LENGTH_SHORT
                ).show()
        );
    }
}

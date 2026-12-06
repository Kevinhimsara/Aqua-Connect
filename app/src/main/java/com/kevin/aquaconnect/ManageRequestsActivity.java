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

public class ManageRequestsActivity extends AppCompatActivity {

    private Button btnAll, btnAnnual, btnEmergency, btnUrgent, btnOther;
    private ImageButton btnLogout, btnNotification;
    private TextView tvAdminName; // Added Header TextView

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;   // Added FirebaseAuth

    private RecyclerView recyclerView;
    private AdminRequestAdapter adapter;
    private ArrayList<Request> requestList;

    @SuppressLint("NotifyDataSetChanged")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_requests);

        // 1. Init Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // 2. Init Views
        btnLogout = findViewById(R.id.logout_btn_req);
        btnNotification = findViewById(R.id.notification_btn_req);
        tvAdminName = findViewById(R.id.tvAdminName); // Connect Header

        btnAll = findViewById(R.id.btn_filter_all);
        btnAnnual = findViewById(R.id.btn_filter_annual);
        btnEmergency = findViewById(R.id.btn_filter_emergency);
        btnUrgent = findViewById(R.id.btn_filter_urgent);
        btnOther = findViewById(R.id.btn_filter_other);

        // 3. Setup RecyclerView
        recyclerView = findViewById(R.id.recyclerRequests);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        requestList = new ArrayList<>();

        adapter = new AdminRequestAdapter(this, requestList);
        recyclerView.setAdapter(adapter);

        // 4. Setup Header & Auth
        setupHeader();

        // 5. Setup Filter Listeners
        btnAll.setOnClickListener(v -> loadRequests(btnAll, null));
        btnAnnual.setOnClickListener(v -> loadRequests(btnAnnual, "Annual"));
        btnEmergency.setOnClickListener(v -> loadRequests(btnEmergency, "Emergency"));
        btnUrgent.setOnClickListener(v -> loadRequests(btnUrgent, "Urgent"));
        btnOther.setOnClickListener(v -> loadRequests(btnOther, "Other"));

        // 6. Load "All" by default
        loadRequests(btnAll, null);
    }

    private void loadRequests(Button selectedButton, String type) {
        updateButtonStyles(selectedButton);
        requestList.clear();
        adapter.notifyDataSetChanged();

        Query query;
        if (type == null) {
            // FIXED: Pointed to "service_requests" instead of "Requests"
            query = db.collection("service_requests");
        } else {
            query = db.collection("service_requests").whereEqualTo("serviceType", type);
        }

        query.get().addOnSuccessListener(queryDocumentSnapshots -> {
            if (!queryDocumentSnapshots.isEmpty()) {
                for (DocumentSnapshot doc : queryDocumentSnapshots) {
                    Request req = doc.toObject(Request.class);
                    if (req != null) {
                        requestList.add(req);
                    }
                }
                adapter.notifyDataSetChanged();
                Toast.makeText(this, "Found " + requestList.size() + " requests", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No requests found", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error loading data", Toast.LENGTH_SHORT).show()
        );
    }

    private void updateButtonStyles(Button selectedButton) {
        resetBtn(btnAll);
        resetBtn(btnAnnual);
        resetBtn(btnEmergency);
        resetBtn(btnUrgent);
        resetBtn(btnOther);

        selectedButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#006064")));
        selectedButton.setTextColor(Color.WHITE);
    }

    private void resetBtn(Button btn) {
        btn.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
        btn.setTextColor(Color.BLACK);
    }

    private void setupHeader() {
        // Set Admin Email in the Header
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null && currentUser.getEmail() != null) {
            if (tvAdminName != null) {
                tvAdminName.setText(currentUser.getEmail());
            }
        } else {
            if (tvAdminName != null) {
                tvAdminName.setText("Guest");
            }
        }

        // Setup Header Buttons
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(ManageRequestsActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnNotification.setOnClickListener(v ->
                Toast.makeText(this, "No new notifications", Toast.LENGTH_SHORT).show()
        );
    }
}
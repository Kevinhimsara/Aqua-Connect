package com.kevin.aquaconnect;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class RequestHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RequestAdapter adapter;
    private List<ServiceRequest> requestList;

    // Firestore & Auth Variables
    private FirebaseFirestore db;
    private FirebaseAuth mAuth; // Added Auth
    private CollectionReference requestsRef;

    private ImageButton ivLogout;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_history);

        // 2. Initialize Auth
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // 3. Robust Email Retrieval
        if (currentUser != null) {
            // Priority 1: Get from Auth
            email = currentUser.getEmail();
        } else {
            // Priority 2: Get from Intent (Fallback)
            email = getIntent().getStringExtra("USER_EMAIL");
        }

        // 4. Debugging: Print why it might close
        if (email == null) {
            Toast.makeText(this, "Error: Not Logged In. Cannot load history.", Toast.LENGTH_LONG).show();
            // We finish() here because we cannot query Firestore without an email
            finish();
            return;
        }

        // Initialize Views
        ivLogout = findViewById(R.id.ivLogout);
        recyclerView = findViewById(R.id.recyclerViewHistory);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        requestList = new ArrayList<>();
        adapter = new RequestAdapter(requestList);
        recyclerView.setAdapter(adapter);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();
        requestsRef = db.collection("service_requests");

        setupClickListeners();
        loadHistoryFromFirestore();
    }

    private void setupClickListeners() {
        if (ivLogout != null) {
            ivLogout.setOnClickListener(v -> finish());
        }
    }

    private void loadHistoryFromFirestore() {
        // Query: Get requests where 'userName' matches the logged-in email
        requestsRef.whereEqualTo("userName", email)
                .addSnapshotListener(this, (value, error) -> {

                    if (error != null) {
                        Toast.makeText(RequestHistoryActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        requestList.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            ServiceRequest request = doc.toObject(ServiceRequest.class);
                            requestList.add(request);
                        }

                        if (requestList.isEmpty()) {
                            Toast.makeText(RequestHistoryActivity.this, "No history found for: " + email, Toast.LENGTH_SHORT).show();
                        }

                        adapter.notifyDataSetChanged();
                    }
                });
    }
}

package com.s22010666.ManageRequestActivity;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;

public class ManageRequestsActivity extends AppCompatActivity {

    private Button btnAll, btnAnnual, btnEmergency, btnUrgent, btnOther;

    private ImageButton btnLogout, btnNotification;

    private FirebaseFirestore db;

    private RecyclerView recyclerView;

    private RequestAdapter adapter;

    private ArrayList<Request> requestList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_requests);

        db = FirebaseFirestore.getInstance();

        // 1. Initialize Header Buttons
        btnLogout = findViewById(R.id.logout_btn_req);
        btnNotification = findViewById(R.id.notification_btn_req);

        // 2. Initialize Filter Buttons
        btnAll = findViewById(R.id.btn_filter_all);
        btnAnnual = findViewById(R.id.btn_filter_annual);
        btnEmergency = findViewById(R.id.btn_filter_emergency);
        btnUrgent = findViewById(R.id.btn_filter_urgent);
        btnOther = findViewById(R.id.btn_filter_other);

        // 3. Initialize RecyclerView
        recyclerView = findViewById(R.id.recyclerRequests);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        requestList = new ArrayList<>();

        adapter = new RequestAdapter(this, requestList);

        recyclerView.setAdapter(adapter);

        // 4. Setup Header Buttons
        setupHeaderButtons();

        // 5. Setup Filter Listeners
        btnAll.setOnClickListener(v ->
                loadRequests(btnAll, null)
        );

        btnAnnual.setOnClickListener(v ->
                loadRequests(btnAnnual, "Annual")
        );

        btnEmergency.setOnClickListener(v ->
                loadRequests(btnEmergency, "Emergency")
        );

        btnUrgent.setOnClickListener(v ->
                loadRequests(btnUrgent, "Urgent")
        );

        btnOther.setOnClickListener(v ->
                loadRequests(btnOther, "Other")
        );

        // 6. Load All Requests by Default
        loadRequests(btnAll, null);
    }

    // ==========================================
    // LOAD REQUESTS FROM FIREBASE
    // ==========================================

    private void loadRequests(Button selectedButton, String type) {

        // Update selected filter button style
        updateButtonStyles(selectedButton);

        // Clear previous data
        requestList.clear();

        adapter.notifyDataSetChanged();

        // Create Firestore Query
        Query query;

        if (type == null) {

            // Load all requests
            query = db.collection("Requests");

        } else {

            // Load requests according to type
            query = db.collection("Requests")
                    .whereEqualTo("Type", type);
        }

        // Retrieve data from Firestore
        query.get()

                .addOnSuccessListener(queryDocumentSnapshots -> {

                    requestList.clear();

                    if (!queryDocumentSnapshots.isEmpty()) {

                        for (DocumentSnapshot doc :
                                queryDocumentSnapshots.getDocuments()) {

                            Request req = doc.toObject(Request.class);

                            if (req != null) {
                                requestList.add(req);
                            }
                        }

                        adapter.notifyDataSetChanged();

                        Toast.makeText(
                                ManageRequestsActivity.this,
                                "Found " + requestList.size() + " requests",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        adapter.notifyDataSetChanged();

                        Toast.makeText(
                                ManageRequestsActivity.this,
                                "No requests found",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })

                .addOnFailureListener(e -> {

                    // Display actual Firebase error
                    String errorMessage = e.getMessage();

                    Toast.makeText(
                            ManageRequestsActivity.this,
                            "Error loading data: " + errorMessage,
                            Toast.LENGTH_LONG
                    ).show();

                    // Print error in Logcat
                    e.printStackTrace();
                });
    }

    // ==========================================
    // UPDATE FILTER BUTTON STYLES
    // ==========================================

    private void updateButtonStyles(Button selectedButton) {

        resetBtn(btnAll);
        resetBtn(btnAnnual);
        resetBtn(btnEmergency);
        resetBtn(btnUrgent);
        resetBtn(btnOther);

        selectedButton.setBackgroundTintList(
                ColorStateList.valueOf(
                        Color.parseColor("#006064")
                )
        );

        selectedButton.setTextColor(Color.WHITE);
    }

    private void resetBtn(Button btn) {

        btn.setBackgroundTintList(
                ColorStateList.valueOf(Color.WHITE)
        );

        btn.setTextColor(Color.BLACK);
    }

    // ==========================================
    // HEADER BUTTONS
    // ==========================================

    private void setupHeaderButtons() {

        // Logout Button
        btnLogout.setOnClickListener(v -> {

            FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(
                    ManageRequestsActivity.this,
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
        btnNotification.setOnClickListener(v -> {

            Toast.makeText(
                    ManageRequestsActivity.this,
                    "No new notifications",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    // ==========================================
    // RECYCLER VIEW ADAPTER
    // ==========================================

    public class RequestAdapter extends
            RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {

        private Context context;

        private ArrayList<Request> list;

        public RequestAdapter(Context context, ArrayList<Request> list) {

            this.context = context;

            this.list = list;
        }

        @NonNull
        @Override
        public RequestViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent,
                int viewType) {

            View view = LayoutInflater.from(context).inflate(
                    R.layout.request_item,
                    parent,
                    false
            );

            return new RequestViewHolder(view);
        }

        @Override
        public void onBindViewHolder(
                @NonNull RequestViewHolder holder,
                int position) {

            Request req = list.get(position);

            // Display Request Type
            holder.tvType.setText(
                    req.getType() != null
                            ? req.getType()
                            : "Unknown"
            );

            // Display Customer Name
            holder.tvCustomer.setText(
                    req.getCustomer() != null
                            ? req.getCustomer()
                            : "Unknown Customer"
            );

            // Display Request Status
            holder.tvStatus.setText(
                    req.getStatus() != null
                            ? req.getStatus()
                            : "-"
            );
        }

        @Override
        public int getItemCount() {

            return list.size();
        }

        // ==========================================
        // VIEW HOLDER
        // ==========================================

        public class RequestViewHolder extends
                RecyclerView.ViewHolder {

            TextView tvType, tvCustomer, tvStatus;

            public RequestViewHolder(@NonNull View itemView) {

                super(itemView);

                tvType = itemView.findViewById(R.id.tvReqType);

                tvCustomer = itemView.findViewById(R.id.tvReqCustomer);

                tvStatus = itemView.findViewById(R.id.tvReqStatus);
            }
        }
    }
}
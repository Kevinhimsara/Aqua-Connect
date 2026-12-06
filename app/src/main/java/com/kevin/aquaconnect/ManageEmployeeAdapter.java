package com.kevin.aquaconnect;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ManageEmployeeAdapter extends RecyclerView.Adapter<ManageEmployeeAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<Employee> employeeList;
    private final FirebaseFirestore db;

    public ManageEmployeeAdapter(Context context, ArrayList<Employee> employeeList) {
        this.context = context;
        this.employeeList = employeeList;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_employee, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Employee emp = employeeList.get(position);

        String displayName = emp.getName() != null ? emp.getName() : "Unknown";
        long assignedCount = emp.getAssigned() != null ? emp.getAssigned() : 0L;
        long completedCount = emp.getCompleted() != null ? emp.getCompleted() : 0L;

        holder.tvName.setText(displayName);
        holder.tvAssigned.setText("Assigned requests - " + assignedCount);
        holder.tvCompleted.setText("Completed - " + completedCount);

        // Uses the Firestore User document ID (UID) of the selected employee
        String empDocId = emp.getDocId();

        holder.btnAssign.setOnClickListener(v ->
                showAssignRequestDialog(holder, emp, empDocId, displayName)
        );
    }

    private void showAssignRequestDialog(ViewHolder holder, Employee emp, String empDocId, String empName) {
        db.collection("service_requests")
                .whereEqualTo("status", "Pending")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<DocumentSnapshot> availableRequests = new ArrayList<>();
                    List<String> requestLabels = new ArrayList<>();

                    for (DocumentSnapshot reqDoc : querySnapshot.getDocuments()) {
                        String existingAssignee = reqDoc.getString("assignedEmployeeId");
                        if (existingAssignee == null || existingAssignee.trim().isEmpty()) {
                            availableRequests.add(reqDoc);

                            String serviceType = reqDoc.getString("serviceType");
                            String urgency = reqDoc.getString("urgency");
                            String address = reqDoc.getString("address");

                            String label = (serviceType != null ? serviceType : "Request")
                                    + " [" + (urgency != null ? urgency : "Normal") + "]"
                                    + (address != null ? " - " + address : "");
                            requestLabels.add(label);
                        }
                    }

                    if (availableRequests.isEmpty()) {
                        Toast.makeText(context, "No unassigned pending requests available", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    new AlertDialog.Builder(context)
                            .setTitle("Assign Request to " + empName)
                            .setItems(requestLabels.toArray(new String[0]), (dialog, which) -> {
                                DocumentSnapshot selectedRequest = availableRequests.get(which);
                                assignRequestToEmployee(holder, emp, selectedRequest.getId(), empDocId, empName);
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(context, "Failed to load requests: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void assignRequestToEmployee(ViewHolder holder, Employee emp, String requestId, String empDocId, String empName) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("assignedEmployeeId", empDocId);
        updates.put("assignedEmployeeName", empName);

        db.collection("service_requests")
                .document(requestId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    long current = emp.getAssigned() != null ? emp.getAssigned() : 0L;
                    emp.setAssigned(current + 1);
                    int pos = holder.getAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        notifyItemChanged(pos);
                    }
                    Toast.makeText(context, "Assigned to " + empName, Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(context, "Assignment failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    @Override
    public int getItemCount() {
        return employeeList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAssigned, tvCompleted;
        Button btnAssign;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemEmpName);
            tvAssigned = itemView.findViewById(R.id.tvItemEmpAssigned);
            tvCompleted = itemView.findViewById(R.id.tvItemEmpCompleted);
            btnAssign = itemView.findViewById(R.id.btnItemAssign);
        }
    }
}
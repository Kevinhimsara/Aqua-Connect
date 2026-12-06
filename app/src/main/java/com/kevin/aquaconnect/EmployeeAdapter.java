package com.kevin.aquaconnect;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder> {

    private Context context;
    private ArrayList<Request> requestList;
    private FirebaseFirestore db;

    public EmployeeAdapter(Context context, ArrayList<Request> requestList) {
        this.context = context;
        this.requestList = requestList;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public EmployeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_employee_request, parent, false);
        return new EmployeeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmployeeViewHolder holder, int position) {
        Request req = requestList.get(position);

        String serviceType = req.getType() != null ? req.getType() : "Service Request";
        String urgency = req.getUrgency() != null ? req.getUrgency() : "Normal";
        String description = req.getDescription() != null ? req.getDescription() : "No description provided.";
        String address = req.getAddress() != null ? req.getAddress() : "No address provided.";
        String status = req.getStatus() != null ? req.getStatus() : "Pending";

        holder.tvServiceType.setText(serviceType);
        holder.tvUrgency.setText("Urgency: " + urgency);
        holder.tvDescription.setText(description);
        holder.tvAddress.setText(address);
        holder.tvStatus.setText(status);

        // Update status badge color and button label
        if ("Pending".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(Color.parseColor("#E65100"));
            holder.btnUpdateStatus.setEnabled(true);
            holder.btnUpdateStatus.setText("Start Processing");
        } else if ("Processing".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(Color.parseColor("#006064"));
            holder.btnUpdateStatus.setEnabled(true);
            holder.btnUpdateStatus.setText("Mark Completed");
        } else {
            holder.tvStatus.setTextColor(Color.parseColor("#2E7D32"));
            holder.btnUpdateStatus.setEnabled(false);
            holder.btnUpdateStatus.setText("Completed");
        }

        // Open Google Maps for the customer's address
        holder.btnOpenMaps.setOnClickListener(v -> {
            if (address.equals("No address provided.") || address.trim().isEmpty()) {
                Toast.makeText(context, "No valid address available", Toast.LENGTH_SHORT).show();
                return;
            }
            Uri mapUri = Uri.parse("geo:0,0?q=" + Uri.encode(address));
            context.startActivity(new Intent(Intent.ACTION_VIEW, mapUri));
        });

        // Open attached photo (Base64 dialog or web URL)
        holder.btnViewPhoto.setOnClickListener(v -> {
            String photoUrl = req.getPhotoUrl();
            if (photoUrl == null || photoUrl.trim().isEmpty()) {
                Toast.makeText(context, "No Photos attached", Toast.LENGTH_SHORT).show();
                return;
            }

            if (photoUrl.startsWith("http://") || photoUrl.startsWith("https://")) {
                try {
                    context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(photoUrl)));
                } catch (Exception e) {
                    Toast.makeText(context, "Unable to open photo", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Decode Base64 string and display it in a popup dialog
                try {
                    byte[] decodedBytes = Base64.decode(photoUrl, Base64.DEFAULT);
                    Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);

                    if (bitmap != null) {
                        ImageView imageView = new ImageView(context);
                        imageView.setImageBitmap(bitmap);
                        imageView.setAdjustViewBounds(true);
                        imageView.setPadding(24, 24, 24, 24);

                        new AlertDialog.Builder(context)
                                .setTitle("Customer Photo")
                                .setView(imageView)
                                .setPositiveButton("Close", null)
                                .show();
                    } else {
                        Toast.makeText(context, "Invalid image data", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(context, "Unable to load photo", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Advance status in Firestore: Pending -> Processing -> Completed
        holder.btnUpdateStatus.setOnClickListener(v -> {
            String docId = req.getRequestId();
            if (docId == null || docId.isEmpty()) {
                Toast.makeText(context, "Missing request ID", Toast.LENGTH_SHORT).show();
                return;
            }

            String nextStatus;
            if ("Pending".equalsIgnoreCase(status)) {
                nextStatus = "Processing";
            } else if ("Processing".equalsIgnoreCase(status)) {
                nextStatus = "Completed";
            } else {
                return;
            }

            holder.btnUpdateStatus.setEnabled(false);

            db.collection("service_requests")
                    .document(docId)
                    .update("status", nextStatus)
                    .addOnSuccessListener(aVoid -> {
                        req.setStatus(nextStatus);
                        int currentPos = holder.getAdapterPosition();
                        if (currentPos != RecyclerView.NO_POSITION) {
                            notifyItemChanged(currentPos);
                        }
                        Toast.makeText(context, "Status updated to " + nextStatus, Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        holder.btnUpdateStatus.setEnabled(true);
                        Toast.makeText(context, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    static class EmployeeViewHolder extends RecyclerView.ViewHolder {
        TextView tvServiceType, tvStatus, tvUrgency, tvDescription, tvAddress;
        ImageView btnOpenMaps;
        Button btnViewPhoto, btnUpdateStatus;

        public EmployeeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvServiceType = itemView.findViewById(R.id.tvItemServiceType);
            tvStatus = itemView.findViewById(R.id.tvItemStatus);
            tvUrgency = itemView.findViewById(R.id.tvItemUrgency);
            tvDescription = itemView.findViewById(R.id.tvItemDescription);
            tvAddress = itemView.findViewById(R.id.tvItemAddress);
            btnOpenMaps = itemView.findViewById(R.id.btnItemOpenMaps);
            btnViewPhoto = itemView.findViewById(R.id.btnItemViewPhoto);
            btnUpdateStatus = itemView.findViewById(R.id.btnItemUpdateStatus);
        }
    }
}
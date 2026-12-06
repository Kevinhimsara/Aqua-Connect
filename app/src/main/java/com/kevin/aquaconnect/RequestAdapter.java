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

import java.util.List;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {

    private final List<ServiceRequest> requestList;

    public RequestAdapter(List<ServiceRequest> requestList) {
        this.requestList = requestList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_customer_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ServiceRequest req = requestList.get(position);
        Context context = holder.itemView.getContext();

        String serviceType = req.getServiceType() != null ? req.getServiceType() : "Service Request";
        String status = req.getStatus() != null ? req.getStatus() : "Pending";
        String urgency = req.getUrgency() != null ? req.getUrgency() : "Normal";
        String description = req.getDescription() != null ? req.getDescription() : "No description provided.";
        String address = req.getAddress() != null ? req.getAddress() : "No address provided.";

        holder.tvReqType.setText(serviceType);
        holder.tvReqStatus.setText(status);
        holder.tvReqUrgency.setText("Urgency: " + urgency);
        holder.tvReqDescription.setText(description);
        holder.tvReqAddress.setText("Address: " + address);

        if ("Pending".equalsIgnoreCase(status)) {
            holder.tvReqStatus.setTextColor(Color.parseColor("#E65100"));
        } else if ("Processing".equalsIgnoreCase(status)) {
            holder.tvReqStatus.setTextColor(Color.parseColor("#006064"));
        } else {
            holder.tvReqStatus.setTextColor(Color.parseColor("#2E7D32"));
        }

        holder.btnReqViewPhoto.setOnClickListener(v -> {
            String photoUrl = req.getPhotoUrl();
            if (photoUrl == null || photoUrl.trim().isEmpty()) {
                Toast.makeText(context, "No photo attached to this request", Toast.LENGTH_SHORT).show();
                return;
            }

            if (photoUrl.startsWith("http://") || photoUrl.startsWith("https://")) {
                try {
                    context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(photoUrl)));
                } catch (Exception e) {
                    Toast.makeText(context, "Unable to open photo", Toast.LENGTH_SHORT).show();
                }
            } else {
                try {
                    byte[] decodedBytes = Base64.decode(photoUrl, Base64.DEFAULT);
                    Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);

                    if (bitmap != null) {
                        ImageView imageView = new ImageView(context);
                        imageView.setImageBitmap(bitmap);
                        imageView.setAdjustViewBounds(true);
                        imageView.setPadding(24, 24, 24, 24);

                        new AlertDialog.Builder(context)
                                .setTitle("Attached Photo")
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
    }

    @Override
    public int getItemCount() {
        return requestList != null ? requestList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvReqType, tvReqStatus, tvReqUrgency, tvReqDescription, tvReqAddress;
        Button btnReqViewPhoto;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvReqType = itemView.findViewById(R.id.tvReqType);
            tvReqStatus = itemView.findViewById(R.id.tvReqStatus);
            tvReqUrgency = itemView.findViewById(R.id.tvReqUrgency);
            tvReqDescription = itemView.findViewById(R.id.tvReqDescription);
            tvReqAddress = itemView.findViewById(R.id.tvReqAddress);
            btnReqViewPhoto = itemView.findViewById(R.id.btnReqViewPhoto);
        }
    }
}
package com.s22010666.ManageRequestActivity;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {

    private Context context;
    private ArrayList<Request> requestList;

    public RequestAdapter(Context context, ArrayList<Request> requestList) {
        this.context = context;
        this.requestList = requestList;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.request_item, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        Request req = requestList.get(position);

        // Bind existing data
        holder.tvType.setText(req.getType() != null ? req.getType() : "Unknown Priority");
        holder.tvCustomer.setText(req.getCustomer() != null ? req.getCustomer() : "Unknown Customer");
        holder.tvStatus.setText(req.getStatus() != null ? req.getStatus() : "-");

        // --- NEW CODE: Bind Job Type ---
        holder.tvJobType.setText(req.getJobType() != null ? req.getJobType() : "General Task");
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvCustomer, tvStatus, tvJobType; // Added tvJobType

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvReqType);
            tvCustomer = itemView.findViewById(R.id.tvReqCustomer);
            tvStatus = itemView.findViewById(R.id.tvReqStatus);

            // --- Find the new ID ---
            tvJobType = itemView.findViewById(R.id.tvJobType);
        }
    }
}
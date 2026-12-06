
package com.kevin.aquaconnect;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class AdminRequestAdapter extends RecyclerView.Adapter<AdminRequestAdapter.RequestViewHolder> {

    private Context context;
    private ArrayList<Request> list;

    // Constructor
    public AdminRequestAdapter(Context context, ArrayList<Request> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.request_item, parent, false);

        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {

        Request req = list.get(position);

        if (req != null) {
            holder.tvType.setText(
                    req.getType() != null ? req.getType() : "Unknown"
            );

            holder.tvCustomer.setVisibility(View.VISIBLE);
            holder.tvCustomer.setText(
                    req.getCustomer() != null ? req.getCustomer() : "Unknown Customer"
            );

            holder.tvStatus.setText(
                    req.getStatus() != null ? req.getStatus() : "-"
            );
        }
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    // Static ViewHolder
    public static class RequestViewHolder extends RecyclerView.ViewHolder {

        TextView tvType, tvCustomer, tvStatus;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);

            tvType = itemView.findViewById(R.id.tvReqType);
            tvCustomer = itemView.findViewById(R.id.tvReqCustomer);
            tvStatus = itemView.findViewById(R.id.tvReqStatus);
        }
    }
}

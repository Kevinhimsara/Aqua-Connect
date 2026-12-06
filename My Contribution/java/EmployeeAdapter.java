package com.s23010225.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder> {

    private Context context;
    private ArrayList<Employee> employeeList;

    public EmployeeAdapter(Context context, ArrayList<Employee> employeeList) {
        this.context = context;
        this.employeeList = employeeList;
    }

    @NonNull
    @Override
    public EmployeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // This links to your XML file
        View view = LayoutInflater.from(context).inflate(R.layout.employee_item, parent, false);
        return new EmployeeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmployeeViewHolder holder, int position) {
        Employee emp = employeeList.get(position);

        // Set the text to match your design exactly
        holder.tvName.setText(emp.getName());
        holder.tvAssigned.setText("Assigned requests - " + emp.getAssigned());
        holder.tvCompleted.setText("Completed - " + emp.getCompleted());
    }

    @Override
    public int getItemCount() {
        return employeeList.size();
    }

    // --- FIX IS BELOW ---
    static class EmployeeViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAssigned, tvCompleted;

        public EmployeeViewHolder(@NonNull View itemView) {
            super(itemView);

            // These IDs must match exactly what is in employee_item.xml
            tvName = itemView.findViewById(R.id.tvEmpID);          // Changed from tvEmployeeName
            tvAssigned = itemView.findViewById(R.id.tvEmpAssigned); // Changed from tvAssignedCount
            tvCompleted = itemView.findViewById(R.id.tvEmpCompleted); // Changed from tvCompletedCount
        }
    }
}
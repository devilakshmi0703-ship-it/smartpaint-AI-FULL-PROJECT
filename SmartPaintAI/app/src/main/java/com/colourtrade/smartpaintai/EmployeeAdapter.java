package com.colourtrade.smartpaintai;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.Employee;
import com.google.android.material.chip.Chip;

import java.util.List;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.ViewHolder> {

    public interface OnEmployeeClickListener {
        void onClick(Employee employee);
        void onLongClick(Employee employee);
    }

    private List<Employee> employeeList;
    private OnEmployeeClickListener listener;

    public EmployeeAdapter(List<Employee> employeeList) {
        this.employeeList = employeeList;
    }

    public EmployeeAdapter(List<Employee> employeeList, OnEmployeeClickListener listener) {
        this.employeeList = employeeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_employee, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Employee employee = employeeList.get(position);
        holder.tvName.setText(employee.getName());
        String roleLine = employee.getRole();
        if (!employee.getPhone().isEmpty()) roleLine += " • " + employee.getPhone();
        holder.tvRole.setText(roleLine);
        holder.chipStatus.setText(employee.getStatus());

        if ("Present".equalsIgnoreCase(employee.getStatus()) || "Active".equalsIgnoreCase(employee.getStatus())) {
            holder.chipStatus.setChipBackgroundColorResource(R.color.colorSuccess);
            holder.chipStatus.setTextColor(0xFFFFFFFF);
        } else if ("On Leave".equalsIgnoreCase(employee.getStatus())) {
            holder.chipStatus.setChipBackgroundColorResource(R.color.colorWarning);
            holder.chipStatus.setTextColor(0xFFFFFFFF);
        } else {
            holder.chipStatus.setChipBackgroundColorResource(R.color.colorTextSecondary);
            holder.chipStatus.setTextColor(0xFFFFFFFF);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(employee);
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onLongClick(employee);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return employeeList.size();
    }

    public void updateData(List<Employee> newList) {
        this.employeeList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRole;
        Chip chipStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvEmployeeName);
            tvRole = itemView.findViewById(R.id.tvEmployeeRole);
            chipStatus = itemView.findViewById(R.id.chipStatus);
        }
    }
}

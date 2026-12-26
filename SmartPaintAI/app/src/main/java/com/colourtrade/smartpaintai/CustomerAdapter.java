package com.colourtrade.smartpaintai;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.Customer;

import java.util.ArrayList;
import java.util.List;

public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.CustomerViewHolder> {

    private List<Customer> customerList;
    private List<Customer> fullList;
    private OnCustomerClickListener listener;

    public interface OnCustomerClickListener {
        void onClick(Customer customer);
        void onLongClick(Customer customer);
    }

    public CustomerAdapter(List<Customer> customerList, OnCustomerClickListener listener) {
        this.customerList = customerList;
        this.listener = listener;
        this.fullList = new ArrayList<>(customerList);
    }

    public void updateData(List<Customer> newList) {
        this.customerList = newList;
        this.fullList = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_customer, parent, false);
        return new CustomerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CustomerViewHolder holder, int position) {
        Customer customer = customerList.get(position);
        holder.tvName.setText(customer.getName());
        holder.tvPhone.setText(customer.getPhone());
        holder.tvPoints.setText(String.valueOf(customer.getPoints()));

        holder.itemView.setOnClickListener(v -> listener.onClick(customer));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(customer);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return customerList.size();
    }

    /**
     * Search Logic: Filters the list by Name or Phone Number
     */
    public void filter(String text) {
        List<Customer> filteredList = new ArrayList<>();
        if (text.isEmpty()) {
            filteredList.addAll(fullList);
        } else {
            String query = text.toLowerCase().trim();
            for (Customer customer : fullList) {
                if (customer.getName().toLowerCase().contains(query) ||
                        customer.getPhone().contains(query)) {
                    filteredList.add(customer);
                }
            }
        }
        this.customerList = filteredList;
        notifyDataSetChanged();
    }

    static class CustomerViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPhone, tvPoints;

        public CustomerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCustomerName);
            tvPhone = itemView.findViewById(R.id.tvCustomerPhone);
            tvPoints = itemView.findViewById(R.id.tvCustomerPoints);
        }
    }
}
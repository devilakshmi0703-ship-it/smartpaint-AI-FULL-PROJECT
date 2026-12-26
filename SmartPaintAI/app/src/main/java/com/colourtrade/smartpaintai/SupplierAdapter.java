package com.colourtrade.smartpaintai;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.Supplier;

import java.util.List;

public class SupplierAdapter extends RecyclerView.Adapter<SupplierAdapter.ViewHolder> {

    public interface OnSupplierClickListener {
        void onClick(Supplier supplier);
        void onLongClick(Supplier supplier);
    }

    private List<Supplier> supplierList;
    private OnSupplierClickListener listener;

    public SupplierAdapter(List<Supplier> supplierList) {
        this.supplierList = supplierList;
    }

    public SupplierAdapter(List<Supplier> supplierList, OnSupplierClickListener listener) {
        this.supplierList = supplierList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_supplier, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Supplier supplier = supplierList.get(position);
        String title = supplier.getCompany().isEmpty() ? supplier.getName() : supplier.getName() + " (" + supplier.getCompany() + ")";
        holder.tvName.setText(title);
        holder.tvContact.setText(supplier.getContact() + " • " + supplier.getCategory());

        holder.btnCall.setOnClickListener(v -> {
            String phone = supplier.getContact() != null ? supplier.getContact().trim() : "";
            if (phone.isEmpty()) {
                Toast.makeText(v.getContext(), "No phone number available", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
            v.getContext().startActivity(dial);
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(supplier);
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onLongClick(supplier);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return supplierList.size();
    }

    public void updateData(List<Supplier> newList) {
        this.supplierList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvContact;
        ImageButton btnCall;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvSupplierName);
            tvContact = itemView.findViewById(R.id.tvSupplierContact);
            btnCall = itemView.findViewById(R.id.btnCallSupplier);
        }
    }
}

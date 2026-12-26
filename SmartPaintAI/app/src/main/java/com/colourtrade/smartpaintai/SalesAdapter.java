package com.colourtrade.smartpaintai;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.Sale;

import java.util.List;

public class SalesAdapter extends RecyclerView.Adapter<SalesAdapter.SaleViewHolder> {

    private List<Sale> salesList;

    public SalesAdapter(List<Sale> salesList) {
        this.salesList = salesList;
    }

    @NonNull
    @Override
    public SaleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sale, parent, false);
        return new SaleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SaleViewHolder holder, int position) {
        Sale sale = salesList.get(position);
        holder.tvItemName.setText(sale.getItemName());
        holder.tvDetails.setText("Qty: " + sale.getQuantity() + " | Date: " + sale.getDate());
        holder.tvAmount.setText(String.format("₹ %.2f", sale.getTotalPrice()));
    }

    @Override
    public int getItemCount() {
        return salesList.size();
    }

    static class SaleViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemName, tvDetails, tvAmount;

        public SaleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemName = itemView.findViewById(R.id.tvSaleItemName);
            tvDetails = itemView.findViewById(R.id.tvSaleDetails);
            tvAmount = itemView.findViewById(R.id.tvSaleAmount);
        }
    }
}
package com.colourtrade.smartpaintai;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.Sale;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private List<Sale> saleList;

    public OrderAdapter(List<Sale> saleList) {
        this.saleList = saleList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Sale sale = saleList.get(position);
        holder.tvBillId.setText("Bill #" + sale.getId());
        holder.tvItemName.setText("Item: " + sale.getItemName() + " (x" + sale.getQuantity() + ")");
        holder.tvDate.setText(sale.getDate());
        holder.tvAmount.setText(String.format("₹ %.2f", sale.getTotalPrice()));
    }

    @Override
    public int getItemCount() {
        return saleList.size();
    }

    public void updateData(List<Sale> newList) {
        this.saleList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBillId, tvItemName, tvDate, tvAmount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBillId = itemView.findViewById(R.id.tvOrderBillId);
            tvItemName = itemView.findViewById(R.id.tvOrderItemName);
            tvDate = itemView.findViewById(R.id.tvOrderDate);
            tvAmount = itemView.findViewById(R.id.tvOrderAmount);
        }
    }
}

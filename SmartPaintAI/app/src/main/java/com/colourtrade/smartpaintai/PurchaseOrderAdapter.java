package com.colourtrade.smartpaintai;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.PurchaseOrder;

import java.util.List;
import java.util.Locale;

public class PurchaseOrderAdapter extends RecyclerView.Adapter<PurchaseOrderAdapter.OrderViewHolder> {

    public interface OnOrderClickListener {
        void onClick(PurchaseOrder order);
        void onLongClick(PurchaseOrder order);
    }

    private List<PurchaseOrder> orderList;
    private OnOrderClickListener listener;

    public PurchaseOrderAdapter(List<PurchaseOrder> orderList) {
        this.orderList = orderList;
    }

    public PurchaseOrderAdapter(List<PurchaseOrder> orderList, OnOrderClickListener listener) {
        this.orderList = orderList;
        this.listener = listener;
    }

    public void updateData(List<PurchaseOrder> newList) {
        this.orderList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_purchase_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        PurchaseOrder order = orderList.get(position);
        holder.tvSupplier.setText(order.getSupplierName());
        holder.tvItem.setText(order.getItemName() + " (×" + order.getQuantity() + ")");
        holder.tvCost.setText(String.format(Locale.getDefault(), "₹ %.2f", order.getTotalCost()));
        holder.tvDate.setText("Date: " + order.getOrderDate());
        holder.tvStatus.setText(order.getStatus());

        int statusColor = "Received".equalsIgnoreCase(order.getStatus())
                ? ContextCompat.getColor(holder.itemView.getContext(), R.color.colorSuccess)
                : ("Cancelled".equalsIgnoreCase(order.getStatus())
                ? ContextCompat.getColor(holder.itemView.getContext(), R.color.colorError)
                : ContextCompat.getColor(holder.itemView.getContext(), R.color.colorWarning));
        holder.tvStatus.setTextColor(statusColor);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(order);
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onLongClick(order);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvSupplier, tvItem, tvCost, tvDate, tvStatus;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSupplier = itemView.findViewById(R.id.tvOrderSupplier);
            tvItem = itemView.findViewById(R.id.tvOrderItem);
            tvCost = itemView.findViewById(R.id.tvOrderCost);
            tvDate = itemView.findViewById(R.id.tvOrderDate);
            tvStatus = itemView.findViewById(R.id.tvOrderStatus);
        }
    }
}

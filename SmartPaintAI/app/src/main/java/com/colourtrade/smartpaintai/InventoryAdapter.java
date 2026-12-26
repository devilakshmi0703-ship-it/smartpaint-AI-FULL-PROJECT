package com.colourtrade.smartpaintai;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.ViewHolder> {

    private List<Item> list;
    private List<Item> fullList;
    private final OnItemClickListener listener;
    private String activeFilter = "all";
    private String activeQuery = "";

    public interface OnItemClickListener {
        void onClick(Item item);
        void onLongClick(Item item);
    }

    public InventoryAdapter(List<Item> list, OnItemClickListener listener) {
        this.list = list;
        this.listener = listener;
        this.fullList = new ArrayList<>(list);
    }

    public void updateData(List<Item> newList) {
        this.fullList = new ArrayList<>(newList);
        applyFilters();
    }

    public void setFilterType(String filterType) {
        this.activeFilter = filterType != null ? filterType.toLowerCase(Locale.ROOT) : "all";
        applyFilters();
    }

    public void filter(String text) {
        this.activeQuery = text != null ? text.toLowerCase(Locale.ROOT).trim() : "";
        applyFilters();
    }

    private void applyFilters() {
        List<Item> filtered = new ArrayList<>();
        for (Item item : fullList) {
            boolean matchesType;
            switch (activeFilter) {
                case "low":
                    matchesType = item.isLowStock();
                    break;
                case "out":
                    matchesType = item.isOutOfStock();
                    break;
                case "interior":
                case "exterior":
                case "primer":
                    matchesType = item.getCategory().equalsIgnoreCase(activeFilter);
                    break;
                default:
                    matchesType = true;
            }
            if (!matchesType) continue;

            if (activeQuery.isEmpty()) {
                filtered.add(item);
            } else {
                String haystack = (item.getName() + " " + item.getBrand() + " " +
                        item.getColor() + " " + item.getColorCode() + " " + item.getCategory())
                        .toLowerCase(Locale.ROOT);
                if (haystack.contains(activeQuery)) {
                    filtered.add(item);
                }
            }
        }
        this.list = filtered;
        notifyDataSetChanged();
    }

    public int getFilteredCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, color, price, qty, badge;
        View colorIndicator;

        public ViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.txtName);
            color = itemView.findViewById(R.id.txtColor);
            price = itemView.findViewById(R.id.txtPrice);
            qty = itemView.findViewById(R.id.txtQty);
            badge = itemView.findViewById(R.id.txtStockBadge);
            colorIndicator = itemView.findViewById(R.id.colorIndicator);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Item item = list.get(position);
        String brandPrefix = item.getBrand().isEmpty() ? "" : item.getBrand() + " - ";
        holder.name.setText(brandPrefix + item.getName());
        holder.color.setText(item.getColor() + " • " + item.getPaintSize() + " • " + item.getCategory());
        holder.price.setText(String.format(Locale.getDefault(), "₹ %.2f", item.getPrice()));
        holder.qty.setText(String.valueOf(item.getQuantity()));

        int swatchColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.colorPrimary);
        try {
            swatchColor = Color.parseColor(item.getColorCode());
        } catch (Exception ignored) {
        }
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(swatchColor);
        circle.setStroke(2, Color.LTGRAY);
        holder.colorIndicator.setBackground(circle);

        if (item.isOutOfStock()) {
            holder.badge.setVisibility(View.VISIBLE);
            holder.badge.setText("OUT OF STOCK");
            holder.badge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.colorError));
        } else if (item.isLowStock()) {
            holder.badge.setVisibility(View.VISIBLE);
            holder.badge.setText("LOW STOCK");
            holder.badge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.colorWarning));
        } else {
            holder.badge.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> listener.onClick(item));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(item);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}

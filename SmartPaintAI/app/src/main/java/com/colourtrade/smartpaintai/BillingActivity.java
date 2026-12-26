package com.colourtrade.smartpaintai;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.colourtrade.smartpaintai.model.BillItem;
import com.colourtrade.smartpaintai.model.Customer;
import com.colourtrade.smartpaintai.model.Item;
import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.colourtrade.smartpaintai.util.PdfExportHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BillingActivity extends AppCompatActivity {

    private AutoCompleteTextView customerSpinner, itemSpinner, paymentSpinner;
    private TextInputEditText etQuantity, etDiscountPercent;
    private TextView tvSubtotal, tvDiscount, tvGstLabel, tvGST, tvTotal, tvCartHeader;
    private LinearLayout cartContainer;

    private DBHelper dbHelper;
    private ApiService apiService;
    private List<Item> inventoryItems = new ArrayList<>();
    private List<Customer> customers = new ArrayList<>();
    private final List<BillItem> cart = new ArrayList<>();

    private Item selectedItem = null;
    private Customer selectedCustomer = null;
    private double gstPercent = 18.0;

    private final String[] paymentMethods = {"Cash", "UPI", "Card", "Bank Transfer", "Credit"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_billing);

        Toolbar toolbar = findViewById(R.id.toolbarBilling);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        SharedPreferences prefs = getSharedPreferences(SmartPaintApp.PREF_SETTINGS, MODE_PRIVATE);
        try {
            gstPercent = Double.parseDouble(prefs.getString("gst_percentage", "18"));
        } catch (Exception ignored) {
            gstPercent = 18.0;
        }

        dbHelper = new DBHelper(this);
        apiService = RetrofitClient.getClient(this).create(ApiService.class);

        customerSpinner = findViewById(R.id.autoCompleteCustomer);
        itemSpinner = findViewById(R.id.autoCompleteItem);
        paymentSpinner = findViewById(R.id.actvPaymentMethod);
        etQuantity = findViewById(R.id.etQuantity);
        etDiscountPercent = findViewById(R.id.etDiscountPercent);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvDiscount = findViewById(R.id.tvDiscount);
        tvGstLabel = findViewById(R.id.tvGstLabel);
        tvGST = findViewById(R.id.tvGST);
        tvTotal = findViewById(R.id.tvTotal);
        tvCartHeader = findViewById(R.id.tvCartHeader);
        cartContainer = findViewById(R.id.cartContainer);

        tvGstLabel.setText(String.format(Locale.getDefault(), "GST (%.1f%%)", gstPercent));
        paymentSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, paymentMethods));

        MaterialButton btnAddToCart = findViewById(R.id.btnAddToCart);
        MaterialButton btnGenerateBill = findViewById(R.id.btnGenerateBill);
        MaterialButton btnViewBills = findViewById(R.id.btnViewBills);

        loadCustomers();
        loadInventory();

        customerSpinner.setOnItemClickListener((parent, view, position, id) -> {
            if (position == 0) {
                selectedCustomer = null;
            } else {
                selectedCustomer = customers.get(position - 1);
            }
        });

        itemSpinner.setOnItemClickListener((parent, view, position, id) ->
                selectedItem = inventoryItems.get(position));

        etDiscountPercent.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { calculateTotals(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnAddToCart.setOnClickListener(v -> addSelectedItemToCart());
        btnGenerateBill.setOnClickListener(v -> processTransaction());
        btnViewBills.setOnClickListener(v -> startActivity(new Intent(this, OrderHistoryActivity.class)));
    }

    private void loadCustomers() {
        customers = dbHelper.getAllCustomersList();
        bindCustomerSpinner();
        apiService.getCustomers().enqueue(new Callback<ApiResponse<List<Customer>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Customer>>> call, @NonNull Response<ApiResponse<List<Customer>>> response) {
                if (response.isSuccessful() && response.body() != null
                        && "success".equals(response.body().getStatus())
                        && response.body().getData() != null) {
                    for (Customer c : response.body().getData()) dbHelper.upsertCustomerFromApi(c);
                    customers = dbHelper.getAllCustomersList();
                    bindCustomerSpinner();
                }
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<List<Customer>>> call, @NonNull Throwable t) {}
        });
    }

    private void bindCustomerSpinner() {
        List<String> names = new ArrayList<>();
        names.add("Walk-in Customer");
        for (Customer c : customers) {
            names.add(c.getName() + " (" + c.getPhone() + ")");
        }
        customerSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
    }

    private void loadInventory() {
        inventoryItems = dbHelper.getAllItemsList();
        bindItemSpinner();
        apiService.getProducts().enqueue(new Callback<ApiResponse<List<Item>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Item>>> call, @NonNull Response<ApiResponse<List<Item>>> response) {
                if (response.isSuccessful() && response.body() != null
                        && "success".equals(response.body().getStatus())
                        && response.body().getData() != null) {
                    for (Item it : response.body().getData()) dbHelper.upsertItemFromApi(it);
                    inventoryItems = dbHelper.getAllItemsList();
                    bindItemSpinner();
                }
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<List<Item>>> call, @NonNull Throwable t) {}
        });
    }

    private void bindItemSpinner() {
        List<String> labels = new ArrayList<>();
        for (Item item : inventoryItems) {
            labels.add(String.format(Locale.getDefault(), "%s (%s) • ₹%.0f • %d left",
                    item.getName(), item.getColor(), item.getPrice(), item.getQuantity()));
        }
        itemSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels));
    }

    private void addSelectedItemToCart() {
        if (selectedItem == null) {
            Toast.makeText(this, "Please select a paint product", Toast.LENGTH_SHORT).show();
            return;
        }
        String qtyStr = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";
        if (TextUtils.isEmpty(qtyStr)) {
            Toast.makeText(this, "Enter quantity", Toast.LENGTH_SHORT).show();
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(qtyStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid quantity", Toast.LENGTH_SHORT).show();
            return;
        }
        if (qty <= 0) {
            Toast.makeText(this, "Quantity must be at least 1", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check existing quantity in cart for same product
        BillItem existing = null;
        for (BillItem bi : cart) {
            if (bi.getItemId() == selectedItem.getId()) {
                existing = bi;
                break;
            }
        }
        int requestedTotal = qty + (existing != null ? existing.getQuantity() : 0);
        if (requestedTotal > selectedItem.getQuantity()) {
            Toast.makeText(this, "Insufficient stock! Available: " + selectedItem.getQuantity(), Toast.LENGTH_LONG).show();
            return;
        }

        if (existing != null) {
            existing.setQuantity(requestedTotal);
        } else {
            cart.add(new BillItem(selectedItem.getId(), selectedItem.getName(),
                    selectedItem.getColor(), selectedItem.getPrice(), qty, selectedItem.getQuantity()));
        }

        etQuantity.setText("1");
        renderCart();
        calculateTotals();
    }

    private void renderCart() {
        cartContainer.removeAllViews();
        tvCartHeader.setText(String.format(Locale.getDefault(), "Bill Items (%d)", cart.size()));

        for (int i = 0; i < cart.size(); i++) {
            final int index = i;
            BillItem bi = cart.get(i);

            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            cardParams.setMargins(0, 0, 0, 8);
            card.setLayoutParams(cardParams);
            card.setRadius(20f);
            card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.colorCardBg));
            card.setStrokeColor(ContextCompat.getColor(this, R.color.colorStroke));
            card.setStrokeWidth(2);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(24, 18, 16, 18);

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            info.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView tvName = new TextView(this);
            tvName.setText(bi.getDisplayName());
            tvName.setTextColor(ContextCompat.getColor(this, R.color.colorTextMain));
            tvName.setTextSize(14f);
            tvName.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView tvSub = new TextView(this);
            tvSub.setText(String.format(Locale.getDefault(), "%d × ₹ %.2f = ₹ %.2f",
                    bi.getQuantity(), bi.getUnitPrice(), bi.getLineTotal()));
            tvSub.setTextColor(ContextCompat.getColor(this, R.color.colorTextSecondary));
            tvSub.setTextSize(12f);

            info.addView(tvName);
            info.addView(tvSub);

            Button btnRemove = new Button(this, null, android.R.attr.borderlessButtonStyle);
            btnRemove.setText("✕");
            btnRemove.setTextColor(ContextCompat.getColor(this, R.color.colorError));
            btnRemove.setOnClickListener(v -> {
                cart.remove(index);
                renderCart();
                calculateTotals();
            });

            row.addView(info);
            row.addView(btnRemove);
            card.addView(row);
            cartContainer.addView(card);
        }
    }

    private double[] computeTotals() {
        double subtotal = 0;
        for (BillItem bi : cart) subtotal += bi.getLineTotal();
        double discPct = 0;
        String dStr = etDiscountPercent.getText() != null ? etDiscountPercent.getText().toString().trim() : "0";
        try {
            discPct = Math.max(0, Math.min(100, Double.parseDouble(dStr)));
        } catch (Exception ignored) {
        }
        double discount = subtotal * (discPct / 100.0);
        double taxable = Math.max(0, subtotal - discount);
        double gst = taxable * (gstPercent / 100.0);
        double total = taxable + gst;
        return new double[]{subtotal, discount, gst, total};
    }

    private void calculateTotals() {
        double[] t = computeTotals();
        tvSubtotal.setText(String.format(Locale.getDefault(), "₹ %.2f", t[0]));
        tvDiscount.setText(String.format(Locale.getDefault(), "- ₹ %.2f", t[1]));
        tvGST.setText(String.format(Locale.getDefault(), "₹ %.2f", t[2]));
        tvTotal.setText(String.format(Locale.getDefault(), "₹ %.2f", t[3]));
    }

    private void processTransaction() {
        if (cart.isEmpty()) {
            // Convenience: if user selected an item directly and didn't press + ADD
            if (selectedItem != null) {
                addSelectedItemToCart();
                if (cart.isEmpty()) return;
            } else {
                Toast.makeText(this, "Add at least one product to the bill", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        double[] t = computeTotals();
        double subtotal = t[0], discount = t[1], gst = t[2], grandTotal = t[3];
        int customerId = selectedCustomer != null ? selectedCustomer.getId() : 0;
        String customerName = selectedCustomer != null ? selectedCustomer.getName() : "Walk-in Customer";
        String paymentMethod = paymentSpinner.getText().toString().trim();
        if (paymentMethod.isEmpty()) paymentMethod = "Cash";

        SharedPreferences prefs = getSharedPreferences(SmartPaintApp.PREF_SETTINGS, MODE_PRIVATE);
        String prefix = prefs.getString("invoice_prefix", "SPA");
        String invoiceNo = prefix + "-" + new SimpleDateFormat("yyMMddHHmmss", Locale.getDefault()).format(new Date());
        String dateStr = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());

        try {
            dbHelper.createCompleteBill(invoiceNo, customerId, customerName,
                    cart, subtotal, discount, gst, grandTotal, paymentMethod);
        } catch (Exception e) {
            Toast.makeText(this, "Billing blocked: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }

        // Best-effort sync each line item to backend PHP API
        double ratio = subtotal > 0 ? grandTotal / subtotal : 1.0;
        for (BillItem bi : cart) {
            apiService.createBill(bi.getItemId(), bi.getDisplayName(), bi.getQuantity(), bi.getLineTotal() * ratio)
                    .enqueue(new Callback<ApiResponse<Void>>() {
                        @Override public void onResponse(@NonNull Call<ApiResponse<Void>> call, @NonNull Response<ApiResponse<Void>> response) {}
                        @Override public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable th) {}
                    });
        }

        // Generate real PDF invoice
        List<BillItem> snapshot = new ArrayList<>(cart);
        File pdfFile = null;
        try {
            pdfFile = PdfExportHelper.generateInvoicePdf(this, invoiceNo, customerName,
                    paymentMethod, dateStr, snapshot, subtotal, discount, gstPercent, gst, grandTotal);
        } catch (Exception ignored) {
        }

        cart.clear();
        renderCart();
        calculateTotals();
        loadInventory();

        final File finalPdf = pdfFile;
        AlertDialog.Builder dlg = new AlertDialog.Builder(this)
                .setTitle("Invoice Saved #" + invoiceNo)
                .setMessage(String.format(Locale.getDefault(),
                        "Customer: %s\nPayment: %s\nGrand Total: ₹ %.2f\n\nInventory stock has been updated automatically.",
                        customerName, paymentMethod, grandTotal))
                .setNegativeButton("Done", (d, w) -> finish());

        if (finalPdf != null) {
            dlg.setPositiveButton("Share PDF", (d, w) ->
                    PdfExportHelper.shareFile(this, finalPdf, "application/pdf", "Share Invoice #" + invoiceNo));
            dlg.setNeutralButton("Print", (d, w) ->
                    PdfExportHelper.printPdf(this, finalPdf, "Invoice_" + invoiceNo));
        }
        dlg.show();
    }
}

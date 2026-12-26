package com.colourtrade.smartpaintai;

import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.Expense;
import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExpensesActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private ApiService apiService;
    private List<Expense> expenseList;
    private ExpenseAdapter adapter;

    private final String[] categories = {"Rent", "Electricity", "Staff Salary", "Transport", "Maintenance", "Marketing", "Other"};
    private final String[] payments = {"Cash", "UPI", "Card", "Bank Transfer"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expenses);

        Toolbar toolbar = findViewById(R.id.toolbarExpenses);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DBHelper(this);
        apiService = RetrofitClient.getClient(this).create(ApiService.class);
        expenseList = new ArrayList<>();

        RecyclerView recyclerView = findViewById(R.id.expensesRecyclerView);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddExpense);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpenseAdapter(expenseList, new ExpenseAdapter.OnExpenseClickListener() {
            @Override
            public void onClick(Expense expense) {
                showExpenseDialog(expense);
            }

            @Override
            public void onLongClick(Expense expense) {
                confirmDelete(expense);
            }
        });
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> showExpenseDialog(null));
        loadExpenses();
    }

    private void showExpenseDialog(Expense existing) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(48, 24, 48, 12);

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        TextInputEditText etTitle = addField(container, "Expense Title *", existing != null ? existing.getTitle() : "", InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        AutoCompleteTextView actvCat = addDropdown(container, "Category *", categories, existing != null ? existing.getCategory() : "Rent");
        TextInputEditText etAmount = addField(container, "Amount (₹) *", existing != null ? String.valueOf(existing.getAmount()) : "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        TextInputEditText etDate = addField(container, "Date (YYYY-MM-DD)", existing != null ? existing.getDate() : today, InputType.TYPE_CLASS_DATETIME);
        AutoCompleteTextView actvPay = addDropdown(container, "Payment Method", payments, existing != null ? existing.getPaymentMethod() : "Cash");
        TextInputEditText etDesc = addField(container, "Description", existing != null ? existing.getDescription() : "", InputType.TYPE_TEXT_FLAG_MULTI_LINE);

        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Expense" : "Edit Expense")
                .setView(container)
                .setPositiveButton(existing == null ? "Save" : "Update", (d, w) -> {
                    String title = str(etTitle);
                    String category = actvCat.getText().toString().trim();
                    String amtStr = str(etAmount);
                    String date = str(etDate).isEmpty() ? today : str(etDate);
                    String payment = actvPay.getText().toString().trim();
                    String desc = str(etDesc);

                    if (TextUtils.isEmpty(title) || TextUtils.isEmpty(amtStr)) {
                        Toast.makeText(this, "Title and Amount are required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        double amount = Double.parseDouble(amtStr);
                        if (amount <= 0) {
                            Toast.makeText(this, "Amount must be greater than 0", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (existing == null) {
                            dbHelper.insertExpense(title, category, amount, date, payment, desc);
                            apiService.addExpense(title, category, amount).enqueue(cb("Expense added"));
                        } else {
                            dbHelper.updateExpense(existing.getId(), title, category, amount, date, payment, desc);
                            apiService.updateExpense(existing.getId(), title, category, amount, date).enqueue(cb("Expense updated"));
                        }
                        loadLocalExpenses();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null);

        if (existing != null) {
            b.setNeutralButton("Delete", (d, w) -> confirmDelete(existing));
        }
        b.show();
    }

    private void confirmDelete(Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Expense")
                .setMessage("Delete \"" + expense.getTitle() + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    dbHelper.deleteExpense(expense.getId());
                    apiService.deleteExpense(expense.getId()).enqueue(cb("Expense deleted"));
                    loadLocalExpenses();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private Callback<ApiResponse<Void>> cb(String msg) {
        return new Callback<ApiResponse<Void>>() {
            @Override public void onResponse(@NonNull Call<ApiResponse<Void>> call, @NonNull Response<ApiResponse<Void>> response) {
                Toast.makeText(ExpensesActivity.this, msg, Toast.LENGTH_SHORT).show();
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                Toast.makeText(ExpensesActivity.this, msg + " locally (offline)", Toast.LENGTH_SHORT).show();
            }
        };
    }

    private TextInputEditText addField(LinearLayout parent, String hint, String value, int inputType) {
        TextInputLayout til = new TextInputLayout(this, null, com.google.android.material.R.attr.textInputOutlinedStyle);
        til.setHint(hint);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 8, 0, 8);
        til.setLayoutParams(lp);
        TextInputEditText et = new TextInputEditText(this);
        et.setInputType(inputType);
        et.setText(value);
        til.addView(et);
        parent.addView(til);
        return et;
    }

    private AutoCompleteTextView addDropdown(LinearLayout parent, String hint, String[] items, String value) {
        TextInputLayout til = new TextInputLayout(this, null, com.google.android.material.R.attr.textInputOutlinedStyle);
        til.setHint(hint);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 8, 0, 8);
        til.setLayoutParams(lp);
        AutoCompleteTextView actv = new AutoCompleteTextView(this);
        actv.setPadding(24, 28, 24, 28);
        actv.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items));
        actv.setText(value, false);
        til.addView(actv);
        parent.addView(til);
        return actv;
    }

    private String str(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void loadExpenses() {
        loadLocalExpenses();
        apiService.getExpenses().enqueue(new Callback<ApiResponse<List<Expense>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Expense>>> call, @NonNull Response<ApiResponse<List<Expense>>> response) {
                if (response.isSuccessful() && response.body() != null
                        && "success".equals(response.body().getStatus())
                        && response.body().getData() != null
                        && !response.body().getData().isEmpty()) {
                    expenseList = response.body().getData();
                    adapter.updateData(new ArrayList<>(expenseList));
                    updateTitleTotal();
                }
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<List<Expense>>> call, @NonNull Throwable t) {}
        });
    }

    private void loadLocalExpenses() {
        expenseList = dbHelper.getAllExpensesList();
        adapter.updateData(new ArrayList<>(expenseList));
        updateTitleTotal();
    }

    private void updateTitleTotal() {
        double total = 0;
        for (Expense e : expenseList) total += e.getAmount();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setSubtitle(String.format(Locale.getDefault(), "Total: ₹ %.2f", total));
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

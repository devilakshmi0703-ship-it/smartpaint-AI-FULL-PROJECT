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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.Employee;
import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EmployeesActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private ApiService apiService;
    private List<Employee> employeeList;
    private EmployeeAdapter adapter;

    private final String[] roles = {"Admin", "Manager", "Sales Staff", "Inventory Clerk", "Painter Consultant"};
    private final String[] statuses = {"Active", "Present", "On Leave", "Inactive"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employees);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Staff Management");
        }

        dbHelper = new DBHelper(this);
        apiService = RetrofitClient.getClient(this).create(ApiService.class);
        employeeList = new ArrayList<>();

        RecyclerView recyclerView = findViewById(R.id.employeeRecyclerView);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddEmployee);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EmployeeAdapter(employeeList, new EmployeeAdapter.OnEmployeeClickListener() {
            @Override
            public void onClick(Employee employee) {
                showEmployeeDialog(employee);
            }

            @Override
            public void onLongClick(Employee employee) {
                confirmDelete(employee);
            }
        });
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> showEmployeeDialog(null));
        loadEmployees();
    }

    private void showEmployeeDialog(Employee existing) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(48, 24, 48, 12);

        TextInputEditText etName = addField(container, "Staff Name *", existing != null ? existing.getName() : "", InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        AutoCompleteTextView actvRole = addDropdown(container, "Role & Permission *", roles, existing != null ? existing.getRole() : "Sales Staff");
        AutoCompleteTextView actvStatus = addDropdown(container, "Account Status", statuses, existing != null ? existing.getStatus() : "Active");
        TextInputEditText etPhone = addField(container, "Phone Number", existing != null ? existing.getPhone() : "", InputType.TYPE_CLASS_PHONE);
        TextInputEditText etEmail = addField(container, "Email Address", existing != null ? existing.getEmail() : "", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);

        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Staff Member" : "Edit Staff Member")
                .setView(container)
                .setPositiveButton(existing == null ? "Add" : "Update", (d, w) -> {
                    String name = str(etName);
                    String role = actvRole.getText().toString().trim();
                    String status = actvStatus.getText().toString().trim();
                    String phone = str(etPhone);
                    String email = str(etEmail);
                    int active = "Inactive".equalsIgnoreCase(status) ? 0 : 1;

                    if (TextUtils.isEmpty(name)) {
                        Toast.makeText(this, "Staff name is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (existing == null) {
                        dbHelper.insertEmployee(name, role, status, phone, email, active);
                        apiService.addEmployee(name, role, status).enqueue(cb("Staff added"));
                    } else {
                        dbHelper.updateEmployee(existing.getId(), name, role, status, phone, email, active);
                        apiService.updateEmployee(existing.getId(), name, role, status).enqueue(cb("Staff updated"));
                    }
                    loadLocalEmployees();
                })
                .setNegativeButton("Cancel", null);

        if (existing != null) {
            b.setNeutralButton("Delete", (d, w) -> confirmDelete(existing));
        }
        b.show();
    }

    private void confirmDelete(Employee emp) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Staff Member")
                .setMessage("Remove \"" + emp.getName() + "\" from staff list?")
                .setPositiveButton("Delete", (d, w) -> {
                    dbHelper.deleteEmployee(emp.getId());
                    apiService.deleteEmployee(emp.getId()).enqueue(cb("Staff removed"));
                    loadLocalEmployees();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private Callback<ApiResponse<Void>> cb(String msg) {
        return new Callback<ApiResponse<Void>>() {
            @Override public void onResponse(@NonNull Call<ApiResponse<Void>> call, @NonNull Response<ApiResponse<Void>> response) {
                Toast.makeText(EmployeesActivity.this, msg, Toast.LENGTH_SHORT).show();
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                Toast.makeText(EmployeesActivity.this, msg + " locally (offline)", Toast.LENGTH_SHORT).show();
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

    private void loadEmployees() {
        loadLocalEmployees();
        apiService.getEmployees().enqueue(new Callback<ApiResponse<List<Employee>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Employee>>> call, @NonNull Response<ApiResponse<List<Employee>>> response) {
                if (response.isSuccessful() && response.body() != null
                        && "success".equals(response.body().getStatus())
                        && response.body().getData() != null
                        && !response.body().getData().isEmpty()) {
                    employeeList = response.body().getData();
                    adapter.updateData(new ArrayList<>(employeeList));
                }
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<List<Employee>>> call, @NonNull Throwable t) {}
        });
    }

    private void loadLocalEmployees() {
        employeeList = dbHelper.getAllEmployeesList();
        adapter.updateData(new ArrayList<>(employeeList));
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

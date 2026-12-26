package com.colourtrade.smartpaintai;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.DashboardStats;
import com.colourtrade.smartpaintai.model.Sale;
import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.colourtrade.smartpaintai.network.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private DBHelper dbHelper;
    private SessionManager sessionManager;
    private ApiService apiService;

    private TextView tvTodaySales, tvMonthlyRevenue, tvTotalSales, tvTotalExpenses;
    private TextView tvTotalProducts, tvAvailableStock, tvTotalCustomers, tvPendingOrders;
    private TextView tvLowStockAlert, tvSyncStatus, tvNoRecentSales, tvWelcomeUser;
    private MaterialCardView cardLowStockAlert;
    private RecyclerView rvRecent;
    private final List<Sale> recentSales = new ArrayList<>();
    private SalesAdapter recentAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        dbHelper = new DBHelper(this);
        sessionManager = new SessionManager(this);
        apiService = RetrofitClient.getClient(this).create(ApiService.class);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        // Populate drawer header with real user info
        View headerView = navigationView.getHeaderView(0);
        if (headerView != null) {
            TextView hName = headerView.findViewById(R.id.tvNavHeaderName);
            TextView hEmail = headerView.findViewById(R.id.tvNavHeaderEmail);
            TextView hRole = headerView.findViewById(R.id.tvNavHeaderRole);
            String name = sessionManager.getName();
            if (hName != null && !name.isEmpty()) hName.setText(name);
            if (hEmail != null && !sessionManager.getEmail().isEmpty()) hEmail.setText(sessionManager.getEmail());
            if (hRole != null) hRole.setText(sessionManager.getRole());
        }

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        bindViews();
        setupBottomNavigation();
        setupDashboardCards();
    }

    private void bindViews() {
        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        tvSyncStatus = findViewById(R.id.tvSyncStatus);
        tvTodaySales = findViewById(R.id.tvStatTodaySales);
        tvMonthlyRevenue = findViewById(R.id.tvStatMonthlyRevenue);
        tvTotalSales = findViewById(R.id.tvStatTotalSales);
        tvTotalExpenses = findViewById(R.id.tvStatTotalExpenses);
        tvTotalProducts = findViewById(R.id.tvStatTotalProducts);
        tvAvailableStock = findViewById(R.id.tvStatAvailableStock);
        tvTotalCustomers = findViewById(R.id.tvStatTotalCustomers);
        tvPendingOrders = findViewById(R.id.tvStatPendingOrders);
        tvLowStockAlert = findViewById(R.id.tvLowStockAlert);
        cardLowStockAlert = findViewById(R.id.cardLowStockAlert);
        tvNoRecentSales = findViewById(R.id.tvNoRecentSales);

        rvRecent = findViewById(R.id.rvRecentTransactions);
        rvRecent.setLayoutManager(new LinearLayoutManager(this));
        recentAdapter = new SalesAdapter(recentSales);
        rvRecent.setAdapter(recentAdapter);

        String name = sessionManager.getName();
        if (!name.isEmpty()) {
            tvWelcomeUser.setText("Welcome, " + name);
        }

        cardLowStockAlert.setOnClickListener(v -> {
            Intent i = new Intent(this, InventoryActivity.class);
            i.putExtra("filter", "low");
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLocalStats();
        loadRemoteStats();
    }

    private void loadLocalStats() {
        int products = dbHelper.getTotalProductsCount();
        int stockUnits = dbHelper.getTotalStockUnits();
        int lowStock = dbHelper.getLowStockCount();
        int outStock = dbHelper.getOutOfStockCount();
        int customers = dbHelper.getTotalCustomersCount();
        double todaySales = dbHelper.getTodaySales();
        double monthlySales = dbHelper.getMonthlyRevenue();
        double totalSales = dbHelper.getTotalRevenue();
        int pendingPO = dbHelper.getPendingOrdersCount();
        double expenses = dbHelper.getTotalExpenses();

        updateKpiViews(products, stockUnits, lowStock, outStock, customers,
                todaySales, monthlySales, totalSales, pendingPO, expenses);

        recentSales.clear();
        List<Sale> all = dbHelper.getAllSalesList();
        int limit = Math.min(5, all.size());
        for (int i = 0; i < limit; i++) recentSales.add(all.get(i));
        recentAdapter.notifyDataSetChanged();
        tvNoRecentSales.setVisibility(recentSales.isEmpty() ? View.VISIBLE : View.GONE);
        tvSyncStatus.setText("Showing local database records");
    }

    private void loadRemoteStats() {
        apiService.getDashboardStats().enqueue(new Callback<ApiResponse<DashboardStats>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<DashboardStats>> call,
                                   @NonNull Response<ApiResponse<DashboardStats>> response) {
                if (response.isSuccessful() && response.body() != null
                        && "success".equals(response.body().getStatus())
                        && response.body().getData() != null) {
                    DashboardStats s = response.body().getData();
                    int stock = s.getAvailableStock() > 0 ? s.getAvailableStock() : dbHelper.getTotalStockUnits();
                    int low = s.getLowStockCount() > 0 ? s.getLowStockCount() : dbHelper.getLowStockCount();
                    int out = s.getOutOfStockCount() > 0 ? s.getOutOfStockCount() : dbHelper.getOutOfStockCount();
                    double monthly = s.getSalesMonthly() > 0 ? s.getSalesMonthly() : dbHelper.getMonthlyRevenue();
                    int pending = s.getPendingOrders() > 0 ? s.getPendingOrders() : dbHelper.getPendingOrdersCount();
                    double exp = s.getTotalExpenses() > 0 ? s.getTotalExpenses() : dbHelper.getTotalExpenses();

                    updateKpiViews(s.getTotalProducts(), stock, low, out, s.getTotalCustomers(),
                            s.getSalesToday(), monthly, s.getSalesTotal(), pending, exp);

                    if (s.getRecentSales() != null && !s.getRecentSales().isEmpty()) {
                        recentSales.clear();
                        recentSales.addAll(s.getRecentSales().subList(0, Math.min(5, s.getRecentSales().size())));
                        recentAdapter.notifyDataSetChanged();
                        tvNoRecentSales.setVisibility(View.GONE);
                    }
                    tvSyncStatus.setText("Synced with server");
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<DashboardStats>> call, @NonNull Throwable t) {
                tvSyncStatus.setText("Offline mode • Local SQLite database");
            }
        });
    }

    private void updateKpiViews(int products, int stockUnits, int lowStock, int outStock,
                                int customers, double todaySales, double monthlySales,
                                double totalSales, int pendingPO, double expenses) {
        tvTodaySales.setText(String.format(Locale.getDefault(), "₹ %.2f", todaySales));
        tvMonthlyRevenue.setText(String.format(Locale.getDefault(), "₹ %.2f", monthlySales));
        tvTotalSales.setText(String.format(Locale.getDefault(), "Total Sales: ₹ %.2f", totalSales));
        tvTotalExpenses.setText(String.format(Locale.getDefault(), "Expenses: ₹ %.2f", expenses));
        tvTotalProducts.setText(String.valueOf(products));
        tvAvailableStock.setText(String.valueOf(stockUnits));
        tvTotalCustomers.setText(String.valueOf(customers));
        tvPendingOrders.setText(String.valueOf(pendingPO));

        if (outStock > 0 || lowStock > 0) {
            tvLowStockAlert.setText(String.format(Locale.getDefault(),
                    "Stock Alert: %d low-stock, %d out-of-stock product(s). Tap to review.",
                    lowStock, outStock));
            tvLowStockAlert.setTextColor(ContextCompat.getColor(this, R.color.colorError));
            cardLowStockAlert.setStrokeColor(ContextCompat.getColor(this, R.color.colorError));
        } else if (products == 0) {
            tvLowStockAlert.setText("No products in inventory yet. Tap to add your first paint product.");
            tvLowStockAlert.setTextColor(ContextCompat.getColor(this, R.color.colorTextMain));
            cardLowStockAlert.setStrokeColor(ContextCompat.getColor(this, R.color.colorStroke));
        } else {
            tvLowStockAlert.setText("All inventory items are well stocked.");
            tvLowStockAlert.setTextColor(ContextCompat.getColor(this, R.color.colorSuccess));
            cardLowStockAlert.setStrokeColor(ContextCompat.getColor(this, R.color.colorSuccess));
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    return true;
                } else if (itemId == R.id.nav_inventory) {
                    startActivity(new Intent(this, InventoryActivity.class));
                    return true;
                } else if (itemId == R.id.nav_billing) {
                    startActivity(new Intent(this, BillingActivity.class));
                    return true;
                }
                return false;
            });
        }
    }

    private void setupDashboardCards() {
        setupNav(R.id.cardInventory, InventoryActivity.class);
        setupNav(R.id.cardPredictions, PredictActivity.class);
        setupNav(R.id.cardBusinessPredictions, BusinessPredictionsActivity.class);
        setupNav(R.id.billingCardId, BillingActivity.class);
        setupNav(R.id.reportsCardId, AnalyticsActivity.class);
        setupNav(R.id.cardCustomers, CustomersActivity.class);
        setupNav(R.id.cardVisualizer, VisualizerActivity.class);
        setupNav(R.id.cardSearch, SearchActivity.class);
        setupNav(R.id.cardProfile, ProfileActivity.class);
        setupNav(R.id.cardSettings, SettingsActivity.class);
        setupNav(R.id.cardOrders, PurchaseOrderActivity.class);
        setupNav(R.id.cardSuppliers, SuppliersActivity.class);
        setupNav(R.id.cardExpenses, ExpensesActivity.class);
        setupNav(R.id.cardStaff, EmployeesActivity.class);
        setupNav(R.id.cardHelp, HelpActivity.class);
        setupNav(R.id.cardOrderHistory, OrderHistoryActivity.class);
    }

    private void setupNav(int id, Class<?> target) {
        View view = findViewById(id);
        if (view != null) {
            view.setOnClickListener(v -> startActivity(new Intent(this, target)));
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_dashboard) {
            // Already here
        } else if (id == R.id.nav_inventory) {
            startActivity(new Intent(this, InventoryActivity.class));
        } else if (id == R.id.nav_billing) {
            startActivity(new Intent(this, BillingActivity.class));
        } else if (id == R.id.nav_customers) {
            startActivity(new Intent(this, CustomersActivity.class));
        } else if (id == R.id.nav_analytics) {
            startActivity(new Intent(this, AnalyticsActivity.class));
        } else if (id == R.id.nav_visualizer) {
            startActivity(new Intent(this, VisualizerActivity.class));
        } else if (id == R.id.nav_color_predict) {
            startActivity(new Intent(this, PredictActivity.class));
        } else if (id == R.id.nav_predictions) {
            startActivity(new Intent(this, BusinessPredictionsActivity.class));
        } else if (id == R.id.nav_orders) {
            startActivity(new Intent(this, PurchaseOrderActivity.class));
        } else if (id == R.id.nav_expenses) {
            startActivity(new Intent(this, ExpensesActivity.class));
        } else if (id == R.id.nav_suppliers) {
            startActivity(new Intent(this, SuppliersActivity.class));
        } else if (id == R.id.nav_staff) {
            startActivity(new Intent(this, EmployeesActivity.class));
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.nav_help) {
            startActivity(new Intent(this, HelpActivity.class));
        } else if (id == R.id.nav_about) {
            startActivity(new Intent(this, AboutActivity.class));
        } else if (id == R.id.nav_logout) {
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to log out?")
                    .setPositiveButton("Logout", (d, w) -> {
                        sessionManager.clearSession();
                        Intent intent = new Intent(this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        } else {
            Toast.makeText(this, item.getTitle(), Toast.LENGTH_SHORT).show();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }
}

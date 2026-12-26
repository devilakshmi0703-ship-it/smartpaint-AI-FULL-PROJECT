package com.colourtrade.smartpaintai;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.colourtrade.smartpaintai.model.BillItem;
import com.colourtrade.smartpaintai.model.BillRecord;
import com.colourtrade.smartpaintai.model.ColorRecommendation;
import com.colourtrade.smartpaintai.model.Customer;
import com.colourtrade.smartpaintai.model.Employee;
import com.colourtrade.smartpaintai.model.Expense;
import com.colourtrade.smartpaintai.model.Item;
import com.colourtrade.smartpaintai.model.PurchaseOrder;
import com.colourtrade.smartpaintai.model.Sale;
import com.colourtrade.smartpaintai.model.Supplier;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "PaintDB";
    private static final int DB_VERSION = 8;

    private static final String TABLE_INVENTORY = "inventory";
    private static final String TABLE_CUSTOMERS = "customers";
    private static final String TABLE_SALES = "sales";
    private static final String TABLE_BILLS = "bills";
    private static final String TABLE_BILL_ITEMS = "bill_items";
    private static final String TABLE_EMPLOYEES = "employees";
    private static final String TABLE_SUPPLIERS = "suppliers";
    private static final String TABLE_EXPENSES = "expenses";
    private static final String TABLE_PURCHASE_ORDERS = "purchase_orders";
    private static final String TABLE_COLOR_RECOMMENDATIONS = "color_recommendations";
    private static final String TABLE_VISUALIZER_HISTORY = "visualizer_history";
    private static final String TABLE_AI_PREDICTIONS = "ai_predictions";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_INVENTORY + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "color TEXT, " +
                "price REAL DEFAULT 0, " +
                "quantity INTEGER DEFAULT 0, " +
                "brand TEXT DEFAULT '', " +
                "category TEXT DEFAULT 'Interior', " +
                "color_code TEXT DEFAULT '#1A237E', " +
                "paint_size TEXT DEFAULT '1L', " +
                "purchase_price REAL DEFAULT 0, " +
                "min_stock INTEGER DEFAULT 5" +
                ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CUSTOMERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "phone TEXT, " +
                "points INTEGER DEFAULT 0, " +
                "email TEXT DEFAULT '', " +
                "address TEXT DEFAULT ''" +
                ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_BILLS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "invoice_no TEXT UNIQUE, " +
                "customer_id INTEGER, " +
                "customer_name TEXT DEFAULT 'Walk-in', " +
                "subtotal REAL DEFAULT 0, " +
                "discount REAL DEFAULT 0, " +
                "gst_amount REAL DEFAULT 0, " +
                "grand_total REAL DEFAULT 0, " +
                "payment_method TEXT DEFAULT 'Cash', " +
                "bill_date TEXT" +
                ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_BILL_ITEMS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "bill_id INTEGER NOT NULL, " +
                "item_id INTEGER, " +
                "item_name TEXT, " +
                "quantity INTEGER, " +
                "unit_price REAL, " +
                "line_total REAL, " +
                "FOREIGN KEY(bill_id) REFERENCES " + TABLE_BILLS + "(id) ON DELETE CASCADE" +
                ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_SALES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "item_name TEXT, " +
                "quantity INTEGER, " +
                "total_price REAL, " +
                "sale_date TEXT, " +
                "customer_id INTEGER DEFAULT 0, " +
                "customer_name TEXT DEFAULT 'Walk-in', " +
                "invoice_no TEXT DEFAULT '', " +
                "payment_method TEXT DEFAULT 'Cash'" +
                ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_EMPLOYEES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "role TEXT, " +
                "status TEXT, " +
                "phone TEXT DEFAULT '', " +
                "email TEXT DEFAULT '', " +
                "active INTEGER DEFAULT 1" +
                ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_SUPPLIERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "contact TEXT, " +
                "category TEXT, " +
                "email TEXT DEFAULT '', " +
                "address TEXT DEFAULT '', " +
                "company TEXT DEFAULT ''" +
                ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_EXPENSES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "category TEXT, " +
                "amount REAL, " +
                "date TEXT, " +
                "payment_method TEXT DEFAULT 'Cash', " +
                "description TEXT DEFAULT ''" +
                ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_PURCHASE_ORDERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "supplier_name TEXT, " +
                "item_name TEXT, " +
                "quantity INTEGER, " +
                "total_cost REAL, " +
                "order_date TEXT, " +
                "status TEXT, " +
                "unit_cost REAL DEFAULT 0, " +
                "stock_updated INTEGER DEFAULT 0" +
                ")");

        createAuxiliaryTables(db);
    }

    private void createAuxiliaryTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_BILLS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "invoice_no TEXT UNIQUE, " +
                "customer_id INTEGER, " +
                "customer_name TEXT DEFAULT 'Walk-in', " +
                "subtotal REAL DEFAULT 0, " +
                "discount REAL DEFAULT 0, " +
                "gst_amount REAL DEFAULT 0, " +
                "grand_total REAL DEFAULT 0, " +
                "payment_method TEXT DEFAULT 'Cash', " +
                "bill_date TEXT" +
                ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_BILL_ITEMS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "bill_id INTEGER NOT NULL, " +
                "item_id INTEGER, " +
                "item_name TEXT, " +
                "quantity INTEGER, " +
                "unit_price REAL, " +
                "line_total REAL, " +
                "FOREIGN KEY(bill_id) REFERENCES " + TABLE_BILLS + "(id) ON DELETE CASCADE" +
                ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_COLOR_RECOMMENDATIONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "room_type TEXT, " +
                "base_hex TEXT, " +
                "palette_title TEXT, " +
                "harmony_type TEXT, " +
                "hex1 TEXT, " +
                "hex2 TEXT, " +
                "color_names TEXT, " +
                "created_at TEXT" +
                ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_VISUALIZER_HISTORY + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "color_hex TEXT, " +
                "color_name TEXT, " +
                "image_uri TEXT, " +
                "created_at TEXT" +
                ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_AI_PREDICTIONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "summary TEXT, " +
                "forecast_30d REAL, " +
                "confidence REAL, " +
                "created_at TEXT" +
                ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 4) {
            addColumnIfMissing(db, TABLE_CUSTOMERS, "points", "INTEGER DEFAULT 0");
        }
        if (oldVersion < 5) {
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_EMPLOYEES + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, role TEXT, status TEXT)");
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_SUPPLIERS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, contact TEXT, category TEXT)");
        }
        if (oldVersion < 6) {
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_EXPENSES + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, category TEXT, amount REAL, date TEXT)");
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_PURCHASE_ORDERS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, supplier_name TEXT, item_name TEXT, quantity INTEGER, total_cost REAL, order_date TEXT, status TEXT)");
        }
        if (oldVersion < 8) {
            addColumnIfMissing(db, TABLE_INVENTORY, "brand", "TEXT DEFAULT ''");
            addColumnIfMissing(db, TABLE_INVENTORY, "category", "TEXT DEFAULT 'Interior'");
            addColumnIfMissing(db, TABLE_INVENTORY, "color_code", "TEXT DEFAULT '#1A237E'");
            addColumnIfMissing(db, TABLE_INVENTORY, "paint_size", "TEXT DEFAULT '1L'");
            addColumnIfMissing(db, TABLE_INVENTORY, "purchase_price", "REAL DEFAULT 0");
            addColumnIfMissing(db, TABLE_INVENTORY, "min_stock", "INTEGER DEFAULT 5");

            addColumnIfMissing(db, TABLE_CUSTOMERS, "email", "TEXT DEFAULT ''");
            addColumnIfMissing(db, TABLE_CUSTOMERS, "address", "TEXT DEFAULT ''");

            addColumnIfMissing(db, TABLE_SALES, "customer_id", "INTEGER DEFAULT 0");
            addColumnIfMissing(db, TABLE_SALES, "customer_name", "TEXT DEFAULT 'Walk-in'");
            addColumnIfMissing(db, TABLE_SALES, "invoice_no", "TEXT DEFAULT ''");
            addColumnIfMissing(db, TABLE_SALES, "payment_method", "TEXT DEFAULT 'Cash'");

            addColumnIfMissing(db, TABLE_EMPLOYEES, "phone", "TEXT DEFAULT ''");
            addColumnIfMissing(db, TABLE_EMPLOYEES, "email", "TEXT DEFAULT ''");
            addColumnIfMissing(db, TABLE_EMPLOYEES, "active", "INTEGER DEFAULT 1");

            addColumnIfMissing(db, TABLE_SUPPLIERS, "email", "TEXT DEFAULT ''");
            addColumnIfMissing(db, TABLE_SUPPLIERS, "address", "TEXT DEFAULT ''");
            addColumnIfMissing(db, TABLE_SUPPLIERS, "company", "TEXT DEFAULT ''");

            addColumnIfMissing(db, TABLE_EXPENSES, "payment_method", "TEXT DEFAULT 'Cash'");
            addColumnIfMissing(db, TABLE_EXPENSES, "description", "TEXT DEFAULT ''");

            addColumnIfMissing(db, TABLE_PURCHASE_ORDERS, "unit_cost", "REAL DEFAULT 0");
            addColumnIfMissing(db, TABLE_PURCHASE_ORDERS, "stock_updated", "INTEGER DEFAULT 0");

            createAuxiliaryTables(db);
        }
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Safe no-op to preserve data
    }

    private void addColumnIfMissing(SQLiteDatabase db, String table, String column, String definition) {
        Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null);
        boolean found = false;
        if (c != null) {
            while (c.moveToNext()) {
                if (column.equalsIgnoreCase(c.getString(1))) {
                    found = true;
                    break;
                }
            }
            c.close();
        }
        if (!found) {
            db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        }
    }

    private String todayDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    private String nowTimestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
    }

    // --- INVENTORY ---
    public long insertItem(String name, String color, double price, int quantity) {
        return insertItem(name, color, price, quantity, "", "Interior", "#1A237E", "1L", 0, 5);
    }

    public long insertItem(String name, String color, double price, int quantity,
                           String brand, String category, String colorCode, String paintSize,
                           double purchasePrice, int minStock) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("color", color);
        values.put("price", price);
        values.put("quantity", quantity);
        values.put("brand", brand != null ? brand : "");
        values.put("category", category != null ? category : "Interior");
        values.put("color_code", colorCode != null && !colorCode.isEmpty() ? colorCode : "#1A237E");
        values.put("paint_size", paintSize != null ? paintSize : "1L");
        values.put("purchase_price", purchasePrice);
        values.put("min_stock", minStock > 0 ? minStock : 5);
        return db.insert(TABLE_INVENTORY, null, values);
    }

    public Cursor getAllItems() {
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_INVENTORY + " ORDER BY name ASC", null);
    }

    public List<Item> getAllItemsList() {
        List<Item> items = new ArrayList<>();
        Cursor c = getAllItems();
        if (c != null) {
            while (c.moveToNext()) {
                items.add(itemFromCursor(c));
            }
            c.close();
        }
        return items;
    }

    private Item itemFromCursor(Cursor c) {
        return new Item(
                c.getInt(c.getColumnIndexOrThrow("id")),
                getStr(c, "name", ""),
                getStr(c, "color", ""),
                getDbl(c, "price", 0),
                getInt(c, "quantity", 0),
                getStr(c, "brand", ""),
                getStr(c, "category", "Interior"),
                getStr(c, "color_code", "#1A237E"),
                getStr(c, "paint_size", "1L"),
                getDbl(c, "purchase_price", 0),
                getInt(c, "min_stock", 5)
        );
    }

    public void updateItem(int id, String name, String color, double price, int quantity) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("color", color);
        values.put("price", price);
        values.put("quantity", quantity);
        db.update(TABLE_INVENTORY, values, "id = ?", new String[]{String.valueOf(id)});
    }

    public void updateItemFull(int id, String name, String color, double price, int quantity,
                               String brand, String category, String colorCode, String paintSize,
                               double purchasePrice, int minStock) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("color", color);
        values.put("price", price);
        values.put("quantity", quantity);
        values.put("brand", brand != null ? brand : "");
        values.put("category", category != null ? category : "Interior");
        values.put("color_code", colorCode != null && !colorCode.isEmpty() ? colorCode : "#1A237E");
        values.put("paint_size", paintSize != null ? paintSize : "1L");
        values.put("purchase_price", purchasePrice);
        values.put("min_stock", minStock > 0 ? minStock : 5);
        db.update(TABLE_INVENTORY, values, "id = ?", new String[]{String.valueOf(id)});
    }

    public void upsertItemFromApi(Item item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id", item.getId());
        values.put("name", item.getName());
        values.put("color", item.getColor());
        values.put("price", item.getPrice());
        values.put("quantity", item.getQuantity());
        values.put("brand", item.getBrand());
        values.put("category", item.getCategory());
        values.put("color_code", item.getColorCode());
        values.put("paint_size", item.getPaintSize());
        values.put("purchase_price", item.getPurchasePrice());
        values.put("min_stock", item.getMinStock());
        db.insertWithOnConflict(TABLE_INVENTORY, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void deleteItem(int id) {
        this.getWritableDatabase().delete(TABLE_INVENTORY, "id = ?", new String[]{String.valueOf(id)});
    }

    public int getTotalProductsCount() {
        return getScalarInt("SELECT COUNT(*) FROM " + TABLE_INVENTORY);
    }

    public int getTotalStockUnits() {
        return getScalarInt("SELECT COALESCE(SUM(quantity), 0) FROM " + TABLE_INVENTORY);
    }

    public int getLowStockCount() {
        return getScalarInt("SELECT COUNT(*) FROM " + TABLE_INVENTORY + " WHERE quantity > 0 AND quantity <= COALESCE(min_stock, 5)");
    }

    public int getOutOfStockCount() {
        return getScalarInt("SELECT COUNT(*) FROM " + TABLE_INVENTORY + " WHERE quantity <= 0");
    }

    // --- CUSTOMERS ---
    public long insertCustomer(String name, String phone, int points) {
        return insertCustomer(name, phone, points, "", "");
    }

    public long insertCustomer(String name, String phone, int points, String email, String address) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("phone", phone);
        values.put("points", points);
        values.put("email", email != null ? email : "");
        values.put("address", address != null ? address : "");
        return db.insert(TABLE_CUSTOMERS, null, values);
    }

    public Cursor getCustomers() {
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_CUSTOMERS + " ORDER BY name ASC", null);
    }

    public List<Customer> getAllCustomersList() {
        List<Customer> list = new ArrayList<>();
        Cursor c = getCustomers();
        if (c != null) {
            while (c.moveToNext()) {
                list.add(new Customer(
                        getInt(c, "id", 0),
                        getStr(c, "name", ""),
                        getStr(c, "phone", ""),
                        getInt(c, "points", 0),
                        getStr(c, "email", ""),
                        getStr(c, "address", "")
                ));
            }
            c.close();
        }
        return list;
    }

    public void updateCustomer(int id, String name, String phone, int points) {
        updateCustomer(id, name, phone, points, "", "");
    }

    public void updateCustomer(int id, String name, String phone, int points, String email, String address) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("phone", phone);
        values.put("points", points);
        values.put("email", email != null ? email : "");
        values.put("address", address != null ? address : "");
        db.update(TABLE_CUSTOMERS, values, "id = ?", new String[]{String.valueOf(id)});
    }

    public void upsertCustomerFromApi(Customer customer) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id", customer.getId());
        values.put("name", customer.getName());
        values.put("phone", customer.getPhone());
        values.put("points", customer.getPoints());
        values.put("email", customer.getEmail());
        values.put("address", customer.getAddress());
        db.insertWithOnConflict(TABLE_CUSTOMERS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void deleteCustomer(int id) {
        this.getWritableDatabase().delete(TABLE_CUSTOMERS, "id = ?", new String[]{String.valueOf(id)});
    }

    public int getTotalCustomersCount() {
        return getScalarInt("SELECT COUNT(*) FROM " + TABLE_CUSTOMERS);
    }

    public double getCustomerTotalSpent(int customerId, String customerName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT COALESCE(SUM(total_price), 0) FROM " + TABLE_SALES +
                        " WHERE (customer_id = ? AND customer_id > 0) OR customer_name = ?",
                new String[]{String.valueOf(customerId), customerName != null ? customerName : ""}
        );
        double total = 0;
        if (c.moveToFirst()) total = c.getDouble(0);
        c.close();
        return total;
    }

    public List<Sale> getCustomerSalesHistory(int customerId, String customerName) {
        List<Sale> sales = new ArrayList<>();
        Cursor c = this.getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_SALES +
                        " WHERE (customer_id = ? AND customer_id > 0) OR customer_name = ? ORDER BY id DESC",
                new String[]{String.valueOf(customerId), customerName != null ? customerName : ""}
        );
        if (c != null) {
            while (c.moveToNext()) {
                sales.add(saleFromCursor(c));
            }
            c.close();
        }
        return sales;
    }

    // --- TRANSACTIONAL MULTI-ITEM BILLING ---
    public long createCompleteBill(String invoiceNo, int customerId, String customerName,
                                   List<BillItem> items, double subtotal, double discount,
                                   double gstAmount, double grandTotal, String paymentMethod) {
        SQLiteDatabase db = this.getWritableDatabase();
        String now = nowTimestamp();
        String safeCustName = (customerName == null || customerName.trim().isEmpty()) ? "Walk-in" : customerName.trim();
        db.beginTransaction();
        try {
            // Verify stock for all items first
            for (BillItem bi : items) {
                Cursor sc = db.rawQuery("SELECT quantity FROM " + TABLE_INVENTORY + " WHERE id = ?",
                        new String[]{String.valueOf(bi.getItemId())});
                if (!sc.moveToFirst()) {
                    sc.close();
                    throw new IllegalStateException("Item not found: " + bi.getItemName());
                }
                int currentQty = sc.getInt(0);
                sc.close();
                if (currentQty < bi.getQuantity()) {
                    throw new IllegalStateException("Insufficient stock for " + bi.getItemName() + " (Available: " + currentQty + ")");
                }
            }

            ContentValues billVals = new ContentValues();
            billVals.put("invoice_no", invoiceNo);
            billVals.put("customer_id", customerId);
            billVals.put("customer_name", safeCustName);
            billVals.put("subtotal", subtotal);
            billVals.put("discount", discount);
            billVals.put("gst_amount", gstAmount);
            billVals.put("grand_total", grandTotal);
            billVals.put("payment_method", paymentMethod);
            billVals.put("bill_date", now);
            long billId = db.insertOrThrow(TABLE_BILLS, null, billVals);

            double ratio = subtotal > 0 ? grandTotal / subtotal : 1.0;
            for (BillItem bi : items) {
                ContentValues biVals = new ContentValues();
                biVals.put("bill_id", billId);
                biVals.put("item_id", bi.getItemId());
                biVals.put("item_name", bi.getDisplayName());
                biVals.put("quantity", bi.getQuantity());
                biVals.put("unit_price", bi.getUnitPrice());
                biVals.put("line_total", bi.getLineTotal());
                db.insertOrThrow(TABLE_BILL_ITEMS, null, biVals);

                ContentValues saleVals = new ContentValues();
                saleVals.put("item_name", bi.getDisplayName());
                saleVals.put("quantity", bi.getQuantity());
                saleVals.put("total_price", bi.getLineTotal() * ratio);
                saleVals.put("sale_date", now);
                saleVals.put("customer_id", customerId);
                saleVals.put("customer_name", safeCustName);
                saleVals.put("invoice_no", invoiceNo);
                saleVals.put("payment_method", paymentMethod);
                db.insertOrThrow(TABLE_SALES, null, saleVals);

                db.execSQL("UPDATE " + TABLE_INVENTORY + " SET quantity = quantity - ? WHERE id = ?",
                        new Object[]{bi.getQuantity(), bi.getItemId()});
            }

            // Award loyalty points (1 point per ₹100)
            if (customerId > 0 && grandTotal >= 100) {
                int bonusPoints = (int) (grandTotal / 100.0);
                db.execSQL("UPDATE " + TABLE_CUSTOMERS + " SET points = COALESCE(points, 0) + ? WHERE id = ?",
                        new Object[]{bonusPoints, customerId});
            }

            db.setTransactionSuccessful();
            return billId;
        } finally {
            db.endTransaction();
        }
    }

    public List<BillRecord> getAllBills() {
        List<BillRecord> list = new ArrayList<>();
        Cursor c = this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_BILLS + " ORDER BY id DESC", null);
        if (c != null) {
            while (c.moveToNext()) {
                list.add(new BillRecord(
                        getInt(c, "id", 0),
                        getStr(c, "invoice_no", ""),
                        getStr(c, "customer_name", "Walk-in"),
                        getDbl(c, "subtotal", 0),
                        getDbl(c, "discount", 0),
                        getDbl(c, "gst_amount", 0),
                        getDbl(c, "grand_total", 0),
                        getStr(c, "payment_method", "Cash"),
                        getStr(c, "bill_date", "")
                ));
            }
            c.close();
        }
        return list;
    }

    // --- SALES ---
    public void insertSale(String itemName, int quantity, double totalPrice) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("item_name", itemName);
        values.put("quantity", quantity);
        values.put("total_price", totalPrice);
        values.put("sale_date", nowTimestamp());
        db.insert(TABLE_SALES, null, values);
    }

    public Cursor getSalesHistory() {
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_SALES + " ORDER BY id DESC", null);
    }

    public List<Sale> getAllSalesList() {
        List<Sale> list = new ArrayList<>();
        Cursor c = getSalesHistory();
        if (c != null) {
            while (c.moveToNext()) {
                list.add(saleFromCursor(c));
            }
            c.close();
        }
        return list;
    }

    public List<Sale> getSalesByDateRange(String fromDate, String toDate) {
        List<Sale> list = new ArrayList<>();
        Cursor c = this.getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_SALES + " WHERE substr(sale_date, 1, 10) BETWEEN ? AND ? ORDER BY id DESC",
                new String[]{fromDate, toDate}
        );
        if (c != null) {
            while (c.moveToNext()) {
                list.add(saleFromCursor(c));
            }
            c.close();
        }
        return list;
    }

    private Sale saleFromCursor(Cursor c) {
        return new Sale(
                getInt(c, "id", 0),
                getStr(c, "item_name", ""),
                getInt(c, "quantity", 0),
                getDbl(c, "total_price", 0),
                getStr(c, "sale_date", ""),
                getStr(c, "customer_name", "Walk-in"),
                getStr(c, "payment_method", "Cash"),
                getStr(c, "invoice_no", "")
        );
    }

    public double getTotalRevenue() {
        return getScalarDouble("SELECT COALESCE(SUM(total_price), 0) FROM " + TABLE_SALES);
    }

    public double getTodaySales() {
        String today = todayDate();
        Cursor c = this.getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(total_price), 0) FROM " + TABLE_SALES + " WHERE substr(sale_date, 1, 10) = ?",
                new String[]{today}
        );
        double total = 0;
        if (c.moveToFirst()) total = c.getDouble(0);
        c.close();
        return total;
    }

    public double getMonthlyRevenue() {
        String monthPrefix = todayDate().substring(0, 7);
        Cursor c = this.getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(total_price), 0) FROM " + TABLE_SALES + " WHERE substr(sale_date, 1, 7) = ?",
                new String[]{monthPrefix}
        );
        double total = 0;
        if (c.moveToFirst()) total = c.getDouble(0);
        c.close();
        return total;
    }

    public int getTotalSalesCount() {
        return getScalarInt("SELECT COUNT(*) FROM " + TABLE_SALES);
    }

    public Map<String, Double> getProductSalesSummary() {
        Map<String, Double> map = new LinkedHashMap<>();
        Cursor c = this.getReadableDatabase().rawQuery(
                "SELECT item_name, SUM(total_price) as rev FROM " + TABLE_SALES +
                        " GROUP BY item_name ORDER BY rev DESC LIMIT 10", null
        );
        if (c != null) {
            while (c.moveToNext()) {
                map.put(c.getString(0), c.getDouble(1));
            }
            c.close();
        }
        return map;
    }

    public Map<String, Integer> getProductQtySummary() {
        Map<String, Integer> map = new LinkedHashMap<>();
        Cursor c = this.getReadableDatabase().rawQuery(
                "SELECT item_name, SUM(quantity) as q FROM " + TABLE_SALES +
                        " GROUP BY item_name ORDER BY q DESC", null
        );
        if (c != null) {
            while (c.moveToNext()) {
                map.put(c.getString(0), c.getInt(1));
            }
            c.close();
        }
        return map;
    }

    // --- EMPLOYEES ---
    public long insertEmployee(String name, String role, String status) {
        return insertEmployee(name, role, status, "", "", 1);
    }

    public long insertEmployee(String name, String role, String status, String phone, String email, int active) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("role", role);
        values.put("status", status);
        values.put("phone", phone != null ? phone : "");
        values.put("email", email != null ? email : "");
        values.put("active", active);
        return db.insert(TABLE_EMPLOYEES, null, values);
    }

    public void updateEmployee(int id, String name, String role, String status, String phone, String email, int active) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("role", role);
        values.put("status", status);
        values.put("phone", phone != null ? phone : "");
        values.put("email", email != null ? email : "");
        values.put("active", active);
        db.update(TABLE_EMPLOYEES, values, "id = ?", new String[]{String.valueOf(id)});
    }

    public Cursor getEmployees() {
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_EMPLOYEES + " ORDER BY name ASC", null);
    }

    public List<Employee> getAllEmployeesList() {
        List<Employee> list = new ArrayList<>();
        Cursor c = getEmployees();
        if (c != null) {
            while (c.moveToNext()) {
                list.add(new Employee(
                        getInt(c, "id", 0),
                        getStr(c, "name", ""),
                        getStr(c, "role", "Sales Staff"),
                        getStr(c, "status", "Active"),
                        getStr(c, "phone", ""),
                        getStr(c, "email", ""),
                        getInt(c, "active", 1)
                ));
            }
            c.close();
        }
        return list;
    }

    public void deleteEmployee(int id) {
        this.getWritableDatabase().delete(TABLE_EMPLOYEES, "id = ?", new String[]{String.valueOf(id)});
    }

    // --- SUPPLIERS ---
    public long insertSupplier(String name, String contact, String category) {
        return insertSupplier(name, contact, category, "", "", "");
    }

    public long insertSupplier(String name, String contact, String category, String email, String address, String company) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("contact", contact);
        values.put("category", category);
        values.put("email", email != null ? email : "");
        values.put("address", address != null ? address : "");
        values.put("company", company != null ? company : "");
        return db.insert(TABLE_SUPPLIERS, null, values);
    }

    public void updateSupplier(int id, String name, String contact, String category, String email, String address, String company) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("contact", contact);
        values.put("category", category);
        values.put("email", email != null ? email : "");
        values.put("address", address != null ? address : "");
        values.put("company", company != null ? company : "");
        db.update(TABLE_SUPPLIERS, values, "id = ?", new String[]{String.valueOf(id)});
    }

    public Cursor getSuppliers() {
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_SUPPLIERS + " ORDER BY name ASC", null);
    }

    public List<Supplier> getAllSuppliersList() {
        List<Supplier> list = new ArrayList<>();
        Cursor c = getSuppliers();
        if (c != null) {
            while (c.moveToNext()) {
                list.add(new Supplier(
                        getInt(c, "id", 0),
                        getStr(c, "name", ""),
                        getStr(c, "contact", ""),
                        getStr(c, "category", ""),
                        getStr(c, "email", ""),
                        getStr(c, "address", ""),
                        getStr(c, "company", "")
                ));
            }
            c.close();
        }
        return list;
    }

    public void deleteSupplier(int id) {
        this.getWritableDatabase().delete(TABLE_SUPPLIERS, "id = ?", new String[]{String.valueOf(id)});
    }

    // --- EXPENSES ---
    public long insertExpense(String title, String category, double amount) {
        return insertExpense(title, category, amount, todayDate(), "Cash", "");
    }

    public long insertExpense(String title, String category, double amount, String date, String paymentMethod, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("category", category);
        values.put("amount", amount);
        values.put("date", date != null && !date.isEmpty() ? date : todayDate());
        values.put("payment_method", paymentMethod != null && !paymentMethod.isEmpty() ? paymentMethod : "Cash");
        values.put("description", description != null ? description : "");
        return db.insert(TABLE_EXPENSES, null, values);
    }

    public void updateExpense(int id, String title, String category, double amount, String date, String paymentMethod, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("category", category);
        values.put("amount", amount);
        values.put("date", date != null && !date.isEmpty() ? date : todayDate());
        values.put("payment_method", paymentMethod != null && !paymentMethod.isEmpty() ? paymentMethod : "Cash");
        values.put("description", description != null ? description : "");
        db.update(TABLE_EXPENSES, values, "id = ?", new String[]{String.valueOf(id)});
    }

    public Cursor getExpenses() {
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_EXPENSES + " ORDER BY id DESC", null);
    }

    public List<Expense> getAllExpensesList() {
        List<Expense> list = new ArrayList<>();
        Cursor c = getExpenses();
        if (c != null) {
            while (c.moveToNext()) {
                list.add(new Expense(
                        getInt(c, "id", 0),
                        getStr(c, "title", ""),
                        getStr(c, "category", ""),
                        getDbl(c, "amount", 0),
                        getStr(c, "date", ""),
                        getStr(c, "payment_method", "Cash"),
                        getStr(c, "description", "")
                ));
            }
            c.close();
        }
        return list;
    }

    public double getTotalExpenses() {
        return getScalarDouble("SELECT COALESCE(SUM(amount), 0) FROM " + TABLE_EXPENSES);
    }

    public double getMonthlyExpenses() {
        String monthPrefix = todayDate().substring(0, 7);
        Cursor c = this.getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(amount), 0) FROM " + TABLE_EXPENSES + " WHERE substr(date, 1, 7) = ?",
                new String[]{monthPrefix}
        );
        double total = 0;
        if (c.moveToFirst()) total = c.getDouble(0);
        c.close();
        return total;
    }

    public void deleteExpense(int id) {
        this.getWritableDatabase().delete(TABLE_EXPENSES, "id = ?", new String[]{String.valueOf(id)});
    }

    // --- PURCHASE ORDERS ---
    public long insertPurchaseOrder(String supplierName, String itemName, int quantity, double totalCost) {
        double unit = quantity > 0 ? totalCost / quantity : 0;
        return insertPurchaseOrder(supplierName, itemName, quantity, totalCost, unit, "Pending");
    }

    public long insertPurchaseOrder(String supplierName, String itemName, int quantity,
                                    double totalCost, double unitCost, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("supplier_name", supplierName);
        values.put("item_name", itemName);
        values.put("quantity", quantity);
        values.put("total_cost", totalCost);
        values.put("order_date", todayDate());
        values.put("status", status != null ? status : "Pending");
        values.put("unit_cost", unitCost);
        values.put("stock_updated", 0);
        return db.insert(TABLE_PURCHASE_ORDERS, null, values);
    }

    public void updatePurchaseOrder(int id, String supplierName, String itemName, int quantity,
                                    double totalCost, double unitCost, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("supplier_name", supplierName);
        values.put("item_name", itemName);
        values.put("quantity", quantity);
        values.put("total_cost", totalCost);
        values.put("unit_cost", unitCost);
        values.put("status", status);
        db.update(TABLE_PURCHASE_ORDERS, values, "id = ?", new String[]{String.valueOf(id)});
    }

    /**
     * Atomically marks a purchase order as Received and increments matching inventory stock ONCE.
     * Returns true if stock was updated, false if already received/updated previously.
     */
    public boolean markPurchaseOrderReceived(int poId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            Cursor c = db.rawQuery(
                    "SELECT item_name, quantity, status, COALESCE(stock_updated, 0) FROM " + TABLE_PURCHASE_ORDERS + " WHERE id = ?",
                    new String[]{String.valueOf(poId)}
            );
            if (!c.moveToFirst()) {
                c.close();
                return false;
            }
            String itemName = c.getString(0);
            int qty = c.getInt(1);
            int stockUpdated = c.getInt(3);
            c.close();

            if (stockUpdated == 1) {
                return false; // Duplicate stock update prevented!
            }

            ContentValues poVals = new ContentValues();
            poVals.put("status", "Received");
            poVals.put("stock_updated", 1);
            db.update(TABLE_PURCHASE_ORDERS, poVals, "id = ?", new String[]{String.valueOf(poId)});

            // Try matching existing product by exact or partial name
            Cursor ic = db.rawQuery(
                    "SELECT id FROM " + TABLE_INVENTORY + " WHERE LOWER(name) = LOWER(?) LIMIT 1",
                    new String[]{itemName.trim()}
            );
            if (ic.moveToFirst()) {
                int itemId = ic.getInt(0);
                db.execSQL("UPDATE " + TABLE_INVENTORY + " SET quantity = quantity + ? WHERE id = ?",
                        new Object[]{qty, itemId});
            }
            ic.close();

            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public Cursor getPurchaseOrders() {
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_PURCHASE_ORDERS + " ORDER BY id DESC", null);
    }

    public List<PurchaseOrder> getAllPurchaseOrdersList() {
        List<PurchaseOrder> list = new ArrayList<>();
        Cursor c = getPurchaseOrders();
        if (c != null) {
            while (c.moveToNext()) {
                list.add(new PurchaseOrder(
                        getInt(c, "id", 0),
                        getStr(c, "supplier_name", ""),
                        getStr(c, "item_name", ""),
                        getInt(c, "quantity", 0),
                        getDbl(c, "total_cost", 0),
                        getStr(c, "order_date", ""),
                        getStr(c, "status", "Pending"),
                        getDbl(c, "unit_cost", 0),
                        getInt(c, "stock_updated", 0)
                ));
            }
            c.close();
        }
        return list;
    }

    public int getPendingOrdersCount() {
        return getScalarInt("SELECT COUNT(*) FROM " + TABLE_PURCHASE_ORDERS + " WHERE LOWER(status) = 'pending'");
    }

    public void deletePurchaseOrder(int id) {
        this.getWritableDatabase().delete(TABLE_PURCHASE_ORDERS, "id = ?", new String[]{String.valueOf(id)});
    }

    // --- AI COLOR RECOMMENDATIONS ---
    public long saveColorRecommendation(String roomType, String baseHex, String title,
                                        String harmonyType, String hex1, String hex2, String colorNames) {
        ContentValues vals = new ContentValues();
        vals.put("room_type", roomType);
        vals.put("base_hex", baseHex);
        vals.put("palette_title", title);
        vals.put("harmony_type", harmonyType);
        vals.put("hex1", hex1);
        vals.put("hex2", hex2);
        vals.put("color_names", colorNames);
        vals.put("created_at", nowTimestamp());
        return this.getWritableDatabase().insert(TABLE_COLOR_RECOMMENDATIONS, null, vals);
    }

    public List<ColorRecommendation> getSavedColorRecommendations() {
        List<ColorRecommendation> list = new ArrayList<>();
        Cursor c = this.getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_COLOR_RECOMMENDATIONS + " ORDER BY id DESC LIMIT 30", null);
        if (c != null) {
            while (c.moveToNext()) {
                list.add(new ColorRecommendation(
                        getInt(c, "id", 0),
                        getStr(c, "room_type", ""),
                        getStr(c, "base_hex", ""),
                        getStr(c, "palette_title", ""),
                        getStr(c, "harmony_type", ""),
                        getStr(c, "hex1", "#FFFFFF"),
                        getStr(c, "hex2", "#1A237E"),
                        getStr(c, "color_names", ""),
                        getStr(c, "created_at", "")
                ));
            }
            c.close();
        }
        return list;
    }

    public void deleteColorRecommendation(int id) {
        this.getWritableDatabase().delete(TABLE_COLOR_RECOMMENDATIONS, "id = ?", new String[]{String.valueOf(id)});
    }

    // --- AI VISUALIZER HISTORY ---
    public long saveVisualizerHistory(String colorHex, String colorName, String imageUri) {
        ContentValues vals = new ContentValues();
        vals.put("color_hex", colorHex);
        vals.put("color_name", colorName);
        vals.put("image_uri", imageUri);
        vals.put("created_at", nowTimestamp());
        return this.getWritableDatabase().insert(TABLE_VISUALIZER_HISTORY, null, vals);
    }

    public List<String> getVisualizerHistorySummary() {
        List<String> list = new ArrayList<>();
        Cursor c = this.getReadableDatabase().rawQuery(
                "SELECT color_name, color_hex, created_at FROM " + TABLE_VISUALIZER_HISTORY + " ORDER BY id DESC LIMIT 20", null);
        if (c != null) {
            while (c.moveToNext()) {
                list.add(c.getString(0) + " (" + c.getString(1) + ") — " + c.getString(2));
            }
            c.close();
        }
        return list;
    }

    // --- AI PREDICTIONS LOG ---
    public void saveAiPrediction(String summary, double forecast30d, double confidence) {
        ContentValues vals = new ContentValues();
        vals.put("summary", summary);
        vals.put("forecast_30d", forecast30d);
        vals.put("confidence", confidence);
        vals.put("created_at", nowTimestamp());
        this.getWritableDatabase().insert(TABLE_AI_PREDICTIONS, null, vals);
    }

    public static String getDateDaysAgo(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -days);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());
    }

    // --- Helpers ---
    private int getScalarInt(String sql) {
        Cursor c = this.getReadableDatabase().rawQuery(sql, null);
        int val = 0;
        if (c.moveToFirst()) val = c.getInt(0);
        c.close();
        return val;
    }

    private double getScalarDouble(String sql) {
        Cursor c = this.getReadableDatabase().rawQuery(sql, null);
        double val = 0;
        if (c.moveToFirst()) val = c.getDouble(0);
        c.close();
        return val;
    }

    private String getStr(Cursor c, String col, String def) {
        int idx = c.getColumnIndex(col);
        return (idx >= 0 && !c.isNull(idx)) ? c.getString(idx) : def;
    }

    private int getInt(Cursor c, String col, int def) {
        int idx = c.getColumnIndex(col);
        return (idx >= 0 && !c.isNull(idx)) ? c.getInt(idx) : def;
    }

    private double getDbl(Cursor c, String col, double def) {
        int idx = c.getColumnIndex(col);
        return (idx >= 0 && !c.isNull(idx)) ? c.getDouble(idx) : def;
    }
}

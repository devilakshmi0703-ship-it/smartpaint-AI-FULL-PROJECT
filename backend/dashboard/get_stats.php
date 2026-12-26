<?php
require_once '../db_connect.php';
require_once '../functions.php';

$res_products = $conn->query("SELECT COUNT(*) as total, COALESCE(SUM(quantity), 0) as units FROM inventory");
$prod_row = $res_products->fetch_assoc();
$total_products = (int)($prod_row['total'] ?? 0);
$available_stock = (int)($prod_row['units'] ?? 0);

$res_low = $conn->query("SELECT COUNT(*) as total FROM inventory WHERE quantity > 0 AND quantity <= 5");
$low_stock_count = (int)($res_low->fetch_assoc()['total'] ?? 0);

$res_out = $conn->query("SELECT COUNT(*) as total FROM inventory WHERE quantity <= 0");
$out_of_stock_count = (int)($res_out->fetch_assoc()['total'] ?? 0);

$res_customers = $conn->query("SELECT COUNT(*) as total FROM customers");
$total_customers = (int)($res_customers->fetch_assoc()['total'] ?? 0);

$today = date('Y-m-d');
$stmt_today = $conn->prepare("SELECT COALESCE(SUM(total_price), 0) as total FROM sales WHERE DATE(sale_date) = ?");
$stmt_today->bind_param("s", $today);
$stmt_today->execute();
$sales_today = (float)($stmt_today->get_result()->fetch_assoc()['total'] ?? 0);
$stmt_today->close();

$month_prefix = date('Y-m');
$stmt_month = $conn->prepare("SELECT COALESCE(SUM(total_price), 0) as total FROM sales WHERE DATE_FORMAT(sale_date, '%Y-%m') = ?");
$stmt_month->bind_param("s", $month_prefix);
$stmt_month->execute();
$sales_monthly = (float)($stmt_month->get_result()->fetch_assoc()['total'] ?? 0);
$stmt_month->close();

$res_sales_total = $conn->query("SELECT COALESCE(SUM(total_price), 0) as total FROM sales");
$sales_total = (float)($res_sales_total->fetch_assoc()['total'] ?? 0);

$res_pending = $conn->query("SELECT COUNT(*) as total FROM purchase_orders WHERE LOWER(status) = 'pending'");
$pending_orders = $res_pending ? (int)($res_pending->fetch_assoc()['total'] ?? 0) : 0;

$res_expenses = $conn->query("SELECT COALESCE(SUM(amount), 0) as total FROM expenses");
$total_expenses = $res_expenses ? (float)($res_expenses->fetch_assoc()['total'] ?? 0) : 0;

$res_recent = $conn->query("SELECT * FROM sales ORDER BY id DESC LIMIT 10");
$recent_sales = [];
if ($res_recent) {
    while ($row = $res_recent->fetch_assoc()) {
        $recent_sales[] = $row;
    }
}

$stats = [
    "total_products" => $total_products,
    "available_stock" => $available_stock,
    "low_stock_count" => $low_stock_count,
    "out_of_stock_count" => $out_of_stock_count,
    "total_customers" => $total_customers,
    "sales_today" => $sales_today,
    "sales_monthly" => $sales_monthly,
    "sales_total" => $sales_total,
    "pending_orders" => $pending_orders,
    "total_expenses" => $total_expenses,
    "recent_sales" => $recent_sales
];

sendResponse(STATUS_SUCCESS, "Dashboard statistics fetched successfully", $stats);
$conn->close();
?>

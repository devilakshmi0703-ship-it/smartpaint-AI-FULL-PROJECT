<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $supplier_name = trim($_POST['supplier_name'] ?? '');
    $item_name = trim($_POST['item_name'] ?? '');
    $quantity = $_POST['quantity'] ?? null;
    $total_cost = $_POST['total_cost'] ?? null;
    $order_date = trim($_POST['order_date'] ?? date('Y-m-d'));
    $status = trim($_POST['status'] ?? 'Pending');

    if (
        $supplier_name === '' ||
        $item_name === '' ||
        $quantity === null || $quantity === '' || !is_numeric($quantity) ||
        $total_cost === null || $total_cost === '' || !is_numeric($total_cost)
    ) {
        sendResponse(STATUS_ERROR, "Missing or invalid required fields");
    }

    $qtyVal = (int)$quantity;
    $costVal = (float)$total_cost;
    if ($order_date === '') {
        $order_date = date('Y-m-d');
    }
    if ($status === '') {
        $status = 'Pending';
    }

    $stmt = $conn->prepare("INSERT INTO purchase_orders (supplier_name, item_name, quantity, total_cost, order_date, status) VALUES (?, ?, ?, ?, ?, ?)");
    $stmt->bind_param("ssidss", $supplier_name, $item_name, $qtyVal, $costVal, $order_date, $status);

    if ($stmt->execute()) {
        sendResponse(STATUS_SUCCESS, "Purchase order created successfully", ["id" => $stmt->insert_id]);
    } else {
        sendResponse(STATUS_ERROR, "Failed to create purchase order: " . $stmt->error);
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

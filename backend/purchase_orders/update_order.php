<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $id = $_POST['id'] ?? null;
    $supplier_name = trim($_POST['supplier_name'] ?? '');
    $item_name = trim($_POST['item_name'] ?? '');
    $quantity = $_POST['quantity'] ?? null;
    $total_cost = $_POST['total_cost'] ?? null;
    $order_date = trim($_POST['order_date'] ?? date('Y-m-d'));
    $status = trim($_POST['status'] ?? 'Pending');

    if (
        !$id || !is_numeric($id) ||
        $supplier_name === '' ||
        $item_name === '' ||
        $quantity === null || $quantity === '' || !is_numeric($quantity) ||
        $total_cost === null || $total_cost === '' || !is_numeric($total_cost)
    ) {
        sendResponse(STATUS_ERROR, "Missing or invalid required fields");
    }

    $idVal = (int)$id;
    $qtyVal = (int)$quantity;
    $costVal = (float)$total_cost;
    if ($order_date === '') {
        $order_date = date('Y-m-d');
    }
    if ($status === '') {
        $status = 'Pending';
    }

    $stmt = $conn->prepare("UPDATE purchase_orders SET supplier_name = ?, item_name = ?, quantity = ?, total_cost = ?, order_date = ?, status = ? WHERE id = ?");
    $stmt->bind_param("ssidssi", $supplier_name, $item_name, $qtyVal, $costVal, $order_date, $status, $idVal);

    if ($stmt->execute()) {
        sendResponse(STATUS_SUCCESS, "Purchase order updated successfully");
    } else {
        sendResponse(STATUS_ERROR, "Failed to update purchase order: " . $stmt->error);
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

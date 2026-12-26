<?php
require_once '../db_connect.php';
require_once '../functions.php';

$sql = "SELECT * FROM purchase_orders ORDER BY id DESC";
$result = $conn->query($sql);

if ($result) {
    $orders = [];
    while ($row = $result->fetch_assoc()) {
        $row['id'] = (int)$row['id'];
        $row['quantity'] = (int)$row['quantity'];
        $row['total_cost'] = (float)$row['total_cost'];
        $orders[] = $row;
    }
    sendResponse(STATUS_SUCCESS, "Purchase orders fetched successfully", $orders);
} else {
    sendResponse(STATUS_ERROR, "Failed to fetch purchase orders: " . $conn->error);
}

$conn->close();
?>

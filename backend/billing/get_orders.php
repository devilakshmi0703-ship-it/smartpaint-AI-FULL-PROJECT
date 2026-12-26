<?php
require_once '../db_connect.php';
require_once '../functions.php';

$sql = "SELECT * FROM sales ORDER BY id DESC";
$result = $conn->query($sql);

if ($result) {
    $orders = [];
    while ($row = $result->fetch_assoc()) {
        $orders[] = $row;
    }
    sendResponse(STATUS_SUCCESS, "Orders fetched successfully", $orders);
} else {
    sendResponse(STATUS_ERROR, "Failed to fetch orders: " . $conn->error);
}

$conn->close();
?>

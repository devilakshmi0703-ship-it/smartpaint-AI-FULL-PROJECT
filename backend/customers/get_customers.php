<?php
require_once '../db_connect.php';
require_once '../functions.php';

$sql = "SELECT * FROM customers ORDER BY name ASC";
$result = $conn->query($sql);

if ($result) {
    $customers = [];
    while ($row = $result->fetch_assoc()) {
        $customers[] = $row;
    }
    sendResponse(STATUS_SUCCESS, "Customers fetched successfully", $customers);
} else {
    sendResponse(STATUS_ERROR, "Failed to fetch customers: " . $conn->error);
}

$conn->close();
?>

<?php
require_once '../db_connect.php';
require_once '../functions.php';

$sql = "SELECT * FROM suppliers ORDER BY name ASC";
$result = $conn->query($sql);

if ($result) {
    $suppliers = [];
    while ($row = $result->fetch_assoc()) {
        $suppliers[] = $row;
    }
    sendResponse(STATUS_SUCCESS, "Suppliers fetched successfully", $suppliers);
} else {
    sendResponse(STATUS_ERROR, "Failed to fetch suppliers: " . $conn->error);
}

$conn->close();
?>

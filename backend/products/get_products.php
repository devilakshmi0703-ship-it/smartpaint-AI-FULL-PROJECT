<?php
require_once '../db_connect.php';
require_once '../functions.php';

$sql = "SELECT * FROM inventory";
$result = $conn->query($sql);

if ($result) {
    $products = [];
    while ($row = $result->fetch_assoc()) {
        $products[] = $row;
    }
    sendResponse(STATUS_SUCCESS, "Products fetched successfully", $products);
} else {
    sendResponse(STATUS_ERROR, "Failed to fetch products: " . $conn->error);
}

$conn->close();
?>

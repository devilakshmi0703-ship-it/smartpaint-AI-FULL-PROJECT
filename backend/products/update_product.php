<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $id = $_POST['id'] ?? null;
    $name = $_POST['name'] ?? null;
    $color = $_POST['color'] ?? null;
    $price = $_POST['price'] ?? null;
    $quantity = $_POST['quantity'] ?? null;

    if (!$id || !$name || !$color || !$price || !$quantity) {
        sendResponse(STATUS_ERROR, "Missing required fields");
    }

    $stmt = $conn->prepare("UPDATE inventory SET name = ?, color = ?, price = ?, quantity = ? WHERE id = ?");
    $stmt->bind_param("ssdii", $name, $color, $price, $quantity, $id);

    if ($stmt->execute()) {
        sendResponse(STATUS_SUCCESS, "Product updated successfully");
    } else {
        sendResponse(STATUS_ERROR, "Failed to update product: " . $stmt->error);
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

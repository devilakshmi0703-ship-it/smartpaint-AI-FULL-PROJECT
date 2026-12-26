<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $name = $_POST['name'] ?? null;
    $color = $_POST['color'] ?? null;
    $price = $_POST['price'] ?? null;
    $quantity = $_POST['quantity'] ?? null;

    if (!$name || !$color || !$price || !$quantity) {
        sendResponse(STATUS_ERROR, "Missing required fields");
    }

    $stmt = $conn->prepare("INSERT INTO inventory (name, color, price, quantity) VALUES (?, ?, ?, ?)");
    $stmt->bind_param("ssdi", $name, $color, $price, $quantity);

    if ($stmt->execute()) {
        sendResponse(STATUS_SUCCESS, "Product added successfully", ["id" => $stmt->insert_id]);
    } else {
        sendResponse(STATUS_ERROR, "Failed to add product: " . $stmt->error);
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $name = $_POST['name'] ?? null;
    $phone = $_POST['phone'] ?? null;
    $points = $_POST['points'] ?? 0;

    if (!$name || !$phone) {
        sendResponse(STATUS_ERROR, "Missing required fields");
    }

    $stmt = $conn->prepare("INSERT INTO customers (name, phone, points) VALUES (?, ?, ?)");
    $stmt->bind_param("ssi", $name, $phone, $points);

    if ($stmt->execute()) {
        sendResponse(STATUS_SUCCESS, "Customer added successfully", ["id" => $stmt->insert_id]);
    } else {
        sendResponse(STATUS_ERROR, "Failed to add customer: " . $stmt->error);
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $id = $_POST['id'] ?? null;
    $name = $_POST['name'] ?? null;
    $phone = $_POST['phone'] ?? null;
    $points = $_POST['points'] ?? null;

    if (!$id || !$name || !$phone || $points === null) {
        sendResponse(STATUS_ERROR, "Missing required fields");
    }

    $stmt = $conn->prepare("UPDATE customers SET name = ?, phone = ?, points = ? WHERE id = ?");
    $stmt->bind_param("ssii", $name, $phone, $points, $id);

    if ($stmt->execute()) {
        sendResponse(STATUS_SUCCESS, "Customer updated successfully");
    } else {
        sendResponse(STATUS_ERROR, "Failed to update customer: " . $stmt->error);
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

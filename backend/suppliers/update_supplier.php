<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $id = $_POST['id'] ?? null;
    $name = $_POST['name'] ?? null;
    $contact = $_POST['contact'] ?? null;
    $category = $_POST['category'] ?? null;

    if (!$id || !$name || !$contact || !$category) {
        sendResponse(STATUS_ERROR, "Missing required fields");
    }

    $stmt = $conn->prepare("UPDATE suppliers SET name = ?, contact = ?, category = ? WHERE id = ?");
    $stmt->bind_param("sssi", $name, $contact, $category, $id);

    if ($stmt->execute()) {
        sendResponse(STATUS_SUCCESS, "Supplier updated successfully");
    } else {
        sendResponse(STATUS_ERROR, "Failed to update supplier: " . $stmt->error);
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

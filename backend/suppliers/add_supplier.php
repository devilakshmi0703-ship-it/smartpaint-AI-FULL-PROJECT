<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $name = $_POST['name'] ?? null;
    $contact = $_POST['contact'] ?? null;
    $category = $_POST['category'] ?? null;

    if (!$name || !$contact || !$category) {
        sendResponse(STATUS_ERROR, "Missing required fields");
    }

    $stmt = $conn->prepare("INSERT INTO suppliers (name, contact, category) VALUES (?, ?, ?)");
    $stmt->bind_param("sss", $name, $contact, $category);

    if ($stmt->execute()) {
        sendResponse(STATUS_SUCCESS, "Supplier added successfully", ["id" => $stmt->insert_id]);
    } else {
        sendResponse(STATUS_ERROR, "Failed to add supplier: " . $stmt->error);
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

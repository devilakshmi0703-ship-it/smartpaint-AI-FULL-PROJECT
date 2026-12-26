<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $id = $_POST['id'] ?? null;
    $name = $_POST['name'] ?? null;
    $role = $_POST['role'] ?? null;
    $status = $_POST['status'] ?? null;

    if (!$id || !$name || !$role || !$status) {
        sendResponse(STATUS_ERROR, "Missing required fields");
    }

    $stmt = $conn->prepare("UPDATE employees SET name = ?, role = ?, status = ? WHERE id = ?");
    $stmt->bind_param("sssi", $name, $role, $status, $id);

    if ($stmt->execute()) {
        sendResponse(STATUS_SUCCESS, "Employee updated successfully");
    } else {
        sendResponse(STATUS_ERROR, "Failed to update employee: " . $stmt->error);
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

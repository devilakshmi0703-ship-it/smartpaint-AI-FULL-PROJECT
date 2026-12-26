<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $name = $_POST['name'] ?? null;
    $role = $_POST['role'] ?? null;
    $status = $_POST['status'] ?? 'Active';

    if (!$name || !$role) {
        sendResponse(STATUS_ERROR, "Missing required fields: name and role are required");
    }

    $stmt = $conn->prepare("INSERT INTO employees (name, role, status) VALUES (?, ?, ?)");
    $stmt->bind_param("sss", $name, $role, $status);

    if ($stmt->execute()) {
        sendResponse(STATUS_SUCCESS, "Employee added successfully", ["id" => $stmt->insert_id]);
    } else {
        sendResponse(STATUS_ERROR, "Failed to add employee: " . $stmt->error);
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

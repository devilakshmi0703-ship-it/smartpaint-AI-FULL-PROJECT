<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $id = $_POST['id'] ?? null;

    if (!$id || !is_numeric($id)) {
        sendResponse(STATUS_ERROR, "Purchase order ID is required");
    }

    $idVal = (int)$id;
    $stmt = $conn->prepare("DELETE FROM purchase_orders WHERE id = ?");
    $stmt->bind_param("i", $idVal);

    if ($stmt->execute()) {
        sendResponse(STATUS_SUCCESS, "Purchase order deleted successfully");
    } else {
        sendResponse(STATUS_ERROR, "Failed to delete purchase order: " . $stmt->error);
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

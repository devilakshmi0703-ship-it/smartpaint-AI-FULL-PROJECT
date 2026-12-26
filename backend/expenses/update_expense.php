<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $id = $_POST['id'] ?? null;
    $title = trim($_POST['title'] ?? '');
    $category = trim($_POST['category'] ?? '');
    $amount = $_POST['amount'] ?? null;
    $date = trim($_POST['date'] ?? date('Y-m-d'));

    if (!$id || !is_numeric($id) || $title === '' || $category === '' || $amount === null || $amount === '' || !is_numeric($amount)) {
        sendResponse(STATUS_ERROR, "Missing or invalid required fields");
    }

    $idVal = (int)$id;
    $amountVal = (float)$amount;
    if ($date === '') {
        $date = date('Y-m-d');
    }

    $stmt = $conn->prepare("UPDATE expenses SET title = ?, category = ?, amount = ?, date = ? WHERE id = ?");
    $stmt->bind_param("ssdsi", $title, $category, $amountVal, $date, $idVal);

    if ($stmt->execute()) {
        sendResponse(STATUS_SUCCESS, "Expense updated successfully");
    } else {
        sendResponse(STATUS_ERROR, "Failed to update expense: " . $stmt->error);
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

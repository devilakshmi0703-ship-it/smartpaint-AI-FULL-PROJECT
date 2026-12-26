<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $title = trim($_POST['title'] ?? '');
    $category = trim($_POST['category'] ?? '');
    $amount = $_POST['amount'] ?? null;
    $date = trim($_POST['date'] ?? date('Y-m-d'));

    if ($title === '' || $category === '' || $amount === null || $amount === '' || !is_numeric($amount)) {
        sendResponse(STATUS_ERROR, "Missing or invalid required fields");
    }

    $amountVal = (float)$amount;
    if ($date === '') {
        $date = date('Y-m-d');
    }

    $stmt = $conn->prepare("INSERT INTO expenses (title, category, amount, date) VALUES (?, ?, ?, ?)");
    $stmt->bind_param("ssds", $title, $category, $amountVal, $date);

    if ($stmt->execute()) {
        sendResponse(STATUS_SUCCESS, "Expense added successfully", ["id" => $stmt->insert_id]);
    } else {
        sendResponse(STATUS_ERROR, "Failed to add expense: " . $stmt->error);
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

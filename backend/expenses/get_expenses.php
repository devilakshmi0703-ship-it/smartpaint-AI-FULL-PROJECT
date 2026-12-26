<?php
require_once '../db_connect.php';
require_once '../functions.php';

$sql = "SELECT * FROM expenses ORDER BY id DESC";
$result = $conn->query($sql);

if ($result) {
    $expenses = [];
    while ($row = $result->fetch_assoc()) {
        $row['id'] = (int)$row['id'];
        $row['amount'] = (float)$row['amount'];
        $expenses[] = $row;
    }
    sendResponse(STATUS_SUCCESS, "Expenses fetched successfully", $expenses);
} else {
    sendResponse(STATUS_ERROR, "Failed to fetch expenses: " . $conn->error);
}

$conn->close();
?>

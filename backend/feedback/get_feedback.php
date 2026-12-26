<?php
require_once '../db_connect.php';
require_once '../functions.php';

$sql = "SELECT * FROM feedback ORDER BY id DESC";
$result = $conn->query($sql);

if ($result) {
    $feedbackList = [];
    while ($row = $result->fetch_assoc()) {
        $row['id'] = (int)$row['id'];
        $row['user_id'] = $row['user_id'] !== null ? (int)$row['user_id'] : null;
        $feedbackList[] = $row;
    }
    sendResponse(STATUS_SUCCESS, "Feedback fetched successfully", $feedbackList);
} else {
    sendResponse(STATUS_ERROR, "Failed to fetch feedback: " . $conn->error);
}

$conn->close();
?>

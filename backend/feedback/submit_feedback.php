<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $user_id = $_POST['user_id'] ?? null;
    $message = trim($_POST['message'] ?? '');

    if ($message === '') {
        sendResponse(STATUS_ERROR, "Feedback message is required");
    }

    if ($user_id !== null && $user_id !== '' && is_numeric($user_id)) {
        $idVal = (int)$user_id;
        $stmt = $conn->prepare("INSERT INTO feedback (user_id, message) VALUES (?, ?)");
        $stmt->bind_param("is", $idVal, $message);
    } else {
        $stmt = $conn->prepare("INSERT INTO feedback (user_id, message) VALUES (NULL, ?)");
        $stmt->bind_param("s", $message);
    }

    if ($stmt->execute()) {
        sendResponse(STATUS_SUCCESS, "Thank you for your feedback! Our support team will get back to you.", ["id" => $stmt->insert_id]);
    } else {
        sendResponse(STATUS_ERROR, "Failed to submit feedback: " . $stmt->error);
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

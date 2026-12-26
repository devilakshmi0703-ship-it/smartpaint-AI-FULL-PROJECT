<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $email = $_POST['email'] ?? null;

    if (!$email) {
        sendResponse(STATUS_ERROR, "Email is required");
    }

    $stmt = $conn->prepare("SELECT id FROM users WHERE email = ?");
    $stmt->bind_param("s", $email);
    $stmt->execute();
    $result = $stmt->get_result();

    if ($result->num_rows > 0) {
        // In a real app, you'd send an email here.
        // For this demo, we'll just say success if the email exists.
        sendResponse(STATUS_SUCCESS, "Password reset link sent to your email (Demo)");
    } else {
        sendResponse(STATUS_ERROR, "Email address not registered");
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

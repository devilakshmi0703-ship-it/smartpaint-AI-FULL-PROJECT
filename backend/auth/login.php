<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $email = $_POST['email'] ?? null;
    $password = $_POST['password'] ?? null;

    if (!$email || !$password) {
        sendResponse(STATUS_ERROR, "Email and password are required");
    }

    $stmt = $conn->prepare("SELECT id, name, password FROM users WHERE email = ?");
    $stmt->bind_param("s", $email);
    $stmt->execute();
    $result = $stmt->get_result();

    if ($user = $result->fetch_assoc()) {
        if (password_verify($password, $user['password'])) {
            unset($user['password']); // Don't send password back
            sendResponse(STATUS_SUCCESS, "Login successful", $user);
        } else {
            sendResponse(STATUS_ERROR, "Invalid password");
        }
    } else {
        sendResponse(STATUS_ERROR, "User not found");
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

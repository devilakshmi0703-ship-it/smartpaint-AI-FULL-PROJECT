<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $name = $_POST['name'] ?? null;
    $email = $_POST['email'] ?? null;
    $password = $_POST['password'] ?? null;

    if (!$name || !$email || !$password) {
        sendResponse(STATUS_ERROR, "Missing required fields");
    }

    // Hash password
    $hashed_password = password_hash($password, PASSWORD_DEFAULT);

    $stmt = $conn->prepare("INSERT INTO users (name, email, password) VALUES (?, ?, ?)");
    $stmt->bind_param("sss", $name, $email, $hashed_password);

    if ($stmt->execute()) {
        sendResponse(STATUS_SUCCESS, "Registration successful", ["user_id" => $stmt->insert_id]);
    } else {
        if ($conn->errno == 1062) {
            sendResponse(STATUS_ERROR, "Email already exists");
        } else {
            sendResponse(STATUS_ERROR, "Registration failed: " . $stmt->error);
        }
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

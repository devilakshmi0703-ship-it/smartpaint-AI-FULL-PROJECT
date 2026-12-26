<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    $user_id = $_GET['user_id'] ?? $_GET['id'] ?? null;

    if (!$user_id || !is_numeric($user_id)) {
        sendResponse(STATUS_ERROR, "Valid user_id is required");
    }

    $idVal = (int)$user_id;
    $stmt = $conn->prepare("SELECT id, name, email, shop_name, contact_no, gst_no, location, created_at FROM users WHERE id = ?");
    $stmt->bind_param("i", $idVal);
    $stmt->execute();
    $result = $stmt->get_result();

    if ($user = $result->fetch_assoc()) {
        $user['id'] = (int)$user['id'];
        sendResponse(STATUS_SUCCESS, "Profile fetched successfully", $user);
    } else {
        sendResponse(STATUS_ERROR, "User not found");
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

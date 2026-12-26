<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $user_id = $_POST['user_id'] ?? $_POST['id'] ?? null;
    $name = trim($_POST['name'] ?? $_POST['owner_name'] ?? '');
    $shop_name = trim($_POST['shop_name'] ?? '');
    $contact_no = trim($_POST['contact_no'] ?? '');
    $gst_no = trim($_POST['gst_no'] ?? '');
    $location = trim($_POST['location'] ?? '');

    if (!$user_id || !is_numeric($user_id) || $name === '') {
        sendResponse(STATUS_ERROR, "Valid user_id and name are required");
    }

    $idVal = (int)$user_id;
    $stmt = $conn->prepare("UPDATE users SET name = ?, shop_name = ?, contact_no = ?, gst_no = ?, location = ? WHERE id = ?");
    $stmt->bind_param("sssssi", $name, $shop_name, $contact_no, $gst_no, $location, $idVal);

    if ($stmt->execute()) {
        if ($stmt->affected_rows === 0) {
            // Check whether user exists (values may simply be unchanged)
            $check = $conn->prepare("SELECT id FROM users WHERE id = ?");
            $check->bind_param("i", $idVal);
            $check->execute();
            $checkRes = $check->get_result();
            $exists = $checkRes->num_rows > 0;
            $check->close();

            if (!$exists) {
                $stmt->close();
                $conn->close();
                sendResponse(STATUS_ERROR, "User not found");
            }
        }

        sendResponse(STATUS_SUCCESS, "Profile updated successfully", [
            "id" => $idVal,
            "name" => $name,
            "shop_name" => $shop_name,
            "contact_no" => $contact_no,
            "gst_no" => $gst_no,
            "location" => $location
        ]);
    } else {
        sendResponse(STATUS_ERROR, "Failed to update profile: " . $stmt->error);
    }

    $stmt->close();
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

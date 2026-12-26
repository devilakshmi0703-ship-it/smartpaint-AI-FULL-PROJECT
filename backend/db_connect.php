<?php
require_once __DIR__ . '/config/constants.php';

// Create connection
$conn = new mysqli(DB_HOST, DB_USER, DB_PASS, DB_NAME, DB_PORT);

// Check connection
if ($conn->connect_error) {
    die(json_encode([
        "status" => STATUS_ERROR,
        "message" => "Connection failed: " . $conn->connect_error
    ]));
}

// Set character set to utf8
$conn->set_charset("utf8");
?>

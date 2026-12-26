<?php
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    $price = $_GET['price'] ?? 0;
    $quantity = $_GET['quantity'] ?? 0;
    $gst_rate = $_GET['gst_rate'] ?? 18; // Default 18%

    $subtotal = $price * $quantity;
    $gst_amount = ($subtotal * $gst_rate) / 100;
    $total = $subtotal + $gst_amount;

    sendResponse(STATUS_SUCCESS, "Calculation successful", [
        "subtotal" => $subtotal,
        "gst_amount" => $gst_amount,
        "total" => $total
    ]);
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}
?>

<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $id = isset($_POST['id']) ? (int)$_POST['id'] : 0;
    if ($id <= 0) {
        sendResponse(STATUS_ERROR, "Invalid purchase order ID");
    }

    $conn->begin_transaction();
    try {
        $stmt = $conn->prepare("SELECT item_name, quantity, status FROM purchase_orders WHERE id = ? FOR UPDATE");
        $stmt->bind_param("i", $id);
        $stmt->execute();
        $po = $stmt->get_result()->fetch_assoc();
        $stmt->close();

        if (!$po) {
            throw new Exception("Purchase order not found");
        }
        if (strtolower($po['status']) === 'received') {
            throw new Exception("Order already marked as received (duplicate stock update prevented)");
        }

        $upd = $conn->prepare("UPDATE purchase_orders SET status = 'Received' WHERE id = ?");
        $upd->bind_param("i", $id);
        $upd->execute();
        $upd->close();

        $inv = $conn->prepare("UPDATE inventory SET quantity = quantity + ? WHERE LOWER(name) = LOWER(?) LIMIT 1");
        $qty = (int)$po['quantity'];
        $itemName = trim($po['item_name']);
        $inv->bind_param("is", $qty, $itemName);
        $inv->execute();
        $inv->close();

        $conn->commit();
        sendResponse(STATUS_SUCCESS, "Purchase order received and stock updated");
    } catch (Exception $e) {
        $conn->rollback();
        sendResponse(STATUS_ERROR, $e->getMessage());
    }
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

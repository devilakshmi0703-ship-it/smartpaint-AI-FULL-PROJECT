<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $item_id = isset($_POST['item_id']) ? (int)$_POST['item_id'] : 0;
    $item_name = trim($_POST['item_name'] ?? '');
    $quantity = isset($_POST['quantity']) ? (int)$_POST['quantity'] : 0;
    $total_price = isset($_POST['total_price']) ? (float)$_POST['total_price'] : 0;

    if ($item_id <= 0 || $item_name === '' || $quantity <= 0 || $total_price < 0) {
        sendResponse(STATUS_ERROR, "Missing or invalid required fields");
    }

    $conn->begin_transaction();

    try {
        $stmt_check = $conn->prepare("SELECT quantity FROM inventory WHERE id = ? FOR UPDATE");
        $stmt_check->bind_param("i", $item_id);
        $stmt_check->execute();
        $res_check = $stmt_check->get_result();
        $row = $res_check->fetch_assoc();
        if (!$row) {
            throw new Exception("Product not found in inventory");
        }
        $current_stock = (int)$row['quantity'];

        if ($current_stock < $quantity) {
            throw new Exception("Insufficient stock. Available: $current_stock");
        }

        $sale_date = date('Y-m-d H:i:s');
        $stmt_sale = $conn->prepare("INSERT INTO sales (item_name, quantity, total_price, sale_date) VALUES (?, ?, ?, ?)");
        $stmt_sale->bind_param("sids", $item_name, $quantity, $total_price, $sale_date);
        $stmt_sale->execute();

        $new_qty = $current_stock - $quantity;
        $stmt_inv = $conn->prepare("UPDATE inventory SET quantity = ? WHERE id = ?");
        $stmt_inv->bind_param("ii", $new_qty, $item_id);
        $stmt_inv->execute();

        $conn->commit();
        sendResponse(STATUS_SUCCESS, "Bill created and inventory updated successfully", ["sale_id" => $stmt_sale->insert_id]);

    } catch (Exception $e) {
        $conn->rollback();
        sendResponse(STATUS_ERROR, $e->getMessage());
    } finally {
        if (isset($stmt_check)) $stmt_check->close();
        if (isset($stmt_sale)) $stmt_sale->close();
        if (isset($stmt_inv)) $stmt_inv->close();
    }
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

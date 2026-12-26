<?php
require_once '../db_connect.php';
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    $q = trim($_GET['q'] ?? '');

    if ($q === '') {
        sendResponse(STATUS_ERROR, "Search query is required");
    }

    $like = '%' . $q . '%';

    // 1. Search Inventory (paints/products)
    $products = [];
    $stmt = $conn->prepare("SELECT id, name, color, price, quantity FROM inventory WHERE name LIKE ? OR color LIKE ? ORDER BY name ASC");
    $stmt->bind_param("ss", $like, $like);
    $stmt->execute();
    $res = $stmt->get_result();
    while ($row = $res->fetch_assoc()) {
        $row['id'] = (int)$row['id'];
        $row['price'] = (float)$row['price'];
        $row['quantity'] = (int)$row['quantity'];
        $products[] = $row;
    }
    $stmt->close();

    // 2. Search Customers
    $customers = [];
    $stmt = $conn->prepare("SELECT id, name, phone, points FROM customers WHERE name LIKE ? OR phone LIKE ? ORDER BY name ASC");
    $stmt->bind_param("ss", $like, $like);
    $stmt->execute();
    $res = $stmt->get_result();
    while ($row = $res->fetch_assoc()) {
        $row['id'] = (int)$row['id'];
        $row['points'] = (int)$row['points'];
        $customers[] = $row;
    }
    $stmt->close();

    // 3. Search Suppliers
    $suppliers = [];
    $stmt = $conn->prepare("SELECT id, name, contact, category FROM suppliers WHERE name LIKE ? OR category LIKE ? OR contact LIKE ? ORDER BY name ASC");
    $stmt->bind_param("sss", $like, $like, $like);
    $stmt->execute();
    $res = $stmt->get_result();
    while ($row = $res->fetch_assoc()) {
        $row['id'] = (int)$row['id'];
        $suppliers[] = $row;
    }
    $stmt->close();

    // 4. Search Employees
    $employees = [];
    $stmt = $conn->prepare("SELECT id, name, role, status FROM employees WHERE name LIKE ? OR role LIKE ? ORDER BY name ASC");
    $stmt->bind_param("ss", $like, $like);
    $stmt->execute();
    $res = $stmt->get_result();
    while ($row = $res->fetch_assoc()) {
        $row['id'] = (int)$row['id'];
        $employees[] = $row;
    }
    $stmt->close();

    sendResponse(STATUS_SUCCESS, "Search results fetched successfully", [
        "products" => $products,
        "customers" => $customers,
        "suppliers" => $suppliers,
        "employees" => $employees
    ]);
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}

$conn->close();
?>

<?php
require_once '../db_connect.php';
require_once '../functions.php';

$sql = "SELECT * FROM employees ORDER BY name ASC";
$result = $conn->query($sql);

if ($result) {
    $employees = [];
    while ($row = $result->fetch_assoc()) {
        $employees[] = $row;
    }
    sendResponse(STATUS_SUCCESS, "Employees fetched successfully", $employees);
} else {
    sendResponse(STATUS_ERROR, "Failed to fetch employees: " . $conn->error);
}

$conn->close();
?>

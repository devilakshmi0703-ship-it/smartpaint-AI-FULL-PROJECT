<?php
require_once '../functions.php';

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    $room = $_GET['room'] ?? null;

    if (!$room) {
        sendResponse(STATUS_ERROR, "Room type is required");
    }

    $palettes = [
        "Bedroom" => [
            ["title" => "Calm Retreat", "colors" => "Lavender & Soft Grey", "hex1" => "#E6E6FA", "hex2" => "#D3D3D3"],
            ["title" => "Warm Earth", "colors" => "Terracotta & Cream", "hex1" => "#E2725B", "hex2" => "#FFFDD0"]
        ],
        "Kitchen" => [
            ["title" => "Modern Chef", "colors" => "Navy Blue & Crisp White", "hex1" => "#000080", "hex2" => "#FFFFFF"],
            ["title" => "Sunny Morning", "colors" => "Lemon Yellow & Charcoal", "hex1" => "#FFF44F", "hex2" => "#36454F"]
        ],
        "Living Room" => [
            ["title" => "Royal Classic", "colors" => "Emerald Green & Gold", "hex1" => "#50C878", "hex2" => "#D4AF37"],
            ["title" => "Minimalist", "colors" => "Beige & Matte Black", "hex1" => "#F5F5DC", "hex2" => "#28282B"]
        ],
        "Office" => [
            ["title" => "Focus Mode", "colors" => "Deep Teal & Oakwood", "hex1" => "#008080", "hex2" => "#DEB887"],
            ["title" => "Creative Space", "colors" => "Coral & Sage Green", "hex1" => "#FF7F50", "hex2" => "#87A96B"]
        ]
    ];

    $result = $palettes[$room] ?? [
        ["title" => "Spa Vibe", "colors" => "Seafoam Green & Sand", "hex1" => "#9FE2BF", "hex2" => "#C2B280"]
    ];

    sendResponse(STATUS_SUCCESS, "Suggestions for $room", $result);
} else {
    sendResponse(STATUS_ERROR, "Invalid request method");
}
?>

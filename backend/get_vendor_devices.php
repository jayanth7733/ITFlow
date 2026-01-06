<?php
/**
 * Get Vendor's Devices
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->vendor_id)) {
    echo json_encode([
        "success" => false,
        "message" => "Vendor ID is required"
    ]);
    exit();
}

$vendor_id = intval($data->vendor_id);

$query = "SELECT id, vendor_id, name, category, daily_rate, quantity, description, status, image_url, created_at 
          FROM devices WHERE vendor_id = $vendor_id ORDER BY created_at DESC";

$result = $conn->query($query);

$inventory = array();
if ($result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        // Add required fields that the Kotlin Device model expects
        $row['available_quantity'] = intval($row['quantity']); // Same as quantity for now
        $row['specifications'] = null;
        $inventory[] = $row;
    }
}

echo json_encode([
    "success" => true,
    "count" => count($inventory),
    "inventory" => $inventory
]);

$conn->close();
?>

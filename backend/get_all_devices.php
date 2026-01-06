<?php
/**
 * Get All Available Devices (for Users to browse)
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

// Get all available devices with vendor info
$query = "SELECT d.id, d.name, d.category, d.daily_rate, d.quantity, d.description, d.status, d.image_url, d.created_at,
          v.id as vendor_id, v.company_name as vendor_name, v.rating as vendor_rating
          FROM devices d
          JOIN vendors v ON d.vendor_id = v.id
          WHERE d.status = 'available' AND d.quantity > 0 AND v.verification_status = 'verified'
          ORDER BY d.created_at DESC";

$result = $conn->query($query);

$devices = array();
if ($result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $devices[] = $row;
    }
}

echo json_encode([
    "success" => true,
    "count" => count($devices),
    "devices" => $devices
]);

$conn->close();
?>

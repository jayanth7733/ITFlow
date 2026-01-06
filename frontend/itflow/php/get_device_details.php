<?php
/**
 * Get Single Device Details
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->device_id)) {
    echo json_encode([
        "success" => false,
        "message" => "Device ID is required"
    ]);
    exit();
}

$device_id = intval($data->device_id);

// Get device with vendor info
$query = "SELECT d.id, d.name, d.category, d.daily_rate, d.quantity, d.description, d.status, d.created_at, d.image_url,
          v.id as vendor_id, v.company_name as vendor_name, v.owner_name as contact_person, v.email as vendor_email, 
          v.phone as vendor_phone, v.rating as vendor_rating
          FROM devices d
          JOIN vendors v ON d.vendor_id = v.id
          WHERE d.id = $device_id LIMIT 1";

$result = $conn->query($query);

if ($result->num_rows > 0) {
    $device = $result->fetch_assoc();
    echo json_encode([
        "success" => true,
        "device" => $device
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Device not found"
    ]);
}

$conn->close();
?>

<?php
/**
 * Add Device (Vendor) - With Image Support
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

// Validate
if (empty($data->vendor_id) || empty($data->name) || empty($data->category) || empty($data->daily_rate)) {
    echo json_encode([
        "success" => false,
        "message" => "Vendor ID, name, category and daily rate are required"
    ]);
    exit();
}

$vendor_id = intval($data->vendor_id);
$name = $conn->real_escape_string($data->name);
$category = $conn->real_escape_string($data->category);
$daily_rate = floatval($data->daily_rate);
$quantity = isset($data->quantity) ? intval($data->quantity) : 1;
$description = isset($data->description) ? $conn->real_escape_string($data->description) : '';
$image_url = isset($data->image_url) ? $conn->real_escape_string($data->image_url) : null;

// Check if image_url column exists, add if not
$checkColumn = $conn->query("SHOW COLUMNS FROM devices LIKE 'image_url'");
if ($checkColumn->num_rows == 0) {
    $conn->query("ALTER TABLE devices ADD COLUMN image_url VARCHAR(500) DEFAULT NULL");
}

$image_sql = $image_url ? "'$image_url'" : "NULL";

$query = "INSERT INTO devices (vendor_id, name, category, daily_rate, quantity, description, image_url, status) 
          VALUES ($vendor_id, '$name', '$category', $daily_rate, $quantity, '$description', $image_sql, 'available')";

if ($conn->query($query) === TRUE) {
    echo json_encode([
        "success" => true,
        "message" => "Device added successfully",
        "device_id" => $conn->insert_id
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Failed to add device: " . $conn->error
    ]);
}

$conn->close();
?>

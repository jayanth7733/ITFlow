<?php
/**
 * Add Rental Property (Space) - With Image Support
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->vendor_id) || empty($data->name) || empty($data->property_type) || empty($data->hourly_rate)) {
    echo json_encode([
        "success" => false,
        "message" => "Vendor ID, name, property type, and hourly rate are required"
    ]);
    exit();
}

$vendor_id = intval($data->vendor_id);
$name = $conn->real_escape_string($data->name);
$property_type = $conn->real_escape_string($data->property_type);
$capacity = isset($data->capacity) ? intval($data->capacity) : 10;
$hourly_rate = floatval($data->hourly_rate);
$daily_rate = isset($data->daily_rate) ? floatval($data->daily_rate) : null;
$amenities = isset($data->amenities) ? $conn->real_escape_string($data->amenities) : null;
$location = isset($data->location) ? $conn->real_escape_string($data->location) : null;
$description = isset($data->description) ? $conn->real_escape_string($data->description) : null;
$image_url = isset($data->image_url) ? $conn->real_escape_string($data->image_url) : null;

// Check if image_url column exists, add if not
$checkColumn = $conn->query("SHOW COLUMNS FROM rental_properties LIKE 'image_url'");
if ($checkColumn->num_rows == 0) {
    $conn->query("ALTER TABLE rental_properties ADD COLUMN image_url VARCHAR(500) DEFAULT NULL");
}

$daily_rate_sql = $daily_rate ? $daily_rate : "NULL";
$amenities_sql = $amenities ? "'$amenities'" : "NULL";
$location_sql = $location ? "'$location'" : "NULL";
$description_sql = $description ? "'$description'" : "NULL";
$image_sql = $image_url ? "'$image_url'" : "NULL";

$query = "INSERT INTO rental_properties (vendor_id, name, property_type, capacity, hourly_rate, daily_rate, amenities, location, description, image_url)
          VALUES ($vendor_id, '$name', '$property_type', $capacity, $hourly_rate, $daily_rate_sql, $amenities_sql, $location_sql, $description_sql, $image_sql)";

if ($conn->query($query) === TRUE) {
    echo json_encode([
        "success" => true,
        "message" => "Property added successfully",
        "property_id" => $conn->insert_id
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Failed to add property: " . $conn->error
    ]);
}

$conn->close();
?>

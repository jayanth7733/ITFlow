<?php
/**
 * Update Device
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

// Build update query
$updates = array();

if (!empty($data->name)) {
    $name = $conn->real_escape_string($data->name);
    $updates[] = "name = '$name'";
}

if (!empty($data->category)) {
    $category = $conn->real_escape_string($data->category);
    $updates[] = "category = '$category'";
}

if (isset($data->daily_rate)) {
    $daily_rate = floatval($data->daily_rate);
    $updates[] = "daily_rate = $daily_rate";
}

if (isset($data->quantity)) {
    $quantity = intval($data->quantity);
    $updates[] = "quantity = $quantity";
}

if (isset($data->description)) {
    $description = $conn->real_escape_string($data->description);
    $updates[] = "description = '$description'";
}

if (!empty($data->status)) {
    $status = $conn->real_escape_string($data->status);
    $updates[] = "status = '$status'";
}

if (isset($data->image_url)) {
    $image_url = $conn->real_escape_string($data->image_url);
    $updates[] = "image_url = '$image_url'";
}

if (count($updates) == 0) {
    echo json_encode([
        "success" => false,
        "message" => "No fields to update"
    ]);
    exit();
}

$update_string = implode(", ", $updates);
$query = "UPDATE devices SET $update_string WHERE id = $device_id";

if ($conn->query($query) === TRUE) {
    echo json_encode([
        "success" => true,
        "message" => "Device updated successfully"
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Update failed: " . $conn->error
    ]);
}

$conn->close();
?>

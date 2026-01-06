<?php
/**
 * Update/Delete property
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->property_id)) {
    echo json_encode(["success" => false, "message" => "Property ID is required"]);
    exit();
}

$property_id = intval($data->property_id);

// If action is delete
if (isset($data->action) && $data->action == 'delete') {
    // Check for bookings
    $booking_check = "SELECT COUNT(*) as count FROM space_bookings WHERE property_id = $property_id";
    $result = $conn->query($booking_check);
    $booking_info = $result->fetch_assoc();
    
    if ($booking_info['count'] > 0) {
        echo json_encode([
            "success" => false,
            "message" => "Cannot delete property. It has " . $booking_info['count'] . " booking(s). Consider marking as maintenance."
        ]);
        exit();
    }
    
    $query = "DELETE FROM rental_properties WHERE id = $property_id";
    if ($conn->query($query) === TRUE && $conn->affected_rows > 0) {
        echo json_encode(["success" => true, "message" => "Property deleted"]);
    } else {
        echo json_encode(["success" => false, "message" => "Delete failed"]);
    }
} else {
    // Update property
    $updates = [];
    
    if (isset($data->name)) $updates[] = "name = '" . $conn->real_escape_string($data->name) . "'";
    if (isset($data->property_type)) $updates[] = "property_type = '" . $conn->real_escape_string($data->property_type) . "'";
    if (isset($data->capacity)) $updates[] = "capacity = " . intval($data->capacity);
    if (isset($data->hourly_rate)) $updates[] = "hourly_rate = " . floatval($data->hourly_rate);
    if (isset($data->daily_rate)) $updates[] = "daily_rate = " . floatval($data->daily_rate);
    if (isset($data->amenities)) $updates[] = "amenities = '" . $conn->real_escape_string($data->amenities) . "'";
    if (isset($data->location)) $updates[] = "location = '" . $conn->real_escape_string($data->location) . "'";
    if (isset($data->description)) $updates[] = "description = '" . $conn->real_escape_string($data->description) . "'";
    if (isset($data->status)) $updates[] = "status = '" . $conn->real_escape_string($data->status) . "'";
    if (isset($data->image_url)) $updates[] = "image_url = '" . $conn->real_escape_string($data->image_url) . "'";
    
    if (empty($updates)) {
        echo json_encode(["success" => false, "message" => "No fields to update"]);
        exit();
    }
    
    $query = "UPDATE rental_properties SET " . implode(", ", $updates) . " WHERE id = $property_id";
    
    if ($conn->query($query) === TRUE) {
        echo json_encode(["success" => true, "message" => "Property updated"]);
    } else {
        echo json_encode(["success" => false, "message" => "Update failed: " . $conn->error]);
    }
}

$conn->close();
?>

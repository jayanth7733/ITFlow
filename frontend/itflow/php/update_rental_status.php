<?php
/**
 * Update rental status
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->rental_id) || empty($data->status)) {
    echo json_encode(["success" => false, "message" => "Rental ID and status are required"]);
    exit();
}

$rental_id = intval($data->rental_id);
$status = $conn->real_escape_string($data->status);

// Validate status
$valid_statuses = ['pending', 'active', 'completed', 'cancelled'];
if (!in_array($status, $valid_statuses)) {
    echo json_encode(["success" => false, "message" => "Invalid status"]);
    exit();
}

$query = "UPDATE rentals SET status = '$status' WHERE id = $rental_id";

if ($conn->query($query) === TRUE) {
    if ($conn->affected_rows > 0) {
        // If rental is now active, update device quantity
        if ($status == 'active') {
            $device_query = "SELECT device_id FROM rentals WHERE id = $rental_id";
            $device_result = $conn->query($device_query);
            if ($device_result->num_rows > 0) {
                $device_id = $device_result->fetch_assoc()['device_id'];
                $conn->query("UPDATE devices SET quantity = quantity - 1 WHERE id = $device_id");
            }
        }
        // If rental is completed or cancelled, restore device quantity
        if ($status == 'completed' || $status == 'cancelled') {
            $device_query = "SELECT device_id FROM rentals WHERE id = $rental_id";
            $device_result = $conn->query($device_query);
            if ($device_result->num_rows > 0) {
                $device_id = $device_result->fetch_assoc()['device_id'];
                $conn->query("UPDATE devices SET quantity = quantity + 1 WHERE id = $device_id");
            }
        }
        
        echo json_encode(["success" => true, "message" => "Rental status updated to $status"]);
    } else {
        echo json_encode(["success" => false, "message" => "Rental not found"]);
    }
} else {
    echo json_encode(["success" => false, "message" => "Update failed: " . $conn->error]);
}

$conn->close();
?>

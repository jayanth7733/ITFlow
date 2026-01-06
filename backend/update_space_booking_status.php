<?php
/**
 * Update space booking status (for vendor actions)
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->booking_id) || empty($data->status)) {
    echo json_encode(["success" => false, "message" => "Booking ID and status are required"]);
    exit();
}

$booking_id = intval($data->booking_id);
$status = $conn->real_escape_string($data->status);
$vendor_id = isset($data->vendor_id) ? intval($data->vendor_id) : 0;

// Validate status
$valid_statuses = ['pending', 'confirmed', 'active', 'completed', 'cancelled', 'rejected'];
if (!in_array($status, $valid_statuses)) {
    echo json_encode(["success" => false, "message" => "Invalid status. Valid: " . implode(", ", $valid_statuses)]);
    exit();
}

// Verify vendor owns the property for this booking
if ($vendor_id > 0) {
    $verify_query = "SELECT b.id FROM space_bookings b 
                     JOIN rental_properties p ON b.property_id = p.id 
                     WHERE b.id = $booking_id AND p.vendor_id = $vendor_id";
    $verify_result = $conn->query($verify_query);
    if ($verify_result->num_rows == 0) {
        echo json_encode(["success" => false, "message" => "Booking not found or not authorized"]);
        exit();
    }
}

// Update status
$query = "UPDATE space_bookings SET status = '$status' WHERE id = $booking_id";

if ($conn->query($query) === TRUE) {
    if ($conn->affected_rows > 0) {
        // Get booking details for response
        $detail_query = "SELECT b.*, p.name as property_name, u.full_name as user_name 
                         FROM space_bookings b
                         JOIN rental_properties p ON b.property_id = p.id
                         JOIN users u ON b.user_id = u.id
                         WHERE b.id = $booking_id";
        $detail_result = $conn->query($detail_query);
        $booking_detail = $detail_result->fetch_assoc();
        
        echo json_encode([
            "success" => true, 
            "message" => "Booking status updated to $status",
            "booking" => $booking_detail
        ]);
    } else {
        echo json_encode(["success" => false, "message" => "Booking not found"]);
    }
} else {
    echo json_encode(["success" => false, "message" => "Update failed: " . $conn->error]);
}

$conn->close();
?>

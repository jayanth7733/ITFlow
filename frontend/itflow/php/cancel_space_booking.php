<?php
/**
 * Cancel space booking (only pending)
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->booking_id) || empty($data->user_id)) {
    echo json_encode(["success" => false, "message" => "Booking ID and User ID are required"]);
    exit();
}

$booking_id = intval($data->booking_id);
$user_id = intval($data->user_id);

// Check if booking belongs to user and is pending
$check_query = "SELECT status FROM space_bookings WHERE id = $booking_id AND user_id = $user_id";
$result = $conn->query($check_query);

if ($result->num_rows == 0) {
    echo json_encode(["success" => false, "message" => "Booking not found or unauthorized"]);
    exit();
}

$booking = $result->fetch_assoc();
if ($booking['status'] != 'pending') {
    echo json_encode(["success" => false, "message" => "Only pending bookings can be cancelled"]);
    exit();
}

$query = "UPDATE space_bookings SET status = 'cancelled' WHERE id = $booking_id";

if ($conn->query($query) === TRUE) {
    echo json_encode(["success" => true, "message" => "Booking cancelled successfully"]);
} else {
    echo json_encode(["success" => false, "message" => "Failed to cancel: " . $conn->error]);
}

$conn->close();
?>

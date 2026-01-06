<?php
/**
 * Cancel a rental (only pending rentals can be cancelled by user)
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->rental_id) || empty($data->user_id)) {
    echo json_encode(["success" => false, "message" => "Rental ID and User ID are required"]);
    exit();
}

$rental_id = intval($data->rental_id);
$user_id = intval($data->user_id);

// Check if rental belongs to user and is pending
$check_query = "SELECT status FROM rentals WHERE id = $rental_id AND user_id = $user_id";
$result = $conn->query($check_query);

if ($result->num_rows == 0) {
    echo json_encode(["success" => false, "message" => "Rental not found or unauthorized"]);
    exit();
}

$rental = $result->fetch_assoc();
if ($rental['status'] != 'pending') {
    echo json_encode(["success" => false, "message" => "Only pending rentals can be cancelled"]);
    exit();
}

// Cancel the rental
$query = "UPDATE rentals SET status = 'cancelled' WHERE id = $rental_id";

if ($conn->query($query) === TRUE) {
    echo json_encode(["success" => true, "message" => "Rental cancelled successfully"]);
} else {
    echo json_encode(["success" => false, "message" => "Failed to cancel: " . $conn->error]);
}

$conn->close();
?>

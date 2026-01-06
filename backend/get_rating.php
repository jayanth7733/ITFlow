<?php
/**
 * Get Rating for a Booking
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->booking_type) || empty($data->booking_id)) {
    echo json_encode([
        "success" => false,
        "message" => "Booking type and ID are required"
    ]);
    exit();
}

$booking_type = $conn->real_escape_string($data->booking_type);
$booking_id = intval($data->booking_id);

// Check if ratings table exists
$table_check = $conn->query("SHOW TABLES LIKE 'ratings'");
if ($table_check->num_rows == 0) {
    echo json_encode([
        "success" => true,
        "rating" => null
    ]);
    exit();
}

$query = "SELECT r.*, u.full_name as user_name 
    FROM ratings r 
    JOIN users u ON r.user_id = u.id
    WHERE r.booking_type = '$booking_type' AND r.booking_id = $booking_id";

$result = $conn->query($query);

if ($result && $result->num_rows > 0) {
    $rating = $result->fetch_assoc();
    echo json_encode([
        "success" => true,
        "rating" => [
            "id" => intval($rating['id']),
            "user_id" => intval($rating['user_id']),
            "user_name" => $rating['user_name'],
            "vendor_id" => intval($rating['vendor_id']),
            "rating" => floatval($rating['rating']),
            "review" => $rating['review'],
            "created_at" => $rating['created_at']
        ]
    ]);
} else {
    echo json_encode([
        "success" => true,
        "rating" => null
    ]);
}

$conn->close();
?>

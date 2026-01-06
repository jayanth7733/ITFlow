<?php
/**
 * Submit Rating for Completed Rental/Booking
 * Creates or updates a rating from user
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->user_id) || empty($data->rating)) {
    echo json_encode([
        "success" => false,
        "message" => "User ID and rating are required"
    ]);
    exit();
}

$user_id = intval($data->user_id);
$rating = floatval($data->rating);
$review = isset($data->review) ? $conn->real_escape_string($data->review) : "";
$booking_type = isset($data->booking_type) ? $conn->real_escape_string($data->booking_type) : "rental"; // rental or space
$booking_id = isset($data->booking_id) ? intval($data->booking_id) : 0;

// Validate rating (1-5)
if ($rating < 1 || $rating > 5) {
    echo json_encode([
        "success" => false,
        "message" => "Rating must be between 1 and 5"
    ]);
    exit();
}

// Create ratings table if not exists
$create_table = "CREATE TABLE IF NOT EXISTS ratings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    vendor_id INT NOT NULL,
    booking_type ENUM('rental', 'space') NOT NULL,
    booking_id INT NOT NULL,
    rating DECIMAL(2,1) NOT NULL,
    review TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_rating (booking_type, booking_id)
)";
$conn->query($create_table);

// Get vendor_id from booking
$vendor_id = 0;
if ($booking_type == "rental") {
    $vendor_query = "SELECT d.vendor_id FROM rentals r 
        JOIN devices d ON r.device_id = d.id 
        WHERE r.id = $booking_id";
    $result = $conn->query($vendor_query);
    if ($result && $row = $result->fetch_assoc()) {
        $vendor_id = intval($row['vendor_id']);
    }
} else {
    $vendor_query = "SELECT rp.vendor_id FROM space_bookings sb 
        JOIN rental_properties rp ON sb.property_id = rp.id 
        WHERE sb.id = $booking_id";
    $result = $conn->query($vendor_query);
    if ($result && $row = $result->fetch_assoc()) {
        $vendor_id = intval($row['vendor_id']);
    }
}

if ($vendor_id == 0) {
    echo json_encode([
        "success" => false,
        "message" => "Booking not found"
    ]);
    exit();
}

// Insert or update rating
$insert_query = "INSERT INTO ratings (user_id, vendor_id, booking_type, booking_id, rating, review) 
    VALUES ($user_id, $vendor_id, '$booking_type', $booking_id, $rating, '$review')
    ON DUPLICATE KEY UPDATE rating = $rating, review = '$review'";

if ($conn->query($insert_query)) {
    // Update vendor's average rating
    $avg_query = "SELECT AVG(rating) as avg_rating FROM ratings WHERE vendor_id = $vendor_id";
    $avg_result = $conn->query($avg_query);
    if ($avg_result && $row = $avg_result->fetch_assoc()) {
        $new_avg = round($row['avg_rating'], 1);
        $update_vendor = "UPDATE vendors SET rating = $new_avg WHERE id = $vendor_id";
        $conn->query($update_vendor);
    }
    
    echo json_encode([
        "success" => true,
        "message" => "Rating submitted successfully"
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Failed to submit rating: " . $conn->error
    ]);
}

$conn->close();
?>

<?php
/**
 * Extend Device Rental
 * Allows users to extend their active rental by additional days
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

// Validate required fields
if (empty($data->rental_id) || empty($data->user_id) || empty($data->new_end_date)) {
    echo json_encode([
        "success" => false,
        "message" => "Missing required fields: rental_id, user_id, new_end_date"
    ]);
    exit();
}

$rental_id = intval($data->rental_id);
$user_id = intval($data->user_id);
$new_end_date = $conn->real_escape_string($data->new_end_date);

// Verify ownership and status
$query = "SELECT r.*, d.daily_rate, d.name as device_name 
          FROM rentals r 
          JOIN devices d ON r.device_id = d.id 
          WHERE r.id = $rental_id AND r.user_id = $user_id AND r.status = 'active'";
$result = $conn->query($query);

if ($result->num_rows === 0) {
    echo json_encode([
        "success" => false,
        "message" => "Rental not found or not eligible for extension"
    ]);
    exit();
}

$rental = $result->fetch_assoc();
$current_end_date = $rental['end_date'];
$daily_rate = floatval($rental['daily_rate']);

// Calculate additional days and cost
$current_end = new DateTime($current_end_date);
$new_end = new DateTime($new_end_date);

if ($new_end <= $current_end) {
    echo json_encode([
        "success" => false,
        "message" => "New end date must be after current end date ($current_end_date)"
    ]);
    exit();
}

$additional_days = $current_end->diff($new_end)->days;
$additional_cost = $additional_days * $daily_rate;
$new_total = floatval($rental['total_amount']) + $additional_cost;

// Update rental
$update = "UPDATE rentals 
           SET end_date = '$new_end_date', 
               total_amount = $new_total 
           WHERE id = $rental_id";

if ($conn->query($update)) {
    echo json_encode([
        "success" => true,
        "message" => "Rental extended by $additional_days days",
        "additional_days" => $additional_days,
        "additional_cost" => $additional_cost,
        "new_total" => $new_total,
        "new_end_date" => $new_end_date
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Failed to extend rental: " . $conn->error
    ]);
}

$conn->close();
?>

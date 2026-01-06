<?php
/**
 * Create a new rental booking
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

// Validate required fields
if (empty($data->user_id) || empty($data->device_id) || empty($data->start_date) || empty($data->end_date)) {
    echo json_encode([
        "success" => false,
        "message" => "User ID, Device ID, Start Date, and End Date are required"
    ]);
    exit();
}

$user_id = intval($data->user_id);
$device_id = intval($data->device_id);
$start_date = $conn->real_escape_string($data->start_date);
$end_date = $conn->real_escape_string($data->end_date);

// Get device info to calculate amount
$device_query = "SELECT daily_rate, quantity, status, vendor_id FROM devices WHERE id = $device_id";
$device_result = $conn->query($device_query);

if ($device_result->num_rows == 0) {
    echo json_encode(["success" => false, "message" => "Device not found"]);
    exit();
}

$device = $device_result->fetch_assoc();

// Check if device is available
if ($device['status'] != 'available' || $device['quantity'] < 1) {
    echo json_encode(["success" => false, "message" => "Device is not available for rent"]);
    exit();
}

// Calculate days and total amount
$start = new DateTime($start_date);
$end = new DateTime($end_date);
$days = $end->diff($start)->days;
if ($days < 1) $days = 1;

$daily_rate = floatval($device['daily_rate']);
$total_amount = $daily_rate * $days;

// Create rental
$query = "INSERT INTO rentals (user_id, device_id, start_date, end_date, total_amount, status) 
          VALUES ($user_id, $device_id, '$start_date', '$end_date', $total_amount, 'pending')";

if ($conn->query($query) === TRUE) {
    $rental_id = $conn->insert_id;
    
    echo json_encode([
        "success" => true,
        "message" => "Rental booked successfully",
        "rental_id" => $rental_id,
        "total_amount" => $total_amount,
        "days" => $days
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Failed to create rental: " . $conn->error
    ]);
}

$conn->close();
?>

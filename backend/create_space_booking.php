<?php
/**
 * Create Space Booking
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->user_id) || empty($data->property_id) || empty($data->booking_date) || 
    empty($data->start_time) || empty($data->end_time)) {
    echo json_encode([
        "success" => false,
        "message" => "User ID, Property ID, Date, Start Time, and End Time are required"
    ]);
    exit();
}

$user_id = intval($data->user_id);
$property_id = intval($data->property_id);
$booking_date = $conn->real_escape_string($data->booking_date);
$start_time = $conn->real_escape_string($data->start_time);
$end_time = $conn->real_escape_string($data->end_time);
$notes = isset($data->notes) ? $conn->real_escape_string($data->notes) : null;

// Get property hourly rate
$prop_query = "SELECT hourly_rate, status FROM rental_properties WHERE id = $property_id";
$prop_result = $conn->query($prop_query);

if ($prop_result->num_rows == 0) {
    echo json_encode(["success" => false, "message" => "Property not found"]);
    exit();
}

$property = $prop_result->fetch_assoc();

if ($property['status'] != 'available') {
    echo json_encode(["success" => false, "message" => "Property is not available"]);
    exit();
}

// Check for conflicting bookings
$conflict_query = "SELECT id FROM space_bookings 
                   WHERE property_id = $property_id 
                   AND booking_date = '$booking_date'
                   AND status IN ('pending', 'confirmed')
                   AND (
                       (start_time <= '$start_time' AND end_time > '$start_time') OR
                       (start_time < '$end_time' AND end_time >= '$end_time') OR
                       (start_time >= '$start_time' AND end_time <= '$end_time')
                   )";
                   
$conflict_result = $conn->query($conflict_query);
if ($conflict_result->num_rows > 0) {
    echo json_encode(["success" => false, "message" => "Time slot already booked. Please select a different time."]);
    exit();
}

// Calculate hours and amount
$start = new DateTime($start_time);
$end = new DateTime($end_time);
$hours = ($end->getTimestamp() - $start->getTimestamp()) / 3600;
if ($hours < 1) $hours = 1;

$hourly_rate = floatval($property['hourly_rate']);
$total_amount = $hourly_rate * $hours;

$notes_sql = $notes ? "'$notes'" : "NULL";

$query = "INSERT INTO space_bookings (user_id, property_id, booking_date, start_time, end_time, total_amount, notes)
          VALUES ($user_id, $property_id, '$booking_date', '$start_time', '$end_time', $total_amount, $notes_sql)";

if ($conn->query($query) === TRUE) {
    echo json_encode([
        "success" => true,
        "message" => "Space booked successfully",
        "booking_id" => $conn->insert_id,
        "total_amount" => $total_amount,
        "hours" => $hours
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Booking failed: " . $conn->error
    ]);
}

$conn->close();
?>

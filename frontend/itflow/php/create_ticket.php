<?php
/**
 * Create Support Ticket
 * User raises a ticket for a device rental or space booking issue
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->user_id) || empty($data->subject) || empty($data->description)) {
    echo json_encode(["success" => false, "message" => "User ID, subject, and description are required"]);
    exit();
}

$user_id = intval($data->user_id);
$subject = $conn->real_escape_string($data->subject);
$description = $conn->real_escape_string($data->description);
$ticket_type = isset($data->ticket_type) ? $conn->real_escape_string($data->ticket_type) : 'device';
$rental_id = isset($data->rental_id) && $data->rental_id > 0 ? intval($data->rental_id) : null;
$booking_id = isset($data->booking_id) && $data->booking_id > 0 ? intval($data->booking_id) : null;
$priority = isset($data->priority) ? $conn->real_escape_string($data->priority) : 'medium';

// Validate priority
$valid_priorities = ['low', 'medium', 'high', 'urgent'];
if (!in_array($priority, $valid_priorities)) {
    $priority = 'medium';
}

// Get vendor_id based on rental or booking
$vendor_id = 0;
if ($rental_id) {
    $query = "SELECT d.vendor_id FROM rentals r JOIN devices d ON r.device_id = d.id WHERE r.id = $rental_id";
    $result = $conn->query($query);
    if ($result && $result->num_rows > 0) {
        $vendor_id = $result->fetch_assoc()['vendor_id'];
    }
} elseif ($booking_id) {
    $query = "SELECT p.vendor_id FROM space_bookings b JOIN rental_properties p ON b.property_id = p.id WHERE b.id = $booking_id";
    $result = $conn->query($query);
    if ($result && $result->num_rows > 0) {
        $vendor_id = $result->fetch_assoc()['vendor_id'];
    }
}

if ($vendor_id == 0) {
    echo json_encode(["success" => false, "message" => "Could not determine vendor for this ticket"]);
    exit();
}

// Build insert query
$rental_sql = $rental_id ? $rental_id : "NULL";
$booking_sql = $booking_id ? $booking_id : "NULL";

$insert_query = "INSERT INTO support_tickets 
    (user_id, vendor_id, rental_id, booking_id, ticket_type, subject, description, priority, status) 
    VALUES ($user_id, $vendor_id, $rental_sql, $booking_sql, '$ticket_type', '$subject', '$description', '$priority', 'open')";

if ($conn->query($insert_query) === TRUE) {
    echo json_encode([
        "success" => true,
        "message" => "Ticket created successfully",
        "ticket_id" => $conn->insert_id
    ]);
} else {
    echo json_encode(["success" => false, "message" => "Failed to create ticket: " . $conn->error]);
}

$conn->close();
?>

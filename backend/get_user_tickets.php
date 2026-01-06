<?php
/**
 * Get User's Support Tickets
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->user_id)) {
    echo json_encode(["success" => false, "message" => "User ID is required"]);
    exit();
}

$user_id = intval($data->user_id);
$status_filter = isset($data->status) ? $conn->real_escape_string($data->status) : null;

$query = "SELECT t.*, 
          v.company_name as vendor_name,
          CASE 
            WHEN t.rental_id IS NOT NULL THEN d.name 
            WHEN t.booking_id IS NOT NULL THEN p.name 
          END as item_name,
          CASE 
            WHEN t.rental_id IS NOT NULL THEN 'Device Rental' 
            WHEN t.booking_id IS NOT NULL THEN 'Space Booking' 
          END as item_type
          FROM support_tickets t
          LEFT JOIN vendors v ON t.vendor_id = v.id
          LEFT JOIN rentals r ON t.rental_id = r.id
          LEFT JOIN devices d ON r.device_id = d.id
          LEFT JOIN space_bookings b ON t.booking_id = b.id
          LEFT JOIN rental_properties p ON b.property_id = p.id
          WHERE t.user_id = $user_id";

if ($status_filter) {
    $query .= " AND t.status = '$status_filter'";
}

$query .= " ORDER BY t.created_at DESC";

$result = $conn->query($query);

$tickets = array();
if ($result && $result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $tickets[] = $row;
    }
}

echo json_encode([
    "success" => true,
    "count" => count($tickets),
    "tickets" => $tickets
]);

$conn->close();
?>

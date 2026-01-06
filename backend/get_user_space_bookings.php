<?php
/**
 * Get user's space bookings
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

$query = "SELECT b.*, p.name as property_name, p.property_type, p.location, p.hourly_rate,
          v.id as vendor_id, v.company_name as vendor_name
          FROM space_bookings b
          JOIN rental_properties p ON b.property_id = p.id
          JOIN vendors v ON p.vendor_id = v.id
          WHERE b.user_id = $user_id";

if ($status_filter) {
    $query .= " AND b.status = '$status_filter'";
}

$query .= " ORDER BY b.booking_date DESC, b.start_time DESC";

$result = $conn->query($query);

$bookings = array();
if ($result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $bookings[] = $row;
    }
}

echo json_encode([
    "success" => true,
    "count" => count($bookings),
    "bookings" => $bookings
]);

$conn->close();
?>

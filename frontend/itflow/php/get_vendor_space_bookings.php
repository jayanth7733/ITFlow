<?php
/**
 * Get all space bookings for a vendor's properties
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->vendor_id)) {
    echo json_encode(["success" => false, "message" => "Vendor ID is required"]);
    exit();
}

$vendor_id = intval($data->vendor_id);
$status_filter = isset($data->status) ? $conn->real_escape_string($data->status) : null;

$query = "SELECT b.id, b.property_id, b.user_id, b.booking_date, b.start_time, b.end_time, 
          b.total_amount, b.status, b.notes, b.created_at,
          p.name as property_name, p.property_type, p.location, p.hourly_rate,
          u.full_name as user_name, u.email as user_email, u.phone as user_phone
          FROM space_bookings b
          JOIN rental_properties p ON b.property_id = p.id
          JOIN users u ON b.user_id = u.id
          WHERE p.vendor_id = $vendor_id";

if ($status_filter) {
    $query .= " AND b.status = '$status_filter'";
}

$query .= " ORDER BY b.created_at DESC";

$result = $conn->query($query);

$bookings = array();
if ($result && $result->num_rows > 0) {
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

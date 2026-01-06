<?php
/**
 * Get Vendor's Support Tickets
 * All tickets for vendor's devices and properties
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

$query = "SELECT t.*, 
          u.full_name as user_name, u.email as user_email, u.phone as user_phone,
          CASE 
            WHEN t.rental_id IS NOT NULL THEN d.name 
            WHEN t.booking_id IS NOT NULL THEN p.name 
          END as item_name,
          CASE 
            WHEN t.rental_id IS NOT NULL THEN d.category 
            WHEN t.booking_id IS NOT NULL THEN p.property_type 
          END as item_category
          FROM support_tickets t
          JOIN users u ON t.user_id = u.id
          LEFT JOIN rentals r ON t.rental_id = r.id
          LEFT JOIN devices d ON r.device_id = d.id
          LEFT JOIN space_bookings b ON t.booking_id = b.id
          LEFT JOIN rental_properties p ON b.property_id = p.id
          WHERE t.vendor_id = $vendor_id";

if ($status_filter) {
    $query .= " AND t.status = '$status_filter'";
}

$query .= " ORDER BY 
            CASE t.priority 
                WHEN 'urgent' THEN 1 
                WHEN 'high' THEN 2 
                WHEN 'medium' THEN 3 
                ELSE 4 
            END,
            t.created_at DESC";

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

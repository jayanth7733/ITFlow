<?php
/**
 * Get all rentals for a vendor's devices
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

$query = "SELECT r.id, r.start_date, r.end_date, r.total_amount, r.status, r.created_at,
          d.id as device_id, d.name as device_name, d.category, d.daily_rate,
          u.id as user_id, u.full_name as user_name, u.email as user_email, u.phone as user_phone
          FROM rentals r
          JOIN devices d ON r.device_id = d.id
          JOIN users u ON r.user_id = u.id
          WHERE d.vendor_id = $vendor_id";

if ($status_filter) {
    $query .= " AND r.status = '$status_filter'";
}

$query .= " ORDER BY r.created_at DESC";

$result = $conn->query($query);

$rentals = array();
if ($result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $rentals[] = $row;
    }
}

echo json_encode([
    "success" => true,
    "count" => count($rentals),
    "rentals" => $rentals
]);

$conn->close();
?>

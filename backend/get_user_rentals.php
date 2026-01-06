<?php
/**
 * Get all rentals for a user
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

$query = "SELECT r.id, r.start_date, r.end_date, r.total_amount, r.status, r.created_at,
          d.id as device_id, d.name as device_name, d.category, d.daily_rate,
          v.id as vendor_id, v.company_name as vendor_company_name
          FROM rentals r
          JOIN devices d ON r.device_id = d.id
          JOIN vendors v ON d.vendor_id = v.id
          WHERE r.user_id = $user_id";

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

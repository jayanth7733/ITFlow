<?php
/**
 * Get All Rentals (Admin)
 * Returns all device rentals for admin dashboard
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

// Optional status filter
$statusFilter = "";
if (isset($data->status) && !empty($data->status)) {
    $status = $conn->real_escape_string($data->status);
    $statusFilter = "WHERE r.status = '$status'";
}

// Get all rentals with user and device info
$query = "SELECT r.*, 
          u.full_name as user_name, u.email as user_email,
          d.name as device_name, d.category, d.daily_rate, d.image_url,
          v.company_name as vendor_company_name
          FROM rentals r
          LEFT JOIN users u ON r.user_id = u.id
          LEFT JOIN devices d ON r.device_id = d.id
          LEFT JOIN vendors v ON d.vendor_id = v.id
          $statusFilter
          ORDER BY r.created_at DESC
          LIMIT 100";

$result = $conn->query($query);

$rentals = [];
if ($result && $result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $rentals[] = $row;
    }
}

// Get stats
$statsQuery = "SELECT 
    COUNT(*) as total_rentals,
    SUM(CASE WHEN status = 'active' THEN 1 ELSE 0 END) as active_rentals,
    SUM(CASE WHEN status = 'pending' THEN 1 ELSE 0 END) as pending_rentals,
    SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completed_rentals,
    SUM(total_amount) as total_revenue
    FROM rentals";

$statsResult = $conn->query($statsQuery);
$stats = $statsResult ? $statsResult->fetch_assoc() : null;

echo json_encode([
    "success" => true,
    "count" => count($rentals),
    "rentals" => $rentals,
    "stats" => $stats
]);

$conn->close();
?>

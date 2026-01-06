<?php
/**
 * Get single rental details
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->rental_id)) {
    echo json_encode(["success" => false, "message" => "Rental ID is required"]);
    exit();
}

$rental_id = intval($data->rental_id);

$query = "SELECT r.id, r.user_id, r.start_date, r.end_date, r.total_amount, r.status, r.created_at,
          d.id as device_id, d.name as device_name, d.category, d.daily_rate, d.description,
          v.id as vendor_id, v.company_name as vendor_name, v.owner_name as contact_person, v.phone as vendor_phone, v.email as vendor_email,
          u.full_name as user_name, u.email as user_email, u.phone as user_phone
          FROM rentals r
          JOIN devices d ON r.device_id = d.id
          JOIN vendors v ON d.vendor_id = v.id
          JOIN users u ON r.user_id = u.id
          WHERE r.id = $rental_id LIMIT 1";

$result = $conn->query($query);

if ($result->num_rows > 0) {
    $rental = $result->fetch_assoc();
    echo json_encode([
        "success" => true,
        "rental" => $rental
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Rental not found"
    ]);
}

$conn->close();
?>

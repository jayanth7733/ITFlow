<?php
/**
 * Get all available properties for users
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$query = "SELECT p.*, v.company_name as vendor_name, v.rating as vendor_rating
          FROM rental_properties p
          JOIN vendors v ON p.vendor_id = v.id
          WHERE p.status = 'available' AND v.verification_status = 'verified'
          ORDER BY p.created_at DESC";

$result = $conn->query($query);

$properties = array();
if ($result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $properties[] = $row;
    }
}

echo json_encode([
    "success" => true,
    "count" => count($properties),
    "properties" => $properties
]);

$conn->close();
?>

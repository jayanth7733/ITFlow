<?php
/**
 * Get Pending Vendors for Admin Approval
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

// Get vendors with pending verification status
$query = "SELECT id, company_name, owner_name as contact_person, email, phone, gst_number, is_verified, rating, service_type, id_proof_url, created_at 
          FROM vendors 
          WHERE verification_status = 'pending' 
          ORDER BY created_at DESC";

$result = $conn->query($query);

$vendors = array();

if ($result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $vendors[] = $row;
    }
}

echo json_encode([
    "success" => true,
    "count" => count($vendors),
    "vendors" => $vendors
]);

$conn->close();
?>

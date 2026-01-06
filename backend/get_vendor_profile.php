<?php
/**
 * Get Vendor Profile by ID
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->vendor_id)) {
    echo json_encode([
        "success" => false,
        "message" => "Vendor ID is required"
    ]);
    exit();
}

$vendor_id = intval($data->vendor_id);

$query = "SELECT id, company_name, owner_name as contact_person, email, phone, gst_number, address, service_type,
          is_verified, verification_status, rejection_reason, id_proof_url, rating, profile_image, created_at 
          FROM vendors WHERE id = $vendor_id LIMIT 1";

$result = $conn->query($query);

if ($result->num_rows > 0) {
    $vendor = $result->fetch_assoc();
    echo json_encode([
        "success" => true,
        "vendor" => $vendor
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Vendor not found"
    ]);
}

$conn->close();
?>

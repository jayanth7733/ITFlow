<?php
/**
 * Update Vendor Profile
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

// Validate
if (empty($data->vendor_id)) {
    echo json_encode([
        "success" => false,
        "message" => "Vendor ID is required"
    ]);
    exit();
}

$vendor_id = intval($data->vendor_id);

// Build update query dynamically
$updates = array();

if (!empty($data->company_name)) {
    $company_name = $conn->real_escape_string($data->company_name);
    $updates[] = "company_name = '$company_name'";
}

// Accept contact_person from Kotlin or owner_name from other sources
$owner_input = isset($data->contact_person) ? $data->contact_person : (isset($data->owner_name) ? $data->owner_name : '');
if (!empty($owner_input)) {
    $owner_name = $conn->real_escape_string($owner_input);
    $updates[] = "owner_name = '$owner_name'";
}

if (!empty($data->phone)) {
    $phone = $conn->real_escape_string($data->phone);
    $updates[] = "phone = '$phone'";
}

if (!empty($data->gst_number)) {
    $gst_number = $conn->real_escape_string($data->gst_number);
    $updates[] = "gst_number = '$gst_number'";
}

if (!empty($data->address)) {
    $address = $conn->real_escape_string($data->address);
    $updates[] = "address = '$address'";
}

if (!empty($data->service_type)) {
    $service_type = $conn->real_escape_string($data->service_type);
    $updates[] = "service_type = '$service_type'";
}

// Handle ID proof update
if (!empty($data->id_proof_url)) {
    // Ensure column exists
    $checkColumn = $conn->query("SHOW COLUMNS FROM vendors LIKE 'id_proof_url'");
    if ($checkColumn->num_rows == 0) {
        $conn->query("ALTER TABLE vendors ADD COLUMN id_proof_url VARCHAR(500) DEFAULT NULL");
    }
    
    $id_proof_url = $conn->real_escape_string($data->id_proof_url);
    $updates[] = "id_proof_url = '$id_proof_url'";
    
    // Check if vendor was rejected - if so, set back to pending for re-review
    $statusCheck = $conn->query("SELECT verification_status FROM vendors WHERE id = $vendor_id");
    if ($statusCheck && $row = $statusCheck->fetch_assoc()) {
        if ($row['verification_status'] === 'rejected') {
            $updates[] = "verification_status = 'pending'";
            $updates[] = "is_verified = 0";
            $updates[] = "rejection_reason = NULL";
        }
    }
}

if (count($updates) == 0) {
    echo json_encode([
        "success" => false,
        "message" => "No fields to update"
    ]);
    exit();
}

$update_string = implode(", ", $updates);
$query = "UPDATE vendors SET $update_string WHERE id = $vendor_id";

if ($conn->query($query) === TRUE) {
    if ($conn->affected_rows > 0) {
        echo json_encode([
            "success" => true,
            "message" => "Profile updated successfully"
        ]);
    } else {
        echo json_encode([
            "success" => true,
            "message" => "No changes made"
        ]);
    }
} else {
    echo json_encode([
        "success" => false,
        "message" => "Update failed: " . $conn->error
    ]);
}

$conn->close();
?>

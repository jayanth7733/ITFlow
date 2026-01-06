<?php
/**
 * Approve or Reject Vendor
 * With rejection reason support
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

// Validate
if (empty($data->vendor_id) || empty($data->action)) {
    echo json_encode([
        "success" => false,
        "message" => "Vendor ID and action are required"
    ]);
    exit();
}

$vendor_id = intval($data->vendor_id);
$action = $conn->real_escape_string($data->action);
$rejection_reason = isset($data->rejection_reason) ? $conn->real_escape_string($data->rejection_reason) : null;

// Validate action
if (!in_array($action, ['approve', 'reject'])) {
    echo json_encode([
        "success" => false,
        "message" => "Invalid action. Use 'approve' or 'reject'"
    ]);
    exit();
}

// Set status based on action
$status = ($action == 'approve') ? 'verified' : 'rejected';
$is_verified = ($action == 'approve') ? 1 : 0;

// Check if rejection_reason column exists, add it if not
$check_column = $conn->query("SHOW COLUMNS FROM vendors LIKE 'rejection_reason'");
if ($check_column->num_rows == 0) {
    $conn->query("ALTER TABLE vendors ADD COLUMN rejection_reason TEXT DEFAULT NULL");
}

// Update vendor with rejection reason if rejecting
if ($action == 'reject' && $rejection_reason) {
    $query = "UPDATE vendors SET verification_status = '$status', is_verified = $is_verified, rejection_reason = '$rejection_reason' WHERE id = $vendor_id";
} else {
    // Clear rejection reason when approving
    $query = "UPDATE vendors SET verification_status = '$status', is_verified = $is_verified, rejection_reason = NULL WHERE id = $vendor_id";
}

if ($conn->query($query) === TRUE) {
    if ($conn->affected_rows > 0) {
        $message = ($action == 'approve') ? "Vendor approved successfully" : "Vendor rejected";
        echo json_encode([
            "success" => true,
            "message" => $message
        ]);
    } else {
        echo json_encode([
            "success" => false,
            "message" => "Vendor not found"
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

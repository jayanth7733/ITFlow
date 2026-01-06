<?php
/**
 * Update Support Ticket
 * Vendor responds to or resolves a ticket
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->ticket_id)) {
    echo json_encode(["success" => false, "message" => "Ticket ID is required"]);
    exit();
}

$ticket_id = intval($data->ticket_id);
$vendor_id = isset($data->vendor_id) ? intval($data->vendor_id) : 0;

// Verify vendor owns this ticket
if ($vendor_id > 0) {
    $verify = $conn->query("SELECT id FROM support_tickets WHERE id = $ticket_id AND vendor_id = $vendor_id");
    if ($verify->num_rows == 0) {
        echo json_encode(["success" => false, "message" => "Ticket not found or not authorized"]);
        exit();
    }
}

$updates = array();

// Update status if provided
if (isset($data->status)) {
    $status = $conn->real_escape_string($data->status);
    $valid_statuses = ['open', 'in_progress', 'resolved', 'closed'];
    if (in_array($status, $valid_statuses)) {
        $updates[] = "status = '$status'";
        if ($status == 'resolved' || $status == 'closed') {
            $updates[] = "resolved_at = NOW()";
        }
    }
}

// Update vendor response if provided
if (isset($data->vendor_response)) {
    $response = $conn->real_escape_string($data->vendor_response);
    $updates[] = "vendor_response = '$response'";
    // Auto set to in_progress if responding
    $updates[] = "status = CASE WHEN status = 'open' THEN 'in_progress' ELSE status END";
}

if (empty($updates)) {
    echo json_encode(["success" => false, "message" => "No updates provided"]);
    exit();
}

$query = "UPDATE support_tickets SET " . implode(", ", $updates) . " WHERE id = $ticket_id";

if ($conn->query($query) === TRUE) {
    // Get updated ticket
    $result = $conn->query("SELECT * FROM support_tickets WHERE id = $ticket_id");
    $ticket = $result->fetch_assoc();
    
    echo json_encode([
        "success" => true,
        "message" => "Ticket updated successfully",
        "ticket" => $ticket
    ]);
} else {
    echo json_encode(["success" => false, "message" => "Update failed: " . $conn->error]);
}

$conn->close();
?>

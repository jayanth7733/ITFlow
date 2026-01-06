<?php
/**
 * Update Tender (Admin status update, award winner)
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->tender_id)) {
    echo json_encode(["success" => false, "message" => "Tender ID is required"]);
    exit();
}

$tender_id = intval($data->tender_id);
$updates = [];

if (isset($data->status)) $updates[] = "status = '" . $conn->real_escape_string($data->status) . "'";

// If awarding winner
if (isset($data->winner_vendor_id) && isset($data->winning_bid)) {
    $updates[] = "winner_vendor_id = " . intval($data->winner_vendor_id);
    $updates[] = "winning_bid = " . floatval($data->winning_bid);
    $updates[] = "status = 'awarded'";
}

if (empty($updates)) {
    echo json_encode(["success" => false, "message" => "No updates provided"]);
    exit();
}

$query = "UPDATE tenders SET " . implode(", ", $updates) . " WHERE id = $tender_id";

if ($conn->query($query) === TRUE) {
    echo json_encode(["success" => true, "message" => "Tender updated successfully"]);
} else {
    echo json_encode(["success" => false, "message" => "Update failed: " . $conn->error]);
}

$conn->close();
?>

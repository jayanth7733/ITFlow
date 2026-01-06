<?php
/**
 * Submit bid for tender
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->tender_id) || empty($data->vendor_id) || empty($data->bid_amount)) {
    echo json_encode([
        "success" => false,
        "message" => "Tender ID, vendor ID, and bid amount are required"
    ]);
    exit();
}

$tender_id = intval($data->tender_id);
$vendor_id = intval($data->vendor_id);
$bid_amount = floatval($data->bid_amount);
$notes = isset($data->notes) ? $conn->real_escape_string($data->notes) : null;
$notes_sql = $notes ? "'$notes'" : "NULL";

// Check if tender is open and valid
$check_query = "SELECT status, bid_end_time, base_price FROM tenders WHERE id = $tender_id";
$result = $conn->query($check_query);

if ($result->num_rows == 0) {
    echo json_encode(["success" => false, "message" => "Tender not found"]);
    exit();
}

$tender = $result->fetch_assoc();
$current_time = date('Y-m-d H:i:s');

if ($tender['status'] != 'open' || $tender['bid_end_time'] < $current_time) {
    echo json_encode(["success" => false, "message" => "Bidding is closed for this tender"]);
    exit();
}

// Check if vendor already bid
$bid_check = "SELECT id FROM tender_bids WHERE tender_id = $tender_id AND vendor_id = $vendor_id";
if ($conn->query($bid_check)->num_rows > 0) {
    echo json_encode(["success" => false, "message" => "You have already placed a bid"]);
    exit();
}

$query = "INSERT INTO tender_bids (tender_id, vendor_id, bid_amount, notes)
          VALUES ($tender_id, $vendor_id, $bid_amount, $notes_sql)";

if ($conn->query($query) === TRUE) {
    echo json_encode([
        "success" => true,
        "message" => "Bid placed successfully"
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Failed to place bid: " . $conn->error
    ]);
}

$conn->close();
?>

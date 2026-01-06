<?php
/**
 * Get vendor's bids
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->vendor_id)) {
    echo json_encode(["success" => false, "message" => "Vendor ID is required"]);
    exit();
}

$vendor_id = intval($data->vendor_id);

$query = "SELECT b.*, t.title as tender_title, t.bid_end_time, t.status as tender_status, t.winner_vendor_id
          FROM tender_bids b
          JOIN tenders t ON b.tender_id = t.id
          WHERE b.vendor_id = $vendor_id
          ORDER BY b.bid_time DESC";

$result = $conn->query($query);

$bids = array();
if ($result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $bids[] = $row;
    }
}

echo json_encode([
    "success" => true,
    "count" => count($bids),
    "bids" => $bids
]);

$conn->close();
?>

<?php
/**
 * Get bids for a specific tender (Admin view)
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

$query = "SELECT b.*, t.title as tender_title, t.status as tender_status, t.bid_end_time, t.winner_vendor_id,
          v.company_name as vendor_name, v.rating as vendor_rating, v.phone as vendor_phone, v.email as vendor_email
          FROM tender_bids b 
          JOIN vendors v ON b.vendor_id = v.id
          JOIN tenders t ON b.tender_id = t.id
          WHERE b.tender_id = $tender_id
          ORDER BY b.bid_amount DESC";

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

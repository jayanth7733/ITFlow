<?php
/**
 * Get all tenders for Admin
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$query = "SELECT t.*, v.company_name as winner_name,
          (SELECT COUNT(*) FROM tender_bids WHERE tender_id = t.id) as bid_count,
          (SELECT MAX(bid_amount) FROM tender_bids WHERE tender_id = t.id) as highest_bid
          FROM tenders t
          LEFT JOIN vendors v ON t.winner_vendor_id = v.id
          ORDER BY t.created_at DESC";

$result = $conn->query($query);

$tenders = array();
if ($result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $tenders[] = $row;
    }
}

echo json_encode([
    "success" => true,
    "count" => count($tenders),
    "tenders" => $tenders
]);

$conn->close();
?>

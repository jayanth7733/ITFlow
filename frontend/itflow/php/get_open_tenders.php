<?php
/**
 * Get all tenders for vendors to bid on
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$current_time = date('Y-m-d H:i:s');

// Only open tenders that haven't expired
$query = "SELECT t.*, 
          (SELECT COUNT(*) FROM tender_bids WHERE tender_id = t.id) as bid_count
          FROM tenders t
          WHERE t.status = 'open' AND t.bid_end_time > '$current_time'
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

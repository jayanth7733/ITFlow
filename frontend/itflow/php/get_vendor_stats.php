<?php
/**
 * Get Vendor Stats for Admin Dashboard
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

// Get counts
$pending_query = "SELECT COUNT(*) as count FROM vendors WHERE verification_status = 'pending'";
$active_query = "SELECT COUNT(*) as count FROM vendors WHERE verification_status = 'verified'";
$rejected_query = "SELECT COUNT(*) as count FROM vendors WHERE verification_status = 'rejected'";
$total_query = "SELECT COUNT(*) as count FROM vendors";

$pending = $conn->query($pending_query)->fetch_assoc()['count'];
$active = $conn->query($active_query)->fetch_assoc()['count'];
$rejected = $conn->query($rejected_query)->fetch_assoc()['count'];
$total = $conn->query($total_query)->fetch_assoc()['count'];

echo json_encode([
    "success" => true,
    "stats" => [
        "pending" => intval($pending),
        "active" => intval($active),
        "rejected" => intval($rejected),
        "total" => intval($total)
    ]
]);

$conn->close();
?>

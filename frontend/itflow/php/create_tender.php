<?php
/**
 * Create Tender (Admin only)
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->title) || empty($data->base_price) || empty($data->bid_start_time) || empty($data->bid_end_time)) {
    echo json_encode([
        "success" => false,
        "message" => "Title, base price, start time, and end time are required"
    ]);
    exit();
}

$title = $conn->real_escape_string($data->title);
$description = isset($data->description) ? $conn->real_escape_string($data->description) : null;
$category = isset($data->category) ? $conn->real_escape_string($data->category) : null;
$quantity = isset($data->quantity) ? intval($data->quantity) : 1;
$base_price = floatval($data->base_price);
$bid_start_time = $conn->real_escape_string($data->bid_start_time);
$bid_end_time = $conn->real_escape_string($data->bid_end_time);
$status = isset($data->status) ? $conn->real_escape_string($data->status) : 'draft';

$desc_sql = $description ? "'$description'" : "NULL";
$cat_sql = $category ? "'$category'" : "NULL";

$query = "INSERT INTO tenders (title, description, category, quantity, base_price, bid_start_time, bid_end_time, status)
          VALUES ('$title', $desc_sql, $cat_sql, $quantity, $base_price, '$bid_start_time', '$bid_end_time', '$status')";

if ($conn->query($query) === TRUE) {
    echo json_encode([
        "success" => true,
        "message" => "Tender created successfully",
        "tender_id" => $conn->insert_id
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Failed to create tender: " . $conn->error
    ]);
}

$conn->close();
?>

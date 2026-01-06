<?php
/**
 * Get vendor's rental properties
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

$query = "SELECT * FROM rental_properties WHERE vendor_id = $vendor_id ORDER BY created_at DESC";
$result = $conn->query($query);

$properties = array();
if ($result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $properties[] = $row;
    }
}

echo json_encode([
    "success" => true,
    "count" => count($properties),
    "properties" => $properties
]);

$conn->close();
?>

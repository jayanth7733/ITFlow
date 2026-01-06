<?php
/**
 * Get Chat Messages
 * Get all messages between a user and vendor
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");

// Handle preflight
if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

// Use isset for numeric fields (empty(0) returns true in PHP)
if (!isset($data->user_id) || !isset($data->vendor_id)) {
    echo json_encode(["success" => false, "message" => "User ID and Vendor ID are required"]);
    exit();
}


$user_id = intval($data->user_id);
$vendor_id = intval($data->vendor_id);

// Get messages between this user and vendor (both directions)
$query = "SELECT * FROM chat_messages 
          WHERE (sender_type = 'user' AND sender_id = $user_id AND receiver_type = 'vendor' AND receiver_id = $vendor_id)
             OR (sender_type = 'vendor' AND sender_id = $vendor_id AND receiver_type = 'user' AND receiver_id = $user_id)
          ORDER BY created_at ASC";

$result = $conn->query($query);

$messages = array();
if ($result && $result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $messages[] = $row;
    }
}

// Mark messages as read for the requester
$requester_type = isset($data->requester_type) ? $conn->real_escape_string($data->requester_type) : 'user';
$requester_id = $requester_type == 'user' ? $user_id : $vendor_id;

$update_query = "UPDATE chat_messages SET is_read = TRUE 
                 WHERE receiver_type = '$requester_type' AND receiver_id = $requester_id 
                 AND is_read = FALSE";
$conn->query($update_query);

echo json_encode([
    "success" => true,
    "count" => count($messages),
    "messages" => $messages
]);

$conn->close();
?>

<?php
/**
 * Send Chat Message
 * User or Vendor sends a message to the other party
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
if (!isset($data->sender_type) || !isset($data->sender_id) || 
    !isset($data->receiver_type) || !isset($data->receiver_id) || !isset($data->message) ||
    $data->sender_type === '' || $data->message === '') {
    echo json_encode(["success" => false, "message" => "All fields are required"]);
    exit();
}


$sender_type = $conn->real_escape_string($data->sender_type);
$sender_id = intval($data->sender_id);
$receiver_type = $conn->real_escape_string($data->receiver_type);
$receiver_id = intval($data->receiver_id);
$message = $conn->real_escape_string($data->message);

// Validate types
if (!in_array($sender_type, ['user', 'vendor']) || !in_array($receiver_type, ['user', 'vendor'])) {
    echo json_encode(["success" => false, "message" => "Invalid sender or receiver type"]);
    exit();
}

$query = "INSERT INTO chat_messages (sender_type, sender_id, receiver_type, receiver_id, message)
          VALUES ('$sender_type', $sender_id, '$receiver_type', $receiver_id, '$message')";

if ($conn->query($query) === TRUE) {
    echo json_encode([
        "success" => true,
        "message" => "Message sent",
        "message_id" => $conn->insert_id
    ]);
} else {
    echo json_encode(["success" => false, "message" => "Failed: " . $conn->error]);
}

$conn->close();
?>

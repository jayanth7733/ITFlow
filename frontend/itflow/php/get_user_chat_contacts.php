<?php
/**
 * Get User's Chat Contacts
 * Returns list of vendors the user has active bookings with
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
if (!isset($data->user_id)) {
    echo json_encode(["success" => false, "message" => "User ID is required"]);
    exit();
}

$user_id = intval($data->user_id);

// Get vendors from device rentals
$rentals_query = "SELECT DISTINCT v.id as vendor_id, v.company_name, v.email, v.phone,
                  d.name as item_name, 'device' as booking_type, r.id as booking_id, r.status
                  FROM rentals r
                  JOIN devices d ON r.device_id = d.id
                  JOIN vendors v ON d.vendor_id = v.id
                  WHERE r.user_id = $user_id AND r.status IN ('active', 'pending')";

// Get vendors from space bookings
$bookings_query = "SELECT DISTINCT v.id as vendor_id, v.company_name, v.email, v.phone,
                   p.name as item_name, 'space' as booking_type, b.id as booking_id, b.status
                   FROM space_bookings b
                   JOIN rental_properties p ON b.property_id = p.id
                   JOIN vendors v ON p.vendor_id = v.id
                   WHERE b.user_id = $user_id AND b.status IN ('active', 'confirmed', 'pending')";

$combined_query = "($rentals_query) UNION ($bookings_query) ORDER BY vendor_id";

$result = $conn->query($combined_query);

$contacts = array();
$vendor_ids = array();

if ($result && $result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $vid = $row['vendor_id'];
        if (!in_array($vid, $vendor_ids)) {
            $vendor_ids[] = $vid;
            
            // Get unread message count
            $unread_query = "SELECT COUNT(*) as unread FROM chat_messages 
                            WHERE sender_type = 'vendor' AND sender_id = $vid 
                            AND receiver_type = 'user' AND receiver_id = $user_id 
                            AND is_read = FALSE";
            $unread_result = $conn->query($unread_query);
            $unread = $unread_result->fetch_assoc()['unread'];
            
            // Get last message
            $last_msg_query = "SELECT message, created_at FROM chat_messages 
                              WHERE (sender_type = 'user' AND sender_id = $user_id AND receiver_type = 'vendor' AND receiver_id = $vid)
                                 OR (sender_type = 'vendor' AND sender_id = $vid AND receiver_type = 'user' AND receiver_id = $user_id)
                              ORDER BY created_at DESC LIMIT 1";
            $last_msg_result = $conn->query($last_msg_query);
            $last_message = $last_msg_result->num_rows > 0 ? $last_msg_result->fetch_assoc() : null;
            
            $contacts[] = [
                'vendor_id' => intval($vid),
                'company_name' => $row['company_name'],
                'email' => $row['email'],
                'phone' => $row['phone'],
                'item_name' => $row['item_name'],
                'booking_type' => $row['booking_type'],
                'unread_count' => intval($unread),
                'last_message' => $last_message ? $last_message['message'] : null,
                'last_message_time' => $last_message ? $last_message['created_at'] : null
            ];
        }
    }
}

echo json_encode([
    "success" => true,
    "count" => count($contacts),
    "contacts" => $contacts
]);

$conn->close();
?>

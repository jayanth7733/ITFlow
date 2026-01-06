<?php
/**
 * Get Vendor's Chat Contacts
 * Returns list of users who have active bookings with this vendor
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
if (!isset($data->vendor_id)) {
    echo json_encode(["success" => false, "message" => "Vendor ID is required"]);
    exit();
}

$vendor_id = intval($data->vendor_id);

// Get users from device rentals
$rentals_query = "SELECT DISTINCT u.id as user_id, u.full_name, u.email, u.phone,
                  d.name as item_name, 'device' as booking_type, r.id as booking_id, r.status
                  FROM rentals r
                  JOIN devices d ON r.device_id = d.id
                  JOIN users u ON r.user_id = u.id
                  WHERE d.vendor_id = $vendor_id AND r.status IN ('active', 'pending')";

// Get users from space bookings
$bookings_query = "SELECT DISTINCT u.id as user_id, u.full_name, u.email, u.phone,
                   p.name as item_name, 'space' as booking_type, b.id as booking_id, b.status
                   FROM space_bookings b
                   JOIN rental_properties p ON b.property_id = p.id
                   JOIN users u ON b.user_id = u.id
                   WHERE p.vendor_id = $vendor_id AND b.status IN ('active', 'confirmed', 'pending')";

$combined_query = "($rentals_query) UNION ($bookings_query) ORDER BY user_id";

$result = $conn->query($combined_query);

$contacts = array();
$user_ids = array();

if ($result && $result->num_rows > 0) {
    while ($row = $result->fetch_assoc()) {
        $uid = $row['user_id'];
        if (!in_array($uid, $user_ids)) {
            $user_ids[] = $uid;
            
            // Get unread message count
            $unread_query = "SELECT COUNT(*) as unread FROM chat_messages 
                            WHERE sender_type = 'user' AND sender_id = $uid 
                            AND receiver_type = 'vendor' AND receiver_id = $vendor_id 
                            AND is_read = FALSE";
            $unread_result = $conn->query($unread_query);
            $unread = $unread_result->fetch_assoc()['unread'];
            
            // Get last message
            $last_msg_query = "SELECT message, created_at FROM chat_messages 
                              WHERE (sender_type = 'vendor' AND sender_id = $vendor_id AND receiver_type = 'user' AND receiver_id = $uid)
                                 OR (sender_type = 'user' AND sender_id = $uid AND receiver_type = 'vendor' AND receiver_id = $vendor_id)
                              ORDER BY created_at DESC LIMIT 1";
            $last_msg_result = $conn->query($last_msg_query);
            $last_message = $last_msg_result->num_rows > 0 ? $last_msg_result->fetch_assoc() : null;
            
            $contacts[] = [
                'user_id' => intval($uid),
                'full_name' => $row['full_name'],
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

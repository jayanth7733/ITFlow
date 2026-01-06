<?php
/**
 * Delete Device - with rental check
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->device_id)) {
    echo json_encode([
        "success" => false,
        "message" => "Device ID is required"
    ]);
    exit();
}

$device_id = intval($data->device_id);

// Check if device has any rentals
$rental_check = "SELECT COUNT(*) as count, 
                 SUM(CASE WHEN status = 'pending' THEN 1 ELSE 0 END) as pending,
                 SUM(CASE WHEN status = 'active' THEN 1 ELSE 0 END) as active,
                 SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completed,
                 SUM(CASE WHEN status = 'cancelled' THEN 1 ELSE 0 END) as cancelled
                 FROM rentals WHERE device_id = $device_id";

$result = $conn->query($rental_check);
$rental_info = $result->fetch_assoc();

if ($rental_info['count'] > 0) {
    // Build a descriptive message
    $reasons = [];
    
    if ($rental_info['active'] > 0) {
        $reasons[] = $rental_info['active'] . " active rental(s)";
    }
    if ($rental_info['pending'] > 0) {
        $reasons[] = $rental_info['pending'] . " pending booking(s)";
    }
    if ($rental_info['completed'] > 0) {
        $reasons[] = $rental_info['completed'] . " completed rental(s)";
    }
    if ($rental_info['cancelled'] > 0) {
        $reasons[] = $rental_info['cancelled'] . " cancelled booking(s)";
    }
    
    $reason_text = implode(", ", $reasons);
    
    echo json_encode([
        "success" => false,
        "message" => "Cannot delete device. It has rental history: " . $reason_text . ". Consider marking as unavailable instead.",
        "has_rentals" => true,
        "rental_count" => intval($rental_info['count'])
    ]);
    exit();
}

// No rentals - safe to delete
$query = "DELETE FROM devices WHERE id = $device_id";

if ($conn->query($query) === TRUE) {
    if ($conn->affected_rows > 0) {
        echo json_encode([
            "success" => true,
            "message" => "Device deleted successfully"
        ]);
    } else {
        echo json_encode([
            "success" => false,
            "message" => "Device not found"
        ]);
    }
} else {
    echo json_encode([
        "success" => false,
        "message" => "Delete failed: " . $conn->error
    ]);
}

$conn->close();
?>

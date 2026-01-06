<?php
/**
 * Update User Profile
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->user_id)) {
    echo json_encode([
        "success" => false,
        "message" => "User ID is required"
    ]);
    exit();
}

$user_id = intval($data->user_id);

// Build update query
$updates = array();

if (!empty($data->full_name)) {
    $full_name = $conn->real_escape_string($data->full_name);
    $updates[] = "full_name = '$full_name'";
}

if (!empty($data->phone)) {
    $phone = $conn->real_escape_string($data->phone);
    $updates[] = "phone = '$phone'";
}

if (!empty($data->aadhaar)) {
    $aadhaar = $conn->real_escape_string($data->aadhaar);
    $updates[] = "aadhaar = '$aadhaar'";
}

if (!empty($data->role)) {
    $role = $conn->real_escape_string($data->role);
    $updates[] = "role = '$role'";
}

if (count($updates) == 0) {
    echo json_encode([
        "success" => false,
        "message" => "No fields to update"
    ]);
    exit();
}

$update_string = implode(", ", $updates);
$query = "UPDATE users SET $update_string WHERE id = $user_id";

if ($conn->query($query) === TRUE) {
    if ($conn->affected_rows > 0) {
        echo json_encode([
            "success" => true,
            "message" => "Profile updated successfully"
        ]);
    } else {
        echo json_encode([
            "success" => true,
            "message" => "No changes made"
        ]);
    }
} else {
    echo json_encode([
        "success" => false,
        "message" => "Update failed: " . $conn->error
    ]);
}

$conn->close();
?>

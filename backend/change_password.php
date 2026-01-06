<?php
/**
 * Change Password API
 * Allows users and vendors to change their password
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->user_type) || empty($data->user_id) || empty($data->current_password) || empty($data->new_password)) {
    echo json_encode([
        "success" => false,
        "message" => "All fields are required"
    ]);
    exit();
}

$user_type = $conn->real_escape_string($data->user_type); // "user" or "vendor"
$user_id = intval($data->user_id);
$current_password = $data->current_password;
$new_password = $data->new_password;

// Validate new password
if (strlen($new_password) < 6) {
    echo json_encode([
        "success" => false,
        "message" => "New password must be at least 6 characters"
    ]);
    exit();
}

// Get current password from database
$table = ($user_type == "vendor") ? "vendors" : "users";
$query = "SELECT password FROM $table WHERE id = $user_id";
$result = $conn->query($query);

if ($result && $result->num_rows > 0) {
    $row = $result->fetch_assoc();
    $stored_password = $row['password'];
    
    // Check if current password matches
    // Support both hashed and plain text (for backwards compatibility)
    $password_matches = false;
    if (password_verify($current_password, $stored_password)) {
        $password_matches = true;
    } elseif ($current_password === $stored_password) {
        $password_matches = true;
    }
    
    if (!$password_matches) {
        echo json_encode([
            "success" => false,
            "message" => "Current password is incorrect"
        ]);
        exit();
    }
    
    // Hash new password and update
    $hashed_password = password_hash($new_password, PASSWORD_DEFAULT);
    $update_query = "UPDATE $table SET password = '$hashed_password' WHERE id = $user_id";
    
    if ($conn->query($update_query)) {
        echo json_encode([
            "success" => true,
            "message" => "Password changed successfully"
        ]);
    } else {
        echo json_encode([
            "success" => false,
            "message" => "Failed to update password"
        ]);
    }
} else {
    echo json_encode([
        "success" => false,
        "message" => "User not found"
    ]);
}

$conn->close();
?>

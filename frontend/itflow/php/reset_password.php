<?php
/**
 * Reset Password
 * Updates user password after OTP verification
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

// Validate required fields
if (empty($data->contact) || empty($data->new_password) || empty($data->role)) {
    echo json_encode(["success" => false, "message" => "Email, new password and role are required"]);
    exit();
}

$email = $conn->real_escape_string($data->contact);
$newPassword = $data->new_password;
$role = $conn->real_escape_string($data->role);

// Check if OTP was verified
$result = $conn->query("SELECT * FROM password_reset_otps WHERE email = '$email' AND is_verified = 1");

if ($result->num_rows === 0) {
    echo json_encode(["success" => false, "message" => "Please verify OTP first"]);
    exit();
}

// Determine table based on role
$table = '';
if ($role === 'user' || $role === 'User') {
    $table = 'users';
} elseif ($role === 'vendor' || $role === 'Vendor') {
    $table = 'vendors';
} elseif ($role === 'admin' || $role === 'Admin') {
    $table = 'admins';
} else {
    echo json_encode(["success" => false, "message" => "Invalid role"]);
    exit();
}

// Hash new password
$hashedPassword = password_hash($newPassword, PASSWORD_DEFAULT);

// Update password
$updateQuery = "UPDATE $table SET password = '$hashedPassword' WHERE email = '$email'";

if ($conn->query($updateQuery)) {
    // Delete OTP record
    $conn->query("DELETE FROM password_reset_otps WHERE email = '$email'");
    
    echo json_encode([
        "success" => true, 
        "message" => "Password reset successfully! Please login with your new password."
    ]);
} else {
    echo json_encode(["success" => false, "message" => "Failed to reset password"]);
}

$conn->close();
?>

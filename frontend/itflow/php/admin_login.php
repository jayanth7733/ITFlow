<?php
/**
 * Admin Login
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

session_start();
include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->email) || empty($data->password)) {
    echo json_encode(["success" => false, "message" => "Email and password are required"]);
    exit();
}

$email = $conn->real_escape_string($data->email);

// Check hardcoded admin or database admin table
// For simplicity, use hardcoded admin (can be extended to admin table)
$admin_email = "admin@gmail.com";
$admin_password = "admin";

if ($email === $admin_email && $data->password === $admin_password) {
    // Set admin session
    $_SESSION['admin_id'] = 1;
    $_SESSION['admin_email'] = $admin_email;
    $_SESSION['admin_role'] = 'Admin';
    
    echo json_encode([
        "success" => true,
        "message" => "Admin login successful",
        "user_id" => 1,
        "role" => "Admin",
        "full_name" => "Administrator"
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Invalid admin credentials"
    ]);
}

$conn->close();
?>

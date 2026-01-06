<?php
/**
 * User Registration
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

// Validate
if (empty($data->full_name) || empty($data->email) || empty($data->phone) || empty($data->password) || empty($data->role)) {
    echo json_encode(["success" => false, "message" => "Please fill all required fields"]);
    exit();
}

$valid_roles = ['Student', 'Freelancer', 'Corporate'];
if (!in_array($data->role, $valid_roles)) {
    echo json_encode(["success" => false, "message" => "Invalid role"]);
    exit();
}

// Check email exists
$email = $conn->real_escape_string($data->email);
$check = $conn->query("SELECT id FROM users WHERE email = '$email'");
if ($check->num_rows > 0) {
    echo json_encode(["success" => false, "message" => "Email already registered"]);
    exit();
}

// Insert
$name = $conn->real_escape_string($data->full_name);
$phone = $conn->real_escape_string($data->phone);
$aadhaar = isset($data->aadhaar) ? $conn->real_escape_string($data->aadhaar) : '';
$role = $conn->real_escape_string($data->role);
$password = password_hash($data->password, PASSWORD_DEFAULT);

$query = "INSERT INTO users (full_name, email, phone, aadhaar, password, role) VALUES ('$name', '$email', '$phone', '$aadhaar', '$password', '$role')";

if ($conn->query($query)) {
    echo json_encode(["success" => true, "message" => "Account created successfully", "user_id" => $conn->insert_id]);
} else {
    echo json_encode(["success" => false, "message" => "Registration failed"]);
}

$conn->close();
?>

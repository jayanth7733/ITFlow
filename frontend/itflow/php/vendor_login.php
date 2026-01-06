<?php
/**
 * Vendor Login
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

session_start();
include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

if (empty($data->email) || empty($data->password)) {
    echo json_encode(["success" => false, "message" => "Email and password required"]);
    exit();
}

$email = $conn->real_escape_string($data->email);
$result = $conn->query("SELECT * FROM vendors WHERE email = '$email' LIMIT 1");

if ($result->num_rows > 0) {
    $vendor = $result->fetch_assoc();
    
    if (password_verify($data->password, $vendor['password'])) {
        // Set session
        $_SESSION['vendor_id'] = $vendor['id'];
        $_SESSION['vendor_email'] = $vendor['email'];
        $_SESSION['vendor_role'] = 'Vendor';
        
        // Return flat response matching Kotlin LoginResponse
        echo json_encode([
            "success" => true,
            "message" => "Login successful",
            "user_id" => intval($vendor['id']),
            "role" => "Vendor",
            "full_name" => $vendor['owner_name'],
            "company_name" => $vendor['company_name']
        ]);
    } else {
        echo json_encode(["success" => false, "message" => "Invalid password"]);
    }
} else {
    echo json_encode(["success" => false, "message" => "Vendor not found"]);
}

$conn->close();
?>

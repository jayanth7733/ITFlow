<?php
/**
 * User Login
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
$result = $conn->query("SELECT * FROM users WHERE email = '$email' LIMIT 1");

if ($result->num_rows > 0) {
    $user = $result->fetch_assoc();
    
    if (password_verify($data->password, $user['password'])) {
        // Set session
        $_SESSION['user_id'] = $user['id'];
        $_SESSION['user_email'] = $user['email'];
        $_SESSION['user_role'] = $user['role'];
        
        // Return flat response matching Kotlin LoginResponse
        echo json_encode([
            "success" => true,
            "message" => "Login successful",
            "user_id" => intval($user['id']),
            "role" => $user['role'],
            "full_name" => $user['full_name']
        ]);
    } else {
        echo json_encode(["success" => false, "message" => "Invalid password"]);
    }
} else {
    echo json_encode(["success" => false, "message" => "User not found"]);
}

$conn->close();
?>

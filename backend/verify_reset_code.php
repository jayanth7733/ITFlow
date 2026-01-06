<?php
/**
 * Verify Password Reset OTP
 * Validates OTP for password reset
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

// Validate required fields
if (empty($data->contact) || empty($data->code) || empty($data->role)) {
    echo json_encode(["success" => false, "message" => "Email, code and role are required"]);
    exit();
}

$email = $conn->real_escape_string($data->contact);
$otp = $conn->real_escape_string($data->code);
$role = $conn->real_escape_string($data->role);

// Get OTP from database
$stmt = $conn->prepare("SELECT * FROM password_reset_otps WHERE email = ? AND otp_code = ? AND is_verified = 0");
$stmt->bind_param("ss", $email, $otp);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows === 0) {
    echo json_encode(["success" => false, "message" => "Invalid OTP code"]);
    exit();
}

$otpRecord = $result->fetch_assoc();

// Check if OTP is expired
if (strtotime($otpRecord['expires_at']) < time()) {
    $conn->query("DELETE FROM password_reset_otps WHERE id = " . $otpRecord['id']);
    echo json_encode(["success" => false, "message" => "OTP has expired. Please request a new one."]);
    exit();
}

// Mark OTP as verified
$conn->query("UPDATE password_reset_otps SET is_verified = 1 WHERE id = " . $otpRecord['id']);

echo json_encode([
    "success" => true, 
    "message" => "OTP verified successfully. You can now reset your password."
]);

$stmt->close();
$conn->close();
?>

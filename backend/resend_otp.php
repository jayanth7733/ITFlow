<?php
/**
 * Resend OTP for Email Verification
 * Generates new OTP and sends email
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';
include_once 'mail_config.php';

$data = json_decode(file_get_contents("php://input"));

// Validate required fields
if (empty($data->email)) {
    echo json_encode(["success" => false, "message" => "Email is required"]);
    exit();
}

$email = $conn->real_escape_string($data->email);

// Check if pending registration exists
$result = $conn->query("SELECT * FROM pending_registrations WHERE email = '$email' AND is_verified = 0");

if ($result->num_rows === 0) {
    echo json_encode(["success" => false, "message" => "No pending registration found for this email"]);
    exit();
}

$pending = $result->fetch_assoc();

// Generate new OTP
$otp = generateOTP();
$expiresAt = date('Y-m-d H:i:s', strtotime('+' . OTP_EXPIRY_MINUTES . ' minutes'));

// Update OTP in database
$stmt = $conn->prepare("UPDATE pending_registrations SET otp_code = ?, expires_at = ?, created_at = NOW() WHERE email = ?");
$stmt->bind_param("sss", $otp, $expiresAt, $email);

if (!$stmt->execute()) {
    echo json_encode(["success" => false, "message" => "Failed to generate new OTP"]);
    exit();
}

// Send OTP email
$userType = $pending['user_type'];
$subject = "ITFlow - Your New Verification Code";
$body = getOTPEmailTemplate($otp, $userType);
$emailResult = sendEmail($email, $subject, $body);

if ($emailResult['success']) {
    echo json_encode([
        "success" => true, 
        "message" => "New OTP sent to your email"
    ]);
} else {
    echo json_encode([
        "success" => true, 
        "message" => "New OTP generated. Check your email (or database for testing).",
        "debug" => $emailResult['message']
    ]);
}

$stmt->close();
$conn->close();
?>

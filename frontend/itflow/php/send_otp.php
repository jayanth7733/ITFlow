<?php
/**
 * Send OTP for Email Verification
 * Generates OTP, stores pending registration, and sends email
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';
include_once 'mail_config.php';

$data = json_decode(file_get_contents("php://input"));

// Validate required fields
if (empty($data->email) || empty($data->user_type)) {
    echo json_encode(["success" => false, "message" => "Email and user type are required"]);
    exit();
}

$email = $conn->real_escape_string($data->email);
$userType = $conn->real_escape_string($data->user_type);

// Validate user type
if (!in_array($userType, ['user', 'vendor'])) {
    echo json_encode(["success" => false, "message" => "Invalid user type"]);
    exit();
}

// Check if email already exists in users/vendors table
if ($userType === 'user') {
    $check = $conn->query("SELECT id FROM users WHERE email = '$email'");
} else {
    $check = $conn->query("SELECT id FROM vendors WHERE email = '$email'");
}

if ($check && $check->num_rows > 0) {
    echo json_encode(["success" => false, "message" => "Email already registered"]);
    exit();
}

// Validate user-specific required fields
if ($userType === 'user') {
    if (empty($data->full_name) || empty($data->phone) || empty($data->password) || empty($data->role)) {
        echo json_encode(["success" => false, "message" => "Please fill all required fields"]);
        exit();
    }
    $valid_roles = ['Student', 'Freelancer', 'Corporate'];
    if (!in_array($data->role, $valid_roles)) {
        echo json_encode(["success" => false, "message" => "Invalid role"]);
        exit();
    }
} else { // vendor
    if (empty($data->company_name) || empty($data->contact_person) || empty($data->phone) || empty($data->password)) {
        echo json_encode(["success" => false, "message" => "Please fill all required fields"]);
        exit();
    }
}

// Generate OTP
$otp = generateOTP();
$expiresAt = date('Y-m-d H:i:s', strtotime('+' . OTP_EXPIRY_MINUTES . ' minutes'));

// Store registration data as JSON
$registrationData = json_encode($data);

// Delete any existing pending registration for this email
$conn->query("DELETE FROM pending_registrations WHERE email = '$email'");

// Insert new pending registration
$stmt = $conn->prepare("INSERT INTO pending_registrations (email, otp_code, user_type, registration_data, expires_at) VALUES (?, ?, ?, ?, ?)");
$stmt->bind_param("sssss", $email, $otp, $userType, $registrationData, $expiresAt);

if (!$stmt->execute()) {
    echo json_encode(["success" => false, "message" => "Failed to process registration"]);
    exit();
}

// Send OTP email
$subject = "ITFlow - Verify Your Email";
$body = getOTPEmailTemplate($otp, $userType);
$emailResult = sendEmail($email, $subject, $body);

if ($emailResult['success']) {
    echo json_encode([
        "success" => true, 
        "message" => "OTP sent to your email",
        "email" => $email
    ]);
} else {
    // Email failed but OTP is stored - for testing purposes, you can still verify
    // In production, you might want to delete the pending registration
    echo json_encode([
        "success" => true, 
        "message" => "OTP generated. Check your email (or database for testing).",
        "email" => $email,
        "debug" => $emailResult['message'] // Remove in production
    ]);
}

$stmt->close();
$conn->close();
?>

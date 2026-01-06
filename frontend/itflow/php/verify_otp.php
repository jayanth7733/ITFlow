<?php
/**
 * Verify OTP and Complete Registration
 * Validates OTP, creates user/vendor account if valid
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

// Validate required fields
if (empty($data->email) || empty($data->otp)) {
    echo json_encode(["success" => false, "message" => "Email and OTP are required"]);
    exit();
}

$email = $conn->real_escape_string($data->email);
$otp = $conn->real_escape_string($data->otp);

// Get pending registration
$stmt = $conn->prepare("SELECT * FROM pending_registrations WHERE email = ? AND otp_code = ? AND is_verified = 0");
$stmt->bind_param("ss", $email, $otp);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows === 0) {
    echo json_encode(["success" => false, "message" => "Invalid OTP code"]);
    exit();
}

$pending = $result->fetch_assoc();

// Check if OTP is expired
if (strtotime($pending['expires_at']) < time()) {
    // Delete expired record
    $conn->query("DELETE FROM pending_registrations WHERE id = " . $pending['id']);
    echo json_encode(["success" => false, "message" => "OTP has expired. Please request a new one."]);
    exit();
}

// Parse registration data
$regData = json_decode($pending['registration_data']);
$userType = $pending['user_type'];

// Create actual user/vendor account
if ($userType === 'user') {
    // Create user account
    $name = $conn->real_escape_string($regData->full_name);
    $phone = $conn->real_escape_string($regData->phone);
    $aadhaar = isset($regData->aadhaar) ? $conn->real_escape_string($regData->aadhaar) : '';
    $role = $conn->real_escape_string($regData->role);
    $password = password_hash($regData->password, PASSWORD_DEFAULT);
    
    $query = "INSERT INTO users (full_name, email, phone, aadhaar, password, role) VALUES ('$name', '$email', '$phone', '$aadhaar', '$password', '$role')";
    
    if ($conn->query($query)) {
        $userId = $conn->insert_id;
        
        // Mark as verified and delete pending registration
        $conn->query("DELETE FROM pending_registrations WHERE id = " . $pending['id']);
        
        echo json_encode([
            "success" => true, 
            "message" => "Account created successfully! Please login.",
            "user_id" => $userId
        ]);
    } else {
        echo json_encode(["success" => false, "message" => "Failed to create account: " . $conn->error]);
    }
    
} else { // vendor
    // Create vendor account
    $company = $conn->real_escape_string($regData->company_name);
    $owner = $conn->real_escape_string($regData->contact_person);
    $phone = $conn->real_escape_string($regData->phone);
    $gst = isset($regData->gst_number) ? $conn->real_escape_string($regData->gst_number) : '';
    $address = isset($regData->address) ? $conn->real_escape_string($regData->address) : '';
    $serviceType = isset($regData->service_type) ? $conn->real_escape_string($regData->service_type) : '';
    $idProofUrl = isset($regData->id_proof_url) ? $conn->real_escape_string($regData->id_proof_url) : '';
    $password = password_hash($regData->password, PASSWORD_DEFAULT);
    
    // Add id_proof_url column if not exists
    $conn->query("ALTER TABLE vendors ADD COLUMN IF NOT EXISTS id_proof_url VARCHAR(500) DEFAULT NULL");
    
    $query = "INSERT INTO vendors (company_name, owner_name, email, phone, gst_number, address, service_type, password, id_proof_url) VALUES ('$company', '$owner', '$email', '$phone', '$gst', '$address', '$serviceType', '$password', '$idProofUrl')";
    
    if ($conn->query($query)) {
        $vendorId = $conn->insert_id;
        
        // Mark as verified and delete pending registration
        $conn->query("DELETE FROM pending_registrations WHERE id = " . $pending['id']);
        
        echo json_encode([
            "success" => true, 
            "message" => "Vendor account created successfully! Your account will be verified by admin.",
            "vendor_id" => $vendorId
        ]);
    } else {
        echo json_encode(["success" => false, "message" => "Failed to create account: " . $conn->error]);
    }
}

$stmt->close();
$conn->close();
?>

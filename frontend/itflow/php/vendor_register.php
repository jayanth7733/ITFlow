<?php
/**
 * Vendor Registration
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

include_once 'db.php';

$data = json_decode(file_get_contents("php://input"));

// Validate - accept either owner_name or contact_person from client
$owner_input = isset($data->contact_person) ? $data->contact_person : (isset($data->owner_name) ? $data->owner_name : '');
if (empty($data->company_name) || empty($owner_input) || empty($data->email) || empty($data->phone) || empty($data->password)) {
    echo json_encode(["success" => false, "message" => "Please fill all required fields"]);
    exit();
}

// Check email exists
$email = $conn->real_escape_string($data->email);
$check = $conn->query("SELECT id FROM vendors WHERE email = '$email'");
if ($check->num_rows > 0) {
    echo json_encode(["success" => false, "message" => "Email already registered"]);
    exit();
}

// Insert
$company = $conn->real_escape_string($data->company_name);
$owner = $conn->real_escape_string($owner_input);
$phone = $conn->real_escape_string($data->phone);
$gst = isset($data->gst_number) ? $conn->real_escape_string($data->gst_number) : '';
$address = isset($data->address) ? $conn->real_escape_string($data->address) : '';
$service_type = isset($data->service_type) ? $conn->real_escape_string($data->service_type) : '';
$password = password_hash($data->password, PASSWORD_DEFAULT);

$query = "INSERT INTO vendors (company_name, owner_name, email, phone, gst_number, address, service_type, password) VALUES ('$company', '$owner', '$email', '$phone', '$gst', '$address', '$service_type', '$password')";

if ($conn->query($query)) {
    echo json_encode(["success" => true, "message" => "Vendor account created", "vendor_id" => $conn->insert_id]);
} else {
    echo json_encode(["success" => false, "message" => "Registration failed"]);
}

$conn->close();
?>

<?php
/**
 * AI Chat Endpoint
 * Connects to Google Gemini API for AI-powered chat responses
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");

// Handle preflight
if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

// ========== CONFIGURATION ==========
$GEMINI_API_KEY = "AIzaSyDx-XXokzcSGkVFUkpV23lM6vaQXnzLPPg";
$GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";

// ====================================

$data = json_decode(file_get_contents("php://input"));

if (!isset($data->message) || trim($data->message) === '') {
    echo json_encode(["success" => false, "message" => "Message is required"]);
    exit();
}

$userMessage = trim($data->message);
$userType = isset($data->user_type) ? $data->user_type : 'user';

// Build system context based on user type
if ($userType === 'vendor') {
    $systemContext = "You are an AI assistant for ITFlow, an IT equipment rental platform. You are helping a VENDOR (business owner) who rents out devices and spaces. Help them with managing inventory, rental trends, customer inquiries, pricing strategies, and tips for growing their business. Keep responses concise and business-focused. IMPORTANT: Do NOT use any markdown formatting like asterisks, bold, italics, or bullet points. Use plain text only.";
} else {
    $systemContext = "You are an AI assistant for ITFlow, an IT equipment rental platform. You are helping a USER who wants to rent devices or book spaces. Help them find the right equipment, understand rental terms and pricing, book meeting rooms, and troubleshoot rental issues. Keep responses friendly and helpful. IMPORTANT: Do NOT use any markdown formatting like asterisks, bold, italics, or bullet points. Use plain text only.";
}

// Build request body matching Google's documentation format
$requestBody = [
    "contents" => [
        [
            "parts" => [
                ["text" => $systemContext . "\n\nUser: " . $userMessage]
            ]
        ]
    ]
];

// Make API request using cURL with x-goog-api-key header
$ch = curl_init($GEMINI_API_URL);
curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
curl_setopt($ch, CURLOPT_POST, true);
curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($requestBody));
curl_setopt($ch, CURLOPT_HTTPHEADER, [
    'Content-Type: application/json',
    'x-goog-api-key: ' . $GEMINI_API_KEY
]);
curl_setopt($ch, CURLOPT_TIMEOUT, 30);

$response = curl_exec($ch);
$httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
$curlError = curl_error($ch);
curl_close($ch);

if ($curlError) {
    echo json_encode([
        "success" => false, 
        "message" => "Connection error: " . $curlError
    ]);
    exit();
}

$responseData = json_decode($response, true);

if ($httpCode !== 200) {
    $errorMessage = "API error (HTTP $httpCode)";
    if (isset($responseData['error']['message'])) {
        $errorMessage = $responseData['error']['message'];
    }
    echo json_encode([
        "success" => false, 
        "message" => $errorMessage
    ]);
    exit();
}

// Extract AI response
$aiResponse = "";
if (isset($responseData['candidates'][0]['content']['parts'][0]['text'])) {
    $aiResponse = $responseData['candidates'][0]['content']['parts'][0]['text'];
} else {
    $aiResponse = "I'm sorry, I couldn't generate a response. Please try again.";
}

echo json_encode([
    "success" => true,
    "response" => $aiResponse
]);
?>

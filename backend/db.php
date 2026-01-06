<?php
/**
 * ITFlow Database Configuration
 */

$host = "localhost";
$user = "root";
$pass = "";
$dbname = "itflow";
$port = 3307;

$conn = new mysqli($host, $user, $pass, $dbname, $port);

if ($conn->connect_error) {
    die(json_encode([
        "success" => false,
        "message" => "Database connection failed: " . $conn->connect_error
    ]));
}

$conn->set_charset("utf8");
?>

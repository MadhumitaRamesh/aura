<?php
require_once 'db.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $data = json_decode(file_get_contents('php://input'), true);
    $email = $data['email'] ?? '';
    $vibe = $data['vibe'] ?? '';
    $timezone = $data['timezone'] ?? '';
    
    if (empty($email)) {
        http_response_code(400);
        echo json_encode(["message" => "Email is required to update profile"]);
        exit;
    }

    try {
        $stmt = $db->prepare("UPDATE users SET vibe = :vibe, timezone = :timezone WHERE email = :email");
        $stmt->execute([
            ':vibe' => $vibe,
            ':timezone' => $timezone,
            ':email' => $email
        ]);
        echo json_encode(["success" => true]);
    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(["message" => "Database Error: " . $e->getMessage()]);
    }
} else if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    $email = $_GET['email'] ?? '';
    
    if (empty($email)) {
        http_response_code(400);
        echo json_encode(["message" => "Email is required"]);
        exit;
    }

    try {
        $stmt = $db->prepare("SELECT * FROM users WHERE email = :email");
        $stmt->execute([':email' => $email]);
        $user = $stmt->fetch(PDO::FETCH_ASSOC);

        if ($user) {
            echo json_encode($user);
        } else {
            http_response_code(404);
            echo json_encode(["message" => "User not found"]);
        }
    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(["message" => "Database Error: " . $e->getMessage()]);
    }
} else {
    http_response_code(405);
    echo json_encode(["message" => "Method Not Allowed"]);
}
?>

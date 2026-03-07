<?php
require_once 'db.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(["message" => "Method Not Allowed"]);
    exit;
}

$data = json_decode(file_get_contents('php://input'), true);
$email = $data['email'] ?? '';
$password = $data['password'] ?? '';

if (empty($email) || empty($password)) {
    http_response_code(400);
    echo json_encode(["message" => "Email and Password are required"]);
    exit;
}

try {
    $stmt = $db->prepare('SELECT * FROM users WHERE email = :email AND password = :password');
    $stmt->execute([':email' => $email, ':password' => $password]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);

    if ($user) {
        $_SESSION['user_id'] = $user['id'];
        echo json_encode([
            "user" => [
                "name" => $user['name'],
                "email" => $user['email'],
                "id" => $user['id']
            ]
        ]);
    } else {
        http_response_code(401);
        echo json_encode(["message" => "Invalid Credentials"]);
    }
} catch (PDOException $e) {
    http_response_code(500);
    echo json_encode(["message" => "Database Error: " . $e->getMessage()]);
}
?>

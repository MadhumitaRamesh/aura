<?php
require_once 'db.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $data = json_decode(file_get_contents('php://input'), true);
    $sender = $data['sender'] ?? '';
    $receiver = $data['receiver'] ?? '';
    $message = $data['message'] ?? '';
    $timestamp = $data['timestamp'] ?? '';

    if (empty($sender) || empty($receiver) || empty($message)) {
        http_response_code(400);
        echo json_encode(["message" => "Sender, receiver, and message are required"]);
        exit;
    }

    try {
        $stmt = $db->prepare("INSERT INTO chats (sender, receiver, message, timestamp) VALUES (:sender, :receiver, :message, :timestamp)");
        $stmt->execute([
            ':sender' => $sender,
            ':receiver' => $receiver,
            ':message' => $message,
            ':timestamp' => $timestamp
        ]);
        echo json_encode(["success" => true]);
    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(["message" => "Database Error: " . $e->getMessage()]);
    }
} else if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    $user1 = $_GET['user1'] ?? '';
    $user2 = $_GET['user2'] ?? '';

    if (empty($user1) || empty($user2)) {
        http_response_code(400);
        echo json_encode(["message" => "user1 and user2 parameters are required"]);
        exit;
    }

    try {
        $stmt = $db->prepare("SELECT * FROM chats WHERE (sender = :user1 AND receiver = :user2) OR (sender = :user2 AND receiver = :user1) ORDER BY id ASC");
        $stmt->execute([':user1' => $user1, ':user2' => $user2]);
        $chats = $stmt->fetchAll(PDO::FETCH_ASSOC);
        echo json_encode($chats);
    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(["message" => "Database Error: " . $e->getMessage()]);
    }
} else {
    http_response_code(405);
    echo json_encode(["message" => "Method Not Allowed"]);
}
?>

# Aura: Human-Centric Productivity Dashboard

A modern, professional dashboard designed for quiet productivity and team synchronization. This project allows teams to signal their "Vibe" (Availability), manage shared missions, and communicate without the pressure of instant responses.

## 🚀 Getting Started

This project uses a **Decoupled Architecture**: 
- **Frontend**: HTML5, Vanilla CSS, and JavaScript.
- **Backend API**: PHP with SQLite (No MySQL installation required).

### Prerequisites
- **PHP 7.4 or higher** (macOS comes with PHP pre-installed).

### How to Run Locally

1. **Open Terminal**: Press `Command + Space` and type `Terminal`.
2. **Navigate to Project**:
   ```bash
   cd ~/Desktop/aura-prototype
   ```
3. **Start PHP Server**:
   ```bash
   php -S localhost:8000
   ```
4. **Access the Website**:
   Open your browser and go to:
   👉 **[http://localhost:8000/login.html](http://localhost:8000/login.html)** (or `register.html` for new users)

## 🛠 Features

- **Team Pulse**: Real-time status updates and private messaging.
- **Executive Mode**: Dynamic editing of mission titles and milestones.
- **Zen Mode**: A focused timer with notification silencing.
- **Persistent Database**: All users, chats, and core data are stored in a local `aura.db` SQLite file.

## 📁 Technical Checklist
- [x] **HTML/CSS**: Fully responsive modern UI.
- [x] **JavaScript**: DOM manipulation and `fetch` API integration.
- [x] **PHP Backend**: Server-side validation and API endpoints.
- [x] **Database**: SQLite with PDO (CRUD operations implemented).
- [x] **Auth**: Secure session-based login and registration.

---
Designed for Aura V2 Alpha.

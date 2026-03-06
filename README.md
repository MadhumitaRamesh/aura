# Aura | Digital Sanctuary & Productivity Dashboard

Aura is a minimalist, professional dashboard designed for focused productivity and better habit building. It serves as a central hub for teams to sync their energy, monitor project milestones, and maintain a high-performance flow state in a "quiet" digital environment.

## What's Inside

- **Bento Dashboard**: A clean, centralized layout that organizes your time, team, and current missions.
- **Team Pulse**: Real-time status tracking to see who's available or deep-focusing, without the noise of traditional chat.
- **Mission Center**: Dynamic goal tracking with progress visualization and role-based milestone management.
- **Focus Analytics**: Personal insights to track focus hours and Zen streaks.
- **Zen Mode**: A built-in dark mode and minimalist interface to reduce cognitive load.

## Technical Foundation

The project is built for speed and simplicity, avoiding heavy frameworks in favor of robust core technologies:
- **Server**: Custom Java-based HTTP engine.
- **Database**: MySQL for secure data persistence.
- **Frontend**: Semantic HTML5, modern CSS variables, and native JavaScript.
- **Integration**: Real-time interaction via a custom API layer.

---

## Getting Started

Follow these steps to set up and run Aura on your local machine:

### 1. Prerequisites
- **Java JDK** (Development Kit) installed.
- **MySQL Server** running on localhost (port 3306).
- Create a database named `aura` (the backend will attempt this automatically if permissions allow).

### 2. Prepare the Environment
Ensure your terminal is in the project root directory. You should see `Backend.java` and `mysql-connector.jar` in your folder.

### 3. Compile the Server
Open your terminal and run:
```bash
javac Backend.java
```

### 4. Launch Aura
Run the following command to start the server:
```bash
java -cp .:mysql-connector.jar Backend
```

### 5. Access the Dashboard
Once you see "Java Backend running on http://localhost:8000", open your browser and go to:

**[http://localhost:8000](http://localhost:8000)**

*(Note: Use `admin@aura.com` / `admin` to log in if you haven't registered your own account yet.)*

---
Designed for teams who value clarity over clutter.

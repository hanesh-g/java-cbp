# 🎮 Gamified To-Do List (Console Application)

> A **Java-based productivity system** that transforms daily task management into a **gamified experience** using XP, streaks, levels, lives, and shields.

![Java](https://img.shields.io/badge/Java-17+-orange)
![Application](https://img.shields.io/badge/Application-Console-blue)
![Status](https://img.shields.io/badge/Status-Active-green)

---

# Overview

Traditional to-do list applications often fail to keep users motivated for long periods.  
This project introduces **gamification mechanics** to transform productivity into an engaging experience.

The **Gamified To-Do List** allows users to:

- Manage daily tasks
- Earn **Experience Points (XP)**
- Maintain **daily streaks**
- Unlock **levels**
- Use **lives and shields**
- Track productivity progress

The goal is to **encourage consistency and build productive habits**.

---

# Features

## 📝 Task Management
- Add new tasks
- Edit tasks
- Delete tasks
- View all tasks
- Assign **priority levels**
- Add **due dates**

---

## Gamification Mechanics

### 🔥 Streak System
Users maintain a streak by completing all **high-priority tasks** each day.

### ⚡ XP (Experience Points)
Completing tasks rewards users with **XP points**.

### ❤️ Lives
- Each user starts with **3 lives**
- Missing tasks reduces lives
- Losing all lives resets progress

### 🛡 Shields
Users earn shields when maintaining streaks over time.

### 🧬 Level System
Users level up after **21 consecutive days** of successful task completion.

---

# Problem Statement

Many productivity tools help organize tasks but **fail to maintain long-term motivation**.

This project solves that problem by applying **gamification techniques**, making productivity **reward-driven and engaging**.

---

# System Architecture

The system follows a **modular object-oriented architecture**.

```mermaid
graph TD

A[User] --> B[Console Interface]

B --> C[Task Manager]
B --> D[Gamification Engine]
B --> E[User Progress Manager]

C --> F[Task Storage]
D --> E
E --> F

F --> G[Local File Storage]
```

---

# Component Architecture

```mermaid
graph LR

A[Main Application]

A --> B[Task Module]
A --> C[Gamification Module]
A --> D[User Progress Module]
A --> E[Persistence Module]

B --> B1[Add Task]
B --> B2[Edit Task]
B --> B3[Delete Task]

C --> C1[XP System]
C --> C2[Streak System]
C --> C3[Level System]

D --> D1[Lives]
D --> D2[Shields]

E --> E1[File Storage]
E --> E2[Data Loading]
```

---

# Application Workflow

```mermaid
flowchart TD

Start --> Menu

Menu --> AddTask
Menu --> ViewTasks
Menu --> CompleteTask
Menu --> EditTask
Menu --> DeleteTask
Menu --> Exit

CompleteTask --> UpdateXP
UpdateXP --> UpdateStreak
UpdateStreak --> CheckLevelUp

CheckLevelUp --> Menu
Exit --> End
```

---

# Project Structure

```
java-cbp
│
├── src
│   ├── Main.java
│   ├── Task.java
│   ├── TaskManager.java
│   ├── User.java
│   ├── GamificationEngine.java
│   └── StorageManager.java
│
├── data
│   └── tasks.txt
│
└── README.md
```

---

# Tech Stack

| Technology | Usage |
|------------|-------|
| Java | Core programming language |
| OOP | System design |
| File Handling | Persistent storage |
| CLI | User interaction |

---

# How to Run

### 1️. Clone the repository

```bash
git clone https://github.com/hanesh-g/java-cbp.git
```

### 2️. Navigate to project folder

```bash
cd java-cbp
```

### 3️. Compile the program

```bash
javac Main.java
```

### 4️. Run the application

```bash
java Main
```

---

# Example Interaction

```
Welcome to Gamified To-Do List

1. Add Task
2. View Tasks
3. Complete Task
4. Edit Task
5. Delete Task
6. Exit

Choose option:
```

---

# Gamification Logic

| Action | Reward |
|------|------|
| Complete task | +XP |
| Complete all high priority tasks | Streak continues |
| Maintain streak for multiple days | Shield |
| 21 day streak | Level Up |
| Miss tasks | Lose life |

---

# Future Improvements

Possible future upgrades include:

- GUI interface (JavaFX or Swing)
- Mobile application version
- Cloud synchronization
- User accounts
- AI productivity suggestions
- Habit analytics dashboard

---

# Learning Outcomes

Through this project, the following concepts were practiced:

- Object Oriented Programming
- Java File Handling
- Modular Software Design
- Gamification in Software Systems
- Console Application Development

---

# Author

**Hanesh Gourishetti**

Computer Science Engineering Student

GitHub:  
https://github.com/hanesh-g

---

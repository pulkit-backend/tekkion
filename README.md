# Tekkion Chess Engine

A fully-functional, local-multiplayer Chess Engine built with a Domain-Driven Design (DDD) **Spring Boot (Java 17)** backend and a **Next.js (React)** frontend. 

It supports all standard chess rules including complete move validation, check/checkmate detection, En Passant, Pawn Promotion, Castling, and Undo functionality.

---

## 🚀 Quick Start Guide

The project includes a `Makefile` in the root directory to make installing and running the application incredibly simple.

### 1. Installation
Before running the application for the first time, you need to install the dependencies for both the backend (Maven) and the frontend (NPM).

From the root directory, run:
```bash
make install
```
*(This command will automatically run `mvn install -DskipTests` for the backend and `npm install` for the frontend).*

### 2. Start the Backend Server
Open a terminal in the root directory and run:
```bash
make backend
```
This will boot up the Spring Boot application on **http://localhost:8080**.
*(Note: Leave this terminal window open running in the background).*

### 3. Start the Frontend Application
Open a **new** terminal window in the root directory and run:
```bash
make frontend
```
This will start the Next.js development server. You can now open your browser and navigate to **http://localhost:3000** to play the game!

---

## 🧪 Running Tests

The backend includes a suite of integration tests covering board initialization, move tracking, illegal move rejection, the undo feature, and checkmate detection (`Fool's Mate`).

To run the full test suite, use:
```bash
make test
```

---

## 📁 Architecture Overview
For detailed information regarding the system's architecture, design patterns (DDD), assumptions, and trade-offs, please see the [architecture.md](./architecture.md) document.

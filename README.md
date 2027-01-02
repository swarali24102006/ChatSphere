# ChatSphere

A desktop chat application in Java. A Spring Boot server handles accounts, message storage and live messaging over TCP sockets, and a Swing client provides the user interface.

## Features

- User registration and login
- Passwords stored as BCrypt hashes
- Public chat with everyone online
- Private chat with a selected user
- Private chat history loaded from the database
- Online user list and unread message counts

## Tech stack

| Part     | Technology                                              |
|----------|---------------------------------------------------------|
| Server   | Java 21, Spring Boot, Spring Web MVC, Spring Data JPA   |
| Database | MariaDB                                                 |
| Security | Spring Security Crypto (BCrypt)                         |
| Client   | Java Swing, Java HttpClient, Jackson                    |
| Build    | Maven                                                   |

## How it works

```
                 HTTP :8080  (register, login, history)
Swing client  ─────────────────────────────────────────▶  Spring Boot server  ──▶  MariaDB
              ◀────────────────────────────────────────▶
                 TCP :5100   (live chat)
```

## Project structure

```
├── ChatSphereX/                  # Server
│   ├── pom.xml
│   └── src/main/java/com/example/ChatSphereX/
│       ├── Controller/           # REST endpoints and error handling
│       ├── Service/              # User and message logic
│       ├── Repository/           # Database access
│       ├── Entity/               # User and Message
│       ├── Socket/               # Chat server, client handler, console client
│       └── config/               # Password encoder
└── ChatSphereXClient/
    └── ChatSphereXClient/        # Swing client
        ├── pom.xml
        └── src/main/java/org/example/
            ├── Main.java         # Login window and entry point
            ├── Register.java     # Registration window
            ├── ChatWindow.java   # Chat window
            └── UiTheme.java      # Shared styling
```

## Getting started

### Requirements

- JDK 21 for the server
- JDK 24 or later for the client
- Maven (the server also includes the Maven wrapper)
- MariaDB

### 1. Create the database

```sql
CREATE DATABASE chatsphere;
```

The tables are created automatically when the server starts.

### 2. Configure the server

Edit `ChatSphereX/src/main/resources/application.properties` to match your MariaDB setup:

```properties
spring.datasource.url=jdbc:mariadb://localhost:3307/chatsphere
spring.datasource.username=root
spring.datasource.password=your_password
```

This project uses port `3307`. A default MariaDB installation usually uses `3306`.

### 3. Start the server

```bash
cd ChatSphereX
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`.

### 4. Start the client

Open `ChatSphereXClient/ChatSphereXClient` in your IDE and run `org.example.Main`, or use:

```bash
cd ChatSphereXClient/ChatSphereXClient
mvn compile exec:java -Dexec.mainClass=org.example.Main
```

To try the chat on one computer, start two clients and log in as different users.

## Usage

1. Register with a username (3 to 30 characters), an email and a password (at least 8 characters).
2. Log in with your **username**.
3. Type a message and press Enter to send it to the public chat.
4. Select a user from the list to chat privately, and click **Public chat** to go back.

## API

| Method | Endpoint                          | Description                          |
|--------|-----------------------------------|--------------------------------------|
| POST   | `/api/users/register`             | Create an account                    |
| POST   | `/api/users/login`                | Log in with username or email        |
| GET    | `/api/messages/{user1}/{user2}`   | Get the messages between two users   |


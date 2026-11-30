
# Chat Message Queue System
### Using Java Collection Framework

## 1. Project Introduction

The Chat Message Queue System is a menu-driven Java application that demonstrates how messages can be stored and delivered using the Java Collection Framework.

Messages are placed into a queue when sent and are delivered when the receiver reads them. High-priority messages are delivered before normal and low-priority messages.

## 2. Objectives

- To understand the Java Collection Framework.
- To implement queue operations in a real-time application.
- To manage users and messages efficiently.
- To demonstrate priority-based message delivery.
- To store user and message information using JSON files.

## 3. Technologies Used

- Programming Language: Java
- Collection Framework: PriorityQueue, HashMap, ArrayList
- Data Storage: JSON files
- IDE: VS Code / Any Java-supported IDE

## 4. Main Features

1. Add and view users.
2. Send messages with High, Normal or Low priority.
3. Read the next message from the queue.
4. Peek at the next message without removing it.
5. View pending messages.
6. View conversations between users.
7. Search messages using keywords.
8. Clear a user's inbox.
9. Save user and message data in JSON files.

## 5. Java Collection Framework Used

### PriorityQueue
Stores pending messages and delivers them according to priority. Messages with the same priority are delivered in FIFO order.

### HashMap
Stores users using their user IDs and maps each user to their inbox.

### ArrayList
Stores message history and supports searching and viewing conversations.

## 6. Queue Operations

- offer() – Adds a message to the queue (Enqueue).
- poll() – Removes and returns the next message (Dequeue).
- peek() – Displays the next message without removing it.

Priority order:
High → Normal → Low

## 7. Project Structure

ChatMessageQueue/
- src/
  - Main.java
  - User.java
  - Message.java
  - ChatService.java
  - JsonFileManager.java
- data/
  - users.json
  - messages.json
- README.md
- .gitignore

## 8. How to Run the Project

### Step 1: Install JDK
Install JDK 8 or above.

### Step 2: Open the project folder
Open the project in VS Code or Command Prompt.

### Step 3: Compile the Java files

javac -d out src/*.java

### Step 4: Run the application

java -cp out Main

## 9. Data Storage

The application uses JSON files to store information.

- users.json stores user IDs and names.
- messages.json stores message details, priority, timestamp and status.

Pending messages are loaded into the receiver's queue when the application starts.

## 10. GitHub Repository

https://github.com/manishamatho2007-rgb/chatmessahequeue

## 11. Project Presentation

Chat_Message_Queue_Presentation.pptx

---

### Conclusion

This project demonstrates the practical use of the Java Collection Framework through a chat message queue application. It explains message enqueueing, dequeueing, priority handling and data storage.



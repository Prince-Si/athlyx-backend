# Athlyx Backend

> A Spring Boot REST API powering **Athlyx**, a modern fitness-focused social platform where users can share workout sessions, connect with fitness enthusiasts, and track their fitness journey.

---

## Features

### Authentication & Security

* JWT Authentication
* User Registration & Login
* Spring Security
* Role-Based Authorization
* Secure REST APIs

### User Profiles

* Create & Update Profile
* Display Name & Bio
* Profile Picture
* Height & Weight
* Experience Level
* Gym Information
* Location

### Social Features

* Follow / Unfollow Users
* Followers & Following Lists
* Suggested Users
* Like System
* Comment System *(In Progress)*

### Workout Logs

* Create Workout Logs
* Rich Text Captions
* Multiple Image & Video Uploads
* Public / Followers / Private Visibility
* Delete Personal Logs

### Arena Feed

* Personalized Feed
* Visibility-Based Filtering
* Following Users Prioritized
* Infinite Scroll Pagination
* Optimized Database Queries

### Media Management

* Multiple Images
* Multiple Videos
* Ordered Media Support

---

## Tech Stack

| Category      | Technology                  |
| ------------- | --------------------------- |
| Language      | Java 21                     |
| Framework     | Spring Boot                 |
| Security      | Spring Security + JWT       |
| ORM           | Spring Data JPA (Hibernate) |
| Database      | MySQL                       |
| Build Tool    | Maven                       |
| API           | REST APIs                   |
-----------------------------------------------

---

## 📂 Project Structure

```text
src
└── main
    ├── java
    │   └── in.co.princesingh.athlyx
    │       ├── arena
    │       ├── auth
    │       ├── config
    │       ├── likes
    │       ├── logs
    │       ├── security
    │       ├── userprofile
    │       └── ...
    │
    └── resources
        ├── application.properties
        └── ...
```

---

## Architecture

The project follows a layered architecture to ensure clean code, maintainability, and scalability.

```text
Controller
     │
     ▼
Service
     │
     ▼
Repository
     │
     ▼
Database
```

Additional layers include:

* DTOs
* Entities
* Mappers
* Configuration
* Security
* Exception Handling

---

## Performance Optimizations

* Optimized JPQL Queries
* Fetch Joins to avoid N+1 queries
* Infinite Scroll Pagination
* Lazy Loading
* DTO-based Responses
* Denormalized Like Count
* Visibility-Based Feed Filtering

---

## Modules

* ✅ Authentication
* ✅ User Management
* ✅ User Profiles
* ✅ Follow System
* ✅ Arena Feed
* ✅ Workout Logs
* ✅ Media Uploads
* ✅ Like System
* 🚧 Comment System
* 🚧 Notifications

---

## Future Roadmap

* Nested Comment Replies
* Notifications
* Saved Posts
* User Search
* Activity Analytics
* Workout Templates
* Real-Time Messaging
* AI Fitness Assistant
* Push Notifications
* Admin Dashboard

---

## License

This project is developed for educational, portfolio, and demonstration purposes.

---

## Author

**Prince Singh**

Backend Developer | Java & Spring Boot Enthusiast


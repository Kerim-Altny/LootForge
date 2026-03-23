# ⚔️ LootForge

> **Note:** This project was developed collaboratively with AI for the purpose of learning Spring Boot architecture, standard file structures, Java syntax, and backend implementations.

LootForge is a full-stack **Dungeons & Dragons 5e** inventory management and optimization tool. Built with **Spring Boot** and **Vanilla JavaScript**, it offers a clean glassmorphism UI for players to explore official D&D items, forge their own custom gear, and use algorithmic magic to optimize their carrying capacity.

---

## 🌟 Key Features

*   **📚 D&D 5e Integration (Data Seeding):** Uses Spring WebClient to automatically fetch and seed the database with 230+ official D&D weapons, armors, and accessories on startup.
*   **🧠 Büyülü Çanta (0/1 Knapsack Algorithm):** Implements dynamic programming to solve the classic 0/1 Knapsack problem. Players input a maximum weight limit, and the algorithm calculates the most valuable combination of items to loot.
*   **🔒 Security & Authentication (JWT):** Full user registration and login system powered by Spring Security and JSON Web Tokens.
*   **🔨 The Forge (Item CRUD):** 
    *   **Global Items:** Official D&D items are read-only and visible to everyone.
    *   **Personal Loot:** Authenticated users can forge (Create), re-forge (Update), and smelt (Delete) their own custom items. Users can only modify items they own.
*   **🎨 Glassmorphism UI:** A sleek, fully responsive, zero-framework Vanilla JS frontend stylized with modern CSS grid/flexbox and glass UI principles.

---

## 🛠️ Tech Stack

### Backend
*   **Java 17** & **Spring Boot 3**
*   **Spring Data JPA** (Hibernate)
*   **Spring Security** + **JJWT** (JSON Web Tokens)
*   **Spring WebFlux** (`WebClient` for external API calls)
*   **PostgreSQL** (Relational Database)
*   **Lombok** & **Validation**

### Frontend
*   **HTML5 & CSS3** (Vanilla, CSS Variables, Glassmorphism)
*   **JavaScript (ES6+)** (Async `fetch`, JWT interceptors, DOM Manipulation)

---

## 🚀 Getting Started

### Prerequisites
*   Java 17+
*   Maven
*   PostgreSQL running locally (or via Docker)

### 1. Database Configuration
Ensure PostgreSQL is running and create a database named `loot`.
Update `src/main/resources/application.properties` with your credentials:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/loot
spring.datasource.username=postgres
spring.datasource.password=1234
```

### 2. Build and Run
Clone the repository and run the application via Maven wrapper:

```bash
# Compile and run
./mvnw spring-boot:run
```

*(Note: On the first run, `DataSeederService` will asynchronously fetch ~238 items from the public D&D 5e API. It may take 5-10 seconds to populate the database.)*

### 3. Open the Dashboard
Navigate to `http://localhost:8080/` in your browser.

---

## 📈 Architecture Highlights

*   **Stateless Authentication:** Scaling-friendly REST API using `UsernamePasswordAuthenticationFilter` and `OncePerRequestFilter` to validate Bearer tokens.
*   **Algorithmic Edge:** Handling fractional item weights (like `0.5 lb`) in a dynamic programming matrix by leveraging scale factors (e.g., multiplier of 10) to maintain an `O(N*W)` time complexity without floating-point errors.
*   **Ownership Model:** Distinguishing between global system data and user-generated data at the DB level via a nullable `@ManyToOne` relationship.

---
*Forged with code and magic.* ✨

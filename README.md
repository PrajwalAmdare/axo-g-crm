# AXO-G CRM

AXO-G House Maker CRM System is a comprehensive Customer Relationship Management application built with Spring Boot. It features an API for client/contractor interactions and an Admin Panel built with JSP. The system includes lead management, contractor registration, intelligent lead assignment, and Firebase push notifications.

## 🚀 Features

* **Admin Dashboard:** Secure JSP-based admin panel for managing leads and contractors.
* **Lead Management:** Create, assign, and track leads.
* **Smart Matching Engine:** Intelligent lead assignment to contractors based on specific criteria.
* **Contractor Management:** Contractor registration, approval/rejection workflows, and notes.
* **Push Notifications:** Integrated Firebase Cloud Messaging (FCM) for real-time alerts.
* **Security:** JWT-based authentication for APIs and Spring Security for the Admin Panel.
* **Caching:** Redis integration for performance optimization.
* **API Documentation:** Swagger UI integration for easy API testing and exploration.

## 🛠️ Technology Stack

* **Backend Framework:** Spring Boot 2.7.18 (Java 8)
* **Database:** MySQL
* **ORM:** Spring Data JPA / Hibernate
* **View Layer (Admin):** JSP (JavaServer Pages) with JSTL
* **Security:** Spring Security, JWT (JSON Web Tokens)
* **Caching:** Redis
* **Notifications:** Firebase Admin SDK (FCM)
* **API Docs:** Springdoc OpenAPI (Swagger UI)
* **Utilities:** Lombok, Apache POI (Excel handling)

## ⚙️ Prerequisites

Before you begin, ensure you have the following installed:

* Java Development Kit (JDK) 8
* Apache Maven (or use the included Maven Wrapper `mvnw`)
* MySQL Server
* Redis Server
* Firebase Admin SDK credentials (JSON file)

## 🚦 Getting Started

### 1. Database Setup

1. Create a MySQL database (configured as per your `application.properties`).
2. Update the `src/main/resources/application.properties` with your MySQL credentials:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/your_database_name
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

### 2. Redis Setup

Ensure your local Redis server is running on the default port (6379), or update the properties if it's hosted elsewhere.

### 3. Firebase Setup

Place your Firebase service account JSON key in the appropriate directory and ensure the path is correctly configured in your `application.properties`.

### 4. Build & Run

You can run the application directly using the Maven wrapper:

```bash
# Clean and install dependencies
./mvnw clean install

# Run the application
./mvnw spring-boot:run
```

Alternatively, you can build the WAR file and deploy it to a standalone Tomcat server.

## 📖 API Documentation

Once the application is running, you can access the Swagger UI to view and test the API endpoints:

* **Swagger UI:** `http://localhost:8080/swagger-ui.html` (Port may vary based on your configuration)

## 📁 Project Structure

* `src/main/java/com/axog/crm`: Contains all the Java source code (Controllers, Services, Repositories, Entities, etc.).
* `src/main/resources`: Contains configuration files (`application.properties`) and static assets.
* `src/main/webapp/WEB-INF/views`: Contains JSP files for the Admin Panel.
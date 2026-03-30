# Project Architecture & Folder Guide

This guide explains the structure of the **Pandemic Supply Network** backend to help you understand and explain the system to your teacher.

## 1. Root Directory
- **pandemic-supply-network/**: The main project folder.
- **pom.xml**: The "Project Object Model" file. It contains all the dependencies (libraries) like Spring Boot, PostgreSQL, and Kafka. It acts as the backbone of the project's build system.
- **ENVIRONMENT_SETUP.md**: A guide to setting up Java and Maven on your local machine.
- **ARCHITECTURE_GUIDE.md**: This document.

## 2. Source Code (`src/main/java/com/medtech/psn/`)
The code follows the **Layered Architecture** pattern, which separates responsibilities to make the code maintainable.

### `controller/` (The Web Layer)
- **Role**: Handles incoming HTTP requests (GET, POST) from the frontend (Next.js) and returns responses.
- **Key Files**:
    - `AllocationController.java`: Triggers the allocation process and provides statistics for the Admin Dashboard.
    - `RequestController.java`: Handles resource requests submitted by hospitals.
    - `CitizenPortalController.java`: Provides endpoints for citizens to find nearest hospitals and resource availability.

### `service/` (The Business Logic Layer)
- **Role**: Contains the "brain" of the application. It processes data before it reaches the database or after it's retrieved.
- **Key Files**:
    - `RequestService.java`: Manages the lifecycle of a resource request.
    - `KafkaProducerService.java`: Handles sending real-time messages to Kafka topics.
    - `DemandForecastingService.java`: A stub for AI/ML-based demand forecasting (predicting future needs).

### `engine/` (The Core Logic)
- **Role**: Houses the specialized algorithms of the project.
- **Key Files**:
    - `ResourceAllocator.java`: The **Resource Allocation Engine (RAE)**. This is where the core Java algorithm lives, implementing both **Equity** (fairness) and **Urgency** (priority) logic.

### `model/` (The Data Layer)
- **Role**: Defines what the data look like (Entities) and how they are transferred (DTOs).
- **Key Files**:
    - `Hospital.java`, `Vendor.java`, `ResourceRequest.java`: These represent the tables in your PostgreSQL database.
    - `dto/`: Contains "Data Transfer Objects" used for sending only necessary data via APIs.

### `repository/` (The Data Access Layer)
- **Role**: Interfaces with the database. Using Spring Data JPA, these interfaces allow us to save and find data without writing complex SQL queries manually.
- **Key Files**: `HospitalRepository.java`, `VendorRepository.java`, etc.

### `util/` (The Helper Layer)
- **Role**: Contains utility classes that provide common functionality.
- **Key Files**:
    - `GeoUtils.java`: Calculates distances between two locations using the Haversine formula.
    - `DataInitializer.java`: Automatically fills the database with sample data when the app starts.

### `exception/` (Error Handling)
- **Role**: Ensures that if something goes wrong, the API returns a clear and helpful error message instead of crashing.

### `config/` (Configuration)
- **Role**: Stores configuration for external services like Kafka or database custom settings.

## 3. Resources (`src/main/resources/`)
- **application.properties**: The main configuration file where you set your database URL, username, password, and application name.

## 4. Tests (`src/test/java/`)
- **Role**: Contains code to verify that the application works correctly.
- **Key Files**: `ResourceAllocatorTest.java` (checks the algorithm) and `PandemicSupplyIntegrationTest.java` (checks the full API flow).

---

### How to Explain the Flow to a Teacher:
When a citizen searches for a hospital:
1. The **Controller** receives the latitude and longitude.
2. It asks the **Repository** to fetch all hospitals from the **PostgreSQL** database.
3. It uses the **Util** (`GeoUtils`) to calculate which ones are nearest.
4. It returns the sorted list back to the UI.

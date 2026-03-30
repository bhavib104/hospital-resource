# Verification & Testing Guide

This guide explains how to verify that your backend is up and running correctly.

## 1. Prerequisites (Database Setup)
The application expects a PostgreSQL database.
1. **Start PostgreSQL**: Make sure your PostgreSQL server is running.
2. **Create Database**: Run the following command in your SQL tool (like pgAdmin or psql):
   ```sql
   CREATE DATABASE pandemic_db;
   ```
3. **Verify Credentials**: Check `src/main/resources/application.properties` and ensure `spring.datasource.username` and `password` match your local PostgreSQL settings.

## 2. Running the Application
From the root directory (`pandemic-supply-network`), run:
```powershell
mvn spring-boot:run
```
**Success Indicator**: You should see a log message saying:
`Started PandemicSupplyNetworkApplication in X seconds`
And you should see messages like:
`Seeding sample hospitals...`
`Seeding sample vendors...`

## 3. Testing via Swagger UI (Recommended)
Spring Boot includes a visual API explorer. Once the app is running, open your browser and go to:
**[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)**

You can test every endpoint directly from this page by clicking "Try it out".

## 4. Manual Testing Flow
Follow these steps to see the **Resource Allocation Engine (RAE)** in action:

### Step 1: Check Current Hospitals
- **Endpoint**: `GET /api/citizen/hospitals/nearest`
- **Params**: `latitude=12.97`, `longitude=77.59`
- **Expectation**: You should see a list of the 3 seeded hospitals.

### Step 2: Submit a Resource Request
- **Endpoint**: `POST /api/requests`
- **Body (JSON)**:
  ```json
  {
    "hospitalId": "PASTE_HOSPITAL_ID_FROM_STEP_1",
    "resourceType": "OXYGEN",
    "quantityRequested": 50
  }
  ```
- **Expectation**: Status should be `PENDING`.

### Step 3: Trigger the Allocation Engine
- **Endpoint**: `POST /api/allocation/trigger`
- **Expectation**: Response saying "Allocation process triggered and completed."

### Step 4: Verify the Results
- **Endpoint**: `GET /api/allocation/stats`
- **Expectation**: You should see the total units allocated and total events increased.
- **Endpoint**: `GET /api/allocation/logs`
- **Expectation**: You should see which vendor provided the oxygen to which hospital.

## 5. Automated Tests
You can also run the built-in test suite:
```powershell
mvn test
```
This will run the `ResourceAllocatorTest` and `PandemicSupplyIntegrationTest` to verify the logic automatically.

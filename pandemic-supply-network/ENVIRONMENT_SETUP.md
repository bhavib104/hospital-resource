# Environment Setup Guide

To run the Pandemic Supply Network backend, ensure your environment is configured as follows:

## 1. Java Configuration
The project uses **Java 17**. Based on your system scan, Java is located at:
`C:\Program Files\Eclipse Adoptium\jdk-17.0.1+12\bin\java.exe`

**Action**: Set your `JAVA_HOME` environment variable to:
`C:\Program Files\Eclipse Adoptium\jdk-17.0.1+12`

## 2. Maven Configuration
If the `mvn` command is not recognized, you may need to download it from [maven.apache.org](https://maven.apache.org/download.cgi).
1. Extract the zip to `C:\apache-maven`.
2. Add `C:\apache-maven\bin` to your system `PATH`.

## 3. Running the Application
Once the environment is set, you can run the app from the root directory:
```powershell
mvn spring-boot:run
```
The database will be automatically seeded with sample data on the first run.

## 4. API Access
- **Swagger UI**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- **Citizen Portal**: `GET /api/citizen/hospitals/nearest?latitude=12.97&longitude=77.59`
- **Admin Stats**: `GET /api/allocation/stats`

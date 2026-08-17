# Earthquake Data Ingestion Worker

This is a background worker application built in Java using Spring Boot. It periodically pulls real-time earthquake data from a public API, cleans and normalizes the data to UTC, prevents duplicate entries, and saves the records into an embedded H2 database.

This project runs as a background service and does not expose web APIs.

---

## Technical Choices

### 1. Public Feed Choice
* **Feed Used:** USGS Real-Time Earthquake Feed (`https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/all_hour.geojson`)
* **Reason:** It is an open, reliable public API that updates frequently and assigns a unique event ID to each earthquake record, making it straightforward to test deduplication.

### 2. Database Choice
* **Database Used:** Embedded H2 In-Memory Database
* **Reason:** H2 runs directly in memory without requiring any external database installation, user setup, or port configuration. Anyone reviewing or testing the application can run it out of the box.

---

## Project Structure & Architecture

The application is structured into separate layers to maintain a clean separation of concerns:

```text
src/main/java/com/saras/earthquake_sync/
├── client/          # Handles HTTP connection and raw data fetching
├── model/           # Clean internal entity model (EarthquakeRecord)
├── repository/      # Spring Data JPA interface for H2 database operations
├── service/         # Business logic: JSON mapping, UTC conversion, and deduplication
├── scheduler/       # Background worker running every 30 seconds with error handling
└── EarthquakeSyncApplication.java

---

Core Requirements Covered

Background Polling: The IngestionWorker runs every 30 seconds using Spring's @Scheduled annotation.

Clean Data Model: The raw JSON feed contains dozens of metadata fields. The application extracts only essential fields: ID, magnitude, location name, event time, updated time, and source URL.

UTC Time Normalization: Feed timestamps (epoch milliseconds) are converted into Java Instant objects, ensuring all stored database records use standard UTC timestamps.

Deduplication: Before saving any record, the service checks if the ID already exists in the database:

 If it is a new record, it gets inserted.

 If it exists and has an updated timestamp, the existing row is updated.

 If the data is identical, it is skipped to avoid duplicate writes.

Failure Recovery: Network calls and data processing are wrapped in try-catch blocks. If the external feed is down or returns invalid data, the error is logged and the worker waits for the next cycle instead of crashing.

How to Build and Run
Prerequisites
 Java 17 or higher

 Internet connection (to download dependencies and fetch feed data)

Running the Application
Open terminal inside the project directory:

Bash
cd earthquake-sync

Run using Maven wrapper:

On Windows (PowerShell/CMD):

 PowerShell

  .\mvnw.cmd spring-boot:run

On macOS / Linux:

Bash

./mvnw spring-boot:run

Viewing Database Records 

While the application is running, the H2 console can be accessed in any browser:

 URL: http://localhost:8080/h2-console

 JDBC URL: jdbc:h2:mem:earthquakedb

 Username: sa

 Password: (leave blank)

 SQL Query: SELECT * FROM earthquake_records;
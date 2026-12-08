# Airline Management System (Spring Boot + React + MySQL)

Converted from the Java Swing desktop application into a clean **3-layer Spring Boot REST backend** and a **React (Vite) frontend**, keeping the existing MySQL database (`airlinemanagementsystem`) as-is.

## Architecture & Naming Conventions

- **3-Layer Architecture** (`com.airline.management`):
  - `controller/` — `@RestController` endpoints calling service interfaces only.
  - `service/interfaces` & `service/impl` — Business logic calling repository interfaces only.
  - `repository/interfaces` & `repository/impl` — `JdbcTemplate` repositories querying the existing MySQL tables (`login`, `passenger`, `flight`, `reservation`, `cancel`) with zero schema changes.
  - `pojo/req`, `pojo/res`, `dto`, `entity` — Strict model separation converted using **ModelMapper** (`ModelMapperConfig`).
  - `constant/`, `util/`, `config/`, `exception/` — Shared constants, helpers, CORS/ModelMapper beans, and `@RestControllerAdvice` global exception handling.

## Dependency Injection & Lookup Topics Covered

1. **Constructor Dependency Injection**: Controllers inject `*Service` interfaces; Services inject `*Repository` interfaces and `ModelMapper`.
2. **Spring `@Lookup` (Method Injection)**: `BookingLookupHelper` (singleton) defines `@Lookup createBookingTokenPrototype()` to obtain a fresh `@Scope("prototype")` `BookingTokenPrototype` bean on every booking and cancellation.
3. **Dependency Lookup (`ApplicationContext` & `ObjectProvider`) + Strategy Map DI**: `LookupFactory` combines Spring `Map<String, LookupStrategy>` injection with `ApplicationContext.getBean(...)` and `ObjectProvider<BookingTokenPrototype>` lookup (`PASSENGER`, `FLIGHT`, `RESERVATION`, `CANCELLATION`).

## Running the Project

### Quick Start (Recommended — One Command / Double-Click)
Run `start.bat` (or `.\start.ps1` in PowerShell) from the repository root:
```powershell
.\start.bat
```
What it does automatically:
- Selects **JDK 21+** and locates **Maven** (`mvn`) even if they are not on your default `PATH`.
- Auto-detects **MySQL** on `localhost:3306`:
  - If MySQL is running, connects to `airlinemanagementsystem`.
  - If MySQL is not running, starts with the embedded **`local` H2 database** (MySQL compatibility mode, persisted in `backend/data/`) pre-seeded with login `admin` / `admin` and sample flights/passengers.
- Starts the Spring Boot backend (`http://localhost:8080`), installs frontend dependencies if needed, starts Vite (`http://localhost:5173`), and opens the app in your browser.

Useful flags:
```powershell
.\start.ps1 -Mode local      # Force embedded local H2 database
.\start.ps1 -Mode mysql      # Force MySQL database
.\start.ps1 -Test            # Run backend tests (auto-selects local profile if MySQL is stopped)
.\start.ps1 -NoBrowser       # Start servers without opening a browser tab
```

### Manual Setup

#### 1. Database
- **MySQL** (default profile): `localhost:3306/airlinemanagementsystem`, default `root` / `2610`, overridable via `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.
- **Embedded Local H2** (`local` profile): run with `-Dspring-boot.run.profiles=local` (no external DB required; default login `admin` / `admin`).

#### 2. Backend (Spring Boot on port `8080`)
```powershell
cd backend
mvn spring-boot:run
```

Run backend tests:
```powershell
cd backend
mvn test
```

#### 3. Frontend (React + Vite on port `5173`)
```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173` and sign in using credentials from the `login` table (`admin` / `admin` in local mode).

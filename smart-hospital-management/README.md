# Smart Hospital Appointment Management System

A console-based Core Java application for managing doctors, patient lookups, appointment scheduling, cancellations, and asynchronous hospital analytics.

## Features

### Module 1: Doctor & Patient Management
- Predefined doctors (`List.of()`) and patients (`Map.of()`)
- Display all doctors, filter by consultation fee (`> Rs.600`), and sort by fee
- Search doctors by specialization and patients by Patient ID

### Module 2: Appointment Booking & Management
- Book appointments with automatic fee calculation and unique ID generation (`5001+`)
- Prevent duplicate bookings for the same doctor, date, and time
- Search appointments by ID, view all appointments, view today's appointments, and cancel bookings
- Safe null/invalid ID handling via `Optional` and `sealed interface` results

### Module 3: Hospital Analytics & Async Report
- Dynamic metrics: total, booked, and cancelled appointments, total revenue, doctor-wise counts, and top doctor
- Concurrent reporting using `ExecutorService`, `Callable`, and `Future`
- Asynchronous reporting using `CompletableFuture`, `thenCombine()`, `thenApply()`, and `thenAccept()`

## Modern Java Features Used
- **Records** (`Doctor`, `Patient`, `Appointment`, `AppointmentStats`)
- **Sealed Interface & Pattern Matching** (`BookingResult`)
- **Functional Interfaces**: `Predicate`, `Function`, `Consumer`, `Supplier`
- **Streams, Collectors & Method References**
- **Optional**, **LocalDate / LocalTime**, **Switch Expressions**, **Text Blocks**, **`var`**, **`String.strip()` / `isBlank()`**
- **Concurrency**: `ExecutorService`, `Callable`, `Future`, `CompletableFuture`

## How to Compile & Run

**Prerequisites:** Java 17 or higher

### Option 1: VS Code
1. Open the `smart-hospital-management` folder in VS Code.
2. Open `src/com/hospital/HospitalApp.java`.
3. Click **Run** above `main(String[] args)`.

### Option 2: Terminal
```bash
# Compile
javac -d out src/com/hospital/model/*.java src/com/hospital/repository/*.java src/com/hospital/service/*.java src/com/hospital/HospitalApp.java

# Run
java -cp out com.hospital.HospitalApp
```

## Sample Data

| Doctor ID | Name      | Specialization | Fee     |
|-----------|-----------|----------------|---------|
| 101       | Dr. Amit  | Cardiologist   | Rs.800  |
| 102       | Dr. Priya | Dermatologist  | Rs.600  |
| 103       | Dr. Rahul | Neurologist    | Rs.1000 |
| 104       | Dr. Neha  | Dentist        | Rs.500  |
| 105       | Dr. Karan | Orthopedic     | Rs.700  |

Predefined Patient IDs: `201` (Rahul), `202` (Ananya), `203` (Vikram), `204` (Sneha), `205` (Arjun).

package com.hospital;

import com.hospital.model.Appointment;
import com.hospital.model.BookingResult;
import com.hospital.model.Doctor;
import com.hospital.repository.HospitalRepository;
import com.hospital.service.AnalyticsService;
import com.hospital.service.HospitalService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class HospitalApp {

    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter DISPLAY_TIME = DateTimeFormatter.ofPattern("hh:mm a");

    private final HospitalService hospitalService;
    private final AnalyticsService analyticsService;
    private final Scanner scanner = new Scanner(System.in);

    public HospitalApp() {
        var repository = new HospitalRepository();
        this.hospitalService = new HospitalService(repository);
        this.analyticsService = new AnalyticsService(repository);
    }

    public static void main(String[] args) {
        new HospitalApp().run();
    }

    public void run() {
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Enter Your Choice: ");

            running = switch (choice) {
                case 1 -> { handleDisplayDoctors(); yield true; }
                case 2 -> { handleSearchDoctorBySpec(); yield true; }
                case 3 -> { handleSearchPatientById(); yield true; }
                case 4 -> { handleBookAppointment(); yield true; }
                case 5 -> { handleDisplayAllAppointments(); yield true; }
                case 6 -> { handleSearchAppointmentById(); yield true; }
                case 7 -> { handleCancelAppointment(); yield true; }
                case 8 -> { handleDisplayTodaysAppointments(); yield true; }
                case 9 -> { System.out.println(analyticsService.generateHospitalReport()); yield true; }
                case 10 -> { handleAsyncReport(); yield true; }
                case 11 -> {
                    analyticsService.shutdown();
                    System.out.println("Exiting Hospital Appointment Management System. Goodbye!");
                    yield false;
                }
                default -> {
                    System.out.println("Invalid choice! Please enter a number between 1 and 11.");
                    yield true;
                }
            };
        }
    }

    private void printMenu() {
        System.out.print("""

                ====== HOSPITAL APPOINTMENT MANAGEMENT ======
                1. Display All Doctors
                2. Search Doctor By Specialization
                3. Search Patient By ID
                4. Book Appointment
                5. Display All Appointments
                6. Search Appointment By ID
                7. Cancel Appointment
                8. Display Today's Appointments
                9. Generate Hospital Report
                10. Generate Async Report
                11. Exit
                =============================================
                """);
    }

    private void handleDisplayDoctors() {
        printDoctorTable("ALL DOCTORS", hospitalService.getAllDoctors());

        System.out.print("Quick View -> [1] Fee > Rs.600  [2] Sort by Fee  [Enter] Back: ");
        var subChoice = scanner.nextLine().strip();
        if (subChoice.isBlank()) {
            return;
        }
        switch (subChoice) {
            case "1" -> printDoctorTable("DOCTORS WITH FEE > Rs.600", hospitalService.filterDoctorsAboveFee(600));
            case "2" -> printDoctorTable("DOCTORS SORTED BY FEE", hospitalService.getDoctorsSortedByFee());
            default -> System.out.println("Returning to main menu.");
        }
    }

    private void handleSearchDoctorBySpec() {
        System.out.print("Enter Specialization: ");
        var spec = scanner.nextLine().strip();
        if (spec.isBlank()) {
            System.out.println("Specialization cannot be empty.");
            return;
        }
        var results = hospitalService.searchDoctorsBySpecialization(spec);
        if (results.isEmpty()) {
            System.out.println("No doctors found for specialization: " + spec);
        } else {
            printDoctorTable("SEARCH RESULTS", results);
        }
    }

    private void handleSearchPatientById() {
        int patientId = readInt("Enter Patient ID: ");
        hospitalService.findPatientById(patientId).ifPresentOrElse(
                p -> System.out.printf("Patient Found -> ID: %d | Name: %s | Age: %d | Contact: %s%n",
                        p.id(), p.name(), p.age(), p.contact()),
                () -> System.out.println("No patient found with ID: " + patientId)
        );
    }

    private void handleBookAppointment() {
        System.out.println("========== BOOK APPOINTMENT ==========");
        int patientId = readInt("Enter Patient ID: ");
        int doctorId = readInt("Enter Doctor ID: ");

        var date = readDate("Enter Date (yyyy-MM-dd): ");
        var time = readTime("Enter Time (HH:mm): ");

        BookingResult result = hospitalService.bookAppointment(patientId, doctorId, date, time);

        // Pattern matching with sealed interface
        if (result instanceof BookingResult.Success success) {
            var a = success.appointment();
            System.out.printf("""
                    ========== CONFIRMATION ==========
                    Appointment ID   : %d
                    Patient Name     : %s
                    Doctor Name      : %s
                    Appointment      : %s
                    Time             : %s
                    Consultation Fee : Rs.%.0f
                    Status           : %s
                    Appointment booked successfully!
                    """,
                    a.appointmentId(),
                    a.patientName(),
                    a.doctorName(),
                    a.appointmentDate().format(DISPLAY_DATE),
                    a.appointmentTime().format(DISPLAY_TIME),
                    a.fee(),
                    a.status());
        } else if (result instanceof BookingResult.Failure failure) {
            System.out.println("Booking Failed: " + failure.reason());
        }
    }

    private void handleDisplayAllAppointments() {
        printAppointmentTable("ALL APPOINTMENTS", hospitalService.getAllAppointments());
    }

    private void handleSearchAppointmentById() {
        int id = readInt("Enter Appointment ID: ");
        hospitalService.findAppointmentById(id).ifPresentOrElse(
                a -> printAppointmentTable("APPOINTMENT DETAILS", List.of(a)),
                () -> System.out.println("No appointment found with ID: " + id)
        );
    }

    private void handleCancelAppointment() {
        int id = readInt("Enter Appointment ID to Cancel: ");
        hospitalService.cancelAppointment(id).ifPresentOrElse(
                a -> System.out.println("Appointment " + a.appointmentId() + " is now " + a.status() + "."),
                () -> System.out.println("No appointment found with ID: " + id)
        );
    }

    private void handleDisplayTodaysAppointments() {
        printAppointmentTable("TODAY'S APPOINTMENTS (" + LocalDate.now().format(DISPLAY_DATE) + ")",
                hospitalService.getTodaysAppointments());
    }

    private void handleAsyncReport() {
        System.out.println("Generating report asynchronously...");
        analyticsService.generateAsyncReport().join();
    }

    private void printDoctorTable(String title, List<Doctor> doctors) {
        System.out.println("\n--- " + title + " ---");
        System.out.printf("%-5s | %-12s | %-15s | %s%n", "ID", "Doctor Name", "Specialization", "Fee");
        System.out.println("--------------------------------------------------");
        doctors.forEach(HospitalService.DOCTOR_PRINTER);
    }

    private void printAppointmentTable(String title, List<Appointment> appointments) {
        System.out.println("\n--- " + title + " ---");
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        System.out.printf("%-6s | %-10s | %-12s | %-10s | %-8s | %-7s | %s%n",
                "ID", "Patient", "Doctor", "Date", "Time", "Fee", "Status");
        System.out.println("-----------------------------------------------------------------------");
        appointments.forEach(a -> System.out.printf("%-6d | %-10s | %-12s | %-10s | %-8s | Rs.%-4.0f | %s%n",
                a.appointmentId(),
                a.patientName(),
                a.doctorName(),
                a.appointmentDate().format(DISPLAY_DATE),
                a.appointmentTime().format(DISPLAY_TIME),
                a.fee(),
                a.status()));
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            var input = scanner.nextLine().strip();
            if (input.isBlank()) {
                System.out.println("Input cannot be blank. Try again.");
                continue;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid integer.");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            var input = scanner.nextLine().strip();
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use yyyy-MM-dd (e.g., 2026-12-10).");
            }
        }
    }

    private LocalTime readTime(String prompt) {
        while (true) {
            System.out.print(prompt);
            var input = scanner.nextLine().strip();
            try {
                return LocalTime.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid time format. Use HH:mm (e.g., 10:30).");
            }
        }
    }
}

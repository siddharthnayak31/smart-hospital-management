package com.hospital.service;

import com.hospital.model.Appointment;
import com.hospital.model.Appointment.Status;
import com.hospital.model.BookingResult;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.repository.HospitalRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class HospitalService {

    private final HospitalRepository repository;
    private final AtomicInteger idCounter = new AtomicInteger(5001);

    // Supplier for generating unique Appointment IDs
    private final Supplier<Integer> appointmentIdSupplier = idCounter::getAndIncrement;

    // Function for formatting doctor rows
    public static final Function<Doctor, String> DOCTOR_FORMATTER = d ->
            String.format("%-5d | %-12s | %-15s | Rs.%.0f", d.id(), d.name(), d.specialization(), d.fee());

    // Consumer for printing a formatted doctor record
    public static final Consumer<Doctor> DOCTOR_PRINTER = d ->
            System.out.println(DOCTOR_FORMATTER.apply(d));

    public HospitalService(HospitalRepository repository) {
        this.repository = repository;
    }

    // --- Module 1: Doctor & Patient Management ---

    public List<Doctor> getAllDoctors() {
        return repository.getDoctors();
    }

    public List<Doctor> searchDoctorsBySpecialization(String specialization) {
        if (specialization == null || specialization.isBlank()) {
            return List.of();
        }
        var query = specialization.strip().toLowerCase();
        Predicate<Doctor> matchesSpec = d -> d.specialization().toLowerCase().contains(query);

        return repository.getDoctors().stream()
                .filter(matchesSpec)
                .toList();
    }

    public List<Doctor> filterDoctorsAboveFee(double minFee) {
        Predicate<Doctor> feeAbove = d -> d.fee() > minFee;
        return repository.getDoctors().stream()
                .filter(feeAbove)
                .toList();
    }

    public List<Doctor> getDoctorsSortedByFee() {
        return repository.getDoctors().stream()
                .sorted(Comparator.comparingDouble(Doctor::fee))
                .toList();
    }

    public Optional<Doctor> findDoctorById(int doctorId) {
        return repository.getDoctors().stream()
                .filter(d -> d.id() == doctorId)
                .findFirst();
    }

    public Optional<Patient> findPatientById(int patientId) {
        return Optional.ofNullable(repository.getPatients().get(patientId));
    }

    // --- Module 2: Appointment Booking & Management ---

    public BookingResult bookAppointment(int patientId, int doctorId, LocalDate date, LocalTime time) {
        var patientOpt = findPatientById(patientId);
        if (patientOpt.isEmpty()) {
            return new BookingResult.Failure("Invalid Patient ID: " + patientId);
        }

        var doctorOpt = findDoctorById(doctorId);
        if (doctorOpt.isEmpty()) {
            return new BookingResult.Failure("Invalid Doctor ID: " + doctorId);
        }

        var patient = patientOpt.get();
        var doctor = doctorOpt.get();

        boolean isDuplicate = repository.getAppointments().stream()
                .anyMatch(a -> a.doctorName().equals(doctor.name())
                        && a.appointmentDate().equals(date)
                        && a.appointmentTime().equals(time)
                        && a.status() == Status.BOOKED);

        if (isDuplicate) {
            return new BookingResult.Failure(
                    "Duplicate booking! " + doctor.name() + " is already booked on " + date + " at " + time);
        }

        var appointment = new Appointment(
                appointmentIdSupplier.get(),
                patient.name(),
                doctor.name(),
                date,
                time,
                doctor.fee(),
                Status.BOOKED
        );
        repository.getAppointments().add(appointment);
        return new BookingResult.Success(appointment);
    }

    public Optional<Appointment> findAppointmentById(int appointmentId) {
        return repository.getAppointments().stream()
                .filter(a -> a.appointmentId() == appointmentId)
                .findFirst();
    }

    public List<Appointment> getAllAppointments() {
        return List.copyOf(repository.getAppointments());
    }

    public Optional<Appointment> cancelAppointment(int appointmentId) {
        var appointments = repository.getAppointments();
        for (int i = 0; i < appointments.size(); i++) {
            var current = appointments.get(i);
            if (current.appointmentId() == appointmentId) {
                if (current.status() == Status.CANCELLED) {
                    return Optional.of(current);
                }
                var cancelled = current.cancel();
                appointments.set(i, cancelled);
                return Optional.of(cancelled);
            }
        }
        return Optional.empty();
    }

    public List<Appointment> getTodaysAppointments() {
        var today = LocalDate.now();
        return repository.getAppointments().stream()
                .filter(a -> a.appointmentDate().equals(today))
                .toList();
    }
}

package com.hospital.service;

import com.hospital.model.Appointment;
import com.hospital.model.Appointment.Status;
import com.hospital.repository.HospitalRepository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class AnalyticsService {

    private final HospitalRepository repository;
    private final ExecutorService executor = Executors.newFixedThreadPool(2);

    public record AppointmentStats(
            long total,
            long booked,
            long cancelled,
            Map<String, Long> doctorWiseCount,
            String topDoctor
    ) {}

    public AnalyticsService(HospitalRepository repository) {
        this.repository = repository;
    }

    // Task 1: Calculate appointment statistics using Stream & Collectors API
    private AppointmentStats calculateAppointmentStats() {
        var appointments = repository.getAppointments();

        long total = appointments.size();
        long booked = appointments.stream()
                .filter(a -> a.status() == Status.BOOKED)
                .count();
        long cancelled = appointments.stream()
                .filter(a -> a.status() == Status.CANCELLED)
                .count();

        Map<String, Long> doctorWise = appointments.stream()
                .collect(Collectors.groupingBy(
                        Appointment::doctorName,
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        String topDoctor = doctorWise.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey() + " (" + e.getValue() + " appointments)")
                .orElse("N/A");

        return new AppointmentStats(total, booked, cancelled, doctorWise, topDoctor);
    }

    // Task 2: Calculate total revenue from booked appointments
    private double calculateTotalRevenue() {
        return repository.getAppointments().stream()
                .filter(a -> a.status() == Status.BOOKED)
                .collect(Collectors.summingDouble(Appointment::fee));
    }

    // Option 9: Concurrent report using Callable, Future & ExecutorService
    public String generateHospitalReport() {
        Callable<AppointmentStats> statsTask = this::calculateAppointmentStats;
        Callable<Double> revenueTask = this::calculateTotalRevenue;

        try {
            Future<AppointmentStats> statsFuture = executor.submit(statsTask);
            Future<Double> revenueFuture = executor.submit(revenueTask);

            var stats = statsFuture.get();
            var revenue = revenueFuture.get();
            return formatReport(stats, revenue);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Report generation was interrupted.";
        } catch (ExecutionException e) {
            return "Failed to generate report: " + e.getCause().getMessage();
        }
    }

    // Option 10: Async report using CompletableFuture, thenApply() & thenAccept()
    public CompletableFuture<Void> generateAsyncReport() {
        var statsFuture = CompletableFuture.supplyAsync(this::calculateAppointmentStats, executor);
        var revenueFuture = CompletableFuture.supplyAsync(this::calculateTotalRevenue, executor);

        return statsFuture
                .thenCombine(revenueFuture, this::formatReport)
                .thenApply(report -> report + "\n[Generated Asynchronously on " + Thread.currentThread().getName() + "]")
                .thenAccept(System.out::println);
    }

    private String formatReport(AppointmentStats stats, double totalRevenue) {
        var doctorLines = stats.doctorWiseCount().isEmpty()
                ? "No appointments recorded yet."
                : stats.doctorWiseCount().entrySet().stream()
                        .map(e -> String.format("%-12s : %d", e.getKey(), e.getValue()))
                        .collect(Collectors.joining("\n"));

        return """
                ========== HOSPITAL REPORT ==========
                Total Appointments  : %d
                Booked Appointments : %d
                Cancelled           : %d
                Total Revenue       : Rs.%.0f
                Top Doctor          : %s
                Doctor Wise Appointments:
                %s
                Report Generated Successfully!
                """.formatted(
                stats.total(),
                stats.booked(),
                stats.cancelled(),
                totalRevenue,
                stats.topDoctor(),
                doctorLines
        );
    }

    public void shutdown() {
        executor.shutdown();
    }
}

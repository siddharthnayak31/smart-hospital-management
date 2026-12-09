package com.hospital.model;

public sealed interface BookingResult permits BookingResult.Success, BookingResult.Failure {
    record Success(Appointment appointment) implements BookingResult {}
    record Failure(String reason) implements BookingResult {}
}

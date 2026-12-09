package com.hospital.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record Appointment(
        int appointmentId,
        String patientName,
        String doctorName,
        LocalDate appointmentDate,
        LocalTime appointmentTime,
        double fee,
        Status status
) {
    public enum Status {
        BOOKED, CANCELLED
    }

    public Appointment cancel() {
        return new Appointment(
                appointmentId, patientName, doctorName,
                appointmentDate, appointmentTime, fee, Status.CANCELLED
        );
    }
}

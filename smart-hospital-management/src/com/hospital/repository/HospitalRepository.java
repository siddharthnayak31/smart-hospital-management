package com.hospital.repository;

import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class HospitalRepository {

    private final List<Doctor> doctors = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    private final Map<Integer, Patient> patients = Map.of(
            201, new Patient(201, "Rahul", 28, "9876543210"),
            202, new Patient(202, "Ananya", 34, "9876543211"),
            203, new Patient(203, "Vikram", 45, "9876543212"),
            204, new Patient(204, "Sneha", 23, "9876543213"),
            205, new Patient(205, "Arjun", 52, "9876543214")
    );

    private final List<Appointment> appointments = new CopyOnWriteArrayList<>();

    public List<Doctor> getDoctors() {
        return doctors;
    }

    public Map<Integer, Patient> getPatients() {
        return patients;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }
}

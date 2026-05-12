package com.medivault.app;

import com.medivault.model.Appointment;
import com.medivault.model.BillingRecord;
import com.medivault.model.Gender;
import com.medivault.model.Patient;
import com.medivault.model.Prescription;
import com.medivault.service.MediVaultService;
import com.medivault.util.IdGenerator;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Scanner;

public final class ConsoleMain {
    private static final DateTimeFormatter APPOINTMENT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ConsoleMain() {
    }

    public static void start(MediVaultService service) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            printMenu();
            String input = scanner.nextLine().trim();

            try {
                switch (input) {
                    case "1" -> registerPatient(service, scanner);
                    case "2" -> scheduleAppointment(service, scanner);
                    case "3" -> addPrescription(service, scanner);
                    case "4" -> addBilling(service, scanner);
                    case "5" -> markBillingPaid(service, scanner);
                    case "6" -> viewPatientReport(service, scanner);
                    case "7" -> exportPatientReport(service, scanner);
                    case "8" -> showRecentActivity(service);
                    case "0" -> {
                        System.out.println("Exiting Medic Vault.");
                        return;
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n==== Medic Vault Console ====");
        System.out.println("1. Register Patient");
        System.out.println("2. Schedule Appointment");
        System.out.println("3. Add Prescription");
        System.out.println("4. Add Billing Record");
        System.out.println("5. Mark Billing Paid");
        System.out.println("6. View Full Patient Report");
        System.out.println("7. Export Patient Report");
        System.out.println("8. Show Recent Activity");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void registerPatient(MediVaultService service, Scanner scanner) {
        System.out.print("Patient Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Date of Birth (yyyy-MM-dd): ");
        LocalDate dob = LocalDate.parse(scanner.nextLine().trim());
        System.out.print("Gender (MALE/FEMALE/OTHER): ");
        Gender gender = Gender.valueOf(scanner.nextLine().trim().toUpperCase());
        System.out.print("Blood Group: ");
        String bloodGroup = scanner.nextLine().trim();
        System.out.print("Phone Number: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Initial medical history note (optional): ");
        String history = scanner.nextLine().trim();

        Patient patient = new Patient(IdGenerator.nextId("PAT"), name, dob, gender, bloodGroup, phone);
        patient.addMedicalHistory(history);
        service.registerPatient(patient);

        System.out.println("Patient registered with ID: " + patient.getPatientId());
    }

    private static void scheduleAppointment(MediVaultService service, Scanner scanner) {
        System.out.print("Patient ID: ");
        String patientId = scanner.nextLine().trim();
        System.out.print("Doctor Name: ");
        String doctorName = scanner.nextLine().trim();
        System.out.print("Reason: ");
        String reason = scanner.nextLine().trim();
        System.out.print("Appointment DateTime (yyyy-MM-dd HH:mm): ");
        LocalDateTime dateTime = LocalDateTime.parse(scanner.nextLine().trim(), APPOINTMENT_FORMAT);

        Appointment appointment = new Appointment(
                IdGenerator.nextId("APT"),
                patientId,
                doctorName,
                reason,
                dateTime
        );

        service.addAppointment(appointment);
        System.out.println("Appointment created: " + appointment.getAppointmentId());
    }

    private static void addPrescription(MediVaultService service, Scanner scanner) {
        System.out.print("Patient ID: ");
        String patientId = scanner.nextLine().trim();
        System.out.print("Doctor Name: ");
        String doctorName = scanner.nextLine().trim();
        System.out.print("Medications (comma separated): ");
        String medications = scanner.nextLine().trim();
        System.out.print("Instructions: ");
        String instructions = scanner.nextLine().trim();

        Prescription prescription = new Prescription(
                IdGenerator.nextId("RX"),
                patientId,
                doctorName,
                Arrays.stream(medications.split(","))
                        .map(String::trim)
                        .filter(value -> !value.isBlank())
                        .toList(),
                instructions,
                LocalDate.now()
        );

        service.addPrescription(prescription);
        System.out.println("Prescription created: " + prescription.getPrescriptionId());
    }

    private static void addBilling(MediVaultService service, Scanner scanner) {
        System.out.print("Patient ID: ");
        String patientId = scanner.nextLine().trim();
        System.out.print("Billing Description: ");
        String description = scanner.nextLine().trim();
        System.out.print("Amount: ");
        double amount = Double.parseDouble(scanner.nextLine().trim());

        BillingRecord billingRecord = new BillingRecord(
                IdGenerator.nextId("BILL"),
                patientId,
                description,
                amount
        );

        service.addBillingRecord(billingRecord);
        System.out.println("Billing record created: " + billingRecord.getBillingId());
    }

    private static void markBillingPaid(MediVaultService service, Scanner scanner) {
        System.out.print("Billing ID: ");
        String billingId = scanner.nextLine().trim();
        service.markBillingPaid(billingId);
        System.out.println("Billing marked as paid.");
    }

    private static void viewPatientReport(MediVaultService service, Scanner scanner) {
        System.out.print("Patient ID: ");
        String patientId = scanner.nextLine().trim();
        System.out.println();
        System.out.println(service.buildPatientReport(patientId));
        System.out.println("\nData file: " + service.getStorageLocation());
    }

    private static void exportPatientReport(MediVaultService service, Scanner scanner) {
        System.out.print("Patient ID: ");
        String patientId = scanner.nextLine().trim();
        Path reportPath = service.exportPatientReport(patientId);
        System.out.println("Report exported to: " + reportPath);
    }

    private static void showRecentActivity(MediVaultService service) {
        System.out.println("\nRecent Activity:");
        for (String activity : service.getRecentActivities()) {
            System.out.println("- " + activity);
        }
    }
}

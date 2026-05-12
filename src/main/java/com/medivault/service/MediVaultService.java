package com.medivault.service;

import com.medivault.exception.MedicVaultException;
import com.medivault.model.Appointment;
import com.medivault.model.BillingRecord;
import com.medivault.model.Patient;
import com.medivault.model.Prescription;
import com.medivault.model.VaultRecord;
import com.medivault.storage.MediVaultSnapshot;
import com.medivault.storage.MediVaultStorage;
import com.medivault.util.RecentActivityLog;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;

public class MediVaultService {
    private final MediVaultStorage storage;
    private final Map<String, Patient> patients;
    private final List<Appointment> appointments;
    private final List<Prescription> prescriptions;
    private final List<BillingRecord> billingRecords;
    private final RecentActivityLog<String> recentActivityLog = new RecentActivityLog<>(10);

    public MediVaultService() {
        this(new MediVaultStorage());
    }

    public MediVaultService(MediVaultStorage storage) {
        this.storage = storage;
        MediVaultSnapshot snapshot = storage.load();
        this.patients = new HashMap<>(snapshot.getPatients());
        this.appointments = new ArrayList<>(snapshot.getAppointments());
        this.prescriptions = new ArrayList<>(snapshot.getPrescriptions());
        this.billingRecords = new ArrayList<>(snapshot.getBillingRecords());
        recordActivity("Loaded Medic Vault data from " + storage.getFilePath().getFileName());
    }

    public void registerPatient(Patient patient) {
        requireText(patient.getPatientId(), "Patient ID is required.");
        requireText(patient.getFullName(), "Patient name is required.");
        requireText(patient.getBloodGroup(), "Blood group is required.");
        requireText(patient.getPhone(), "Phone number is required.");
        patients.put(patient.getPatientId(), patient);
        recordActivity("Registered patient " + patient.getPatientId());
        persist();
    }

    public Optional<Patient> findPatient(String patientId) {
        return Optional.ofNullable(patients.get(patientId));
    }

    public List<Patient> getAllPatients() {
        TreeSet<Patient> sortedPatients = new TreeSet<>(patients.values());
        return new ArrayList<>(sortedPatients);
    }

    public void addAppointment(Appointment appointment) {
        ensurePatientExists(appointment.getPatientId());
        requireText(appointment.getDoctorName(), "Doctor name is required.");
        requireText(appointment.getReason(), "Appointment reason is required.");
        appointments.add(appointment);
        recordActivity("Scheduled appointment " + appointment.getAppointmentId());
        persist();
    }

    public void addPrescription(Prescription prescription) {
        ensurePatientExists(prescription.getPatientId());
        requireText(prescription.getDoctorName(), "Doctor name is required.");
        if (prescription.getMedications().isEmpty()) {
            throw new MedicVaultException("At least one medication is required.");
        }
        prescriptions.add(prescription);
        recordActivity("Created prescription " + prescription.getPrescriptionId());
        persist();
    }

    public void addBillingRecord(BillingRecord billingRecord) {
        ensurePatientExists(billingRecord.getPatientId());
        requireText(billingRecord.getDescription(), "Billing description is required.");
        if (billingRecord.getAmount() <= 0) {
            throw new MedicVaultException("Billing amount must be greater than zero.");
        }
        billingRecords.add(billingRecord);
        recordActivity("Created billing record " + billingRecord.getBillingId());
        persist();
    }

    public void markBillingPaid(String billingId) {
        BillingRecord record = billingRecords.stream()
                .filter(billing -> billing.getBillingId().equalsIgnoreCase(billingId))
                .findFirst()
                .orElseThrow(() -> new MedicVaultException("Billing record not found: " + billingId));

        record.markPaid();
        recordActivity("Marked billing record paid " + record.getBillingId());
        persist();
    }

    public List<Appointment> getAppointmentsByPatient(String patientId) {
        return appointments.stream()
                .filter(appointment -> appointment.getPatientId().equals(patientId))
                .toList();
    }

    public List<Prescription> getPrescriptionsByPatient(String patientId) {
        return prescriptions.stream()
                .filter(prescription -> prescription.getPatientId().equals(patientId))
                .toList();
    }

    public List<BillingRecord> getBillingByPatient(String patientId) {
        return billingRecords.stream()
                .filter(billing -> billing.getPatientId().equals(patientId))
                .toList();
    }

    public double getOutstandingAmount(String patientId) {
        return getBillingByPatient(patientId).stream()
                .filter(billing -> !billing.isPaid())
                .mapToDouble(BillingRecord::getAmount)
                .sum();
    }

    public Path getStorageLocation() {
        return storage.getFilePath();
    }

    public List<String> getRecentActivities() {
        return recentActivityLog.entries();
    }

    public VaultStatistics getStatistics() {
        long unpaidBills = billingRecords.stream()
                .filter(billingRecord -> !billingRecord.isPaid())
                .count();

        return new VaultStatistics(
                patients.size(),
                appointments.size(),
                prescriptions.size(),
                billingRecords.size(),
                unpaidBills
        );
    }

    public String buildPatientReport(String patientId) {
        Patient patient = findPatient(patientId)
                .orElseThrow(() -> new MedicVaultException("Patient not found: " + patientId));

        double outstandingAmount = getOutstandingAmount(patientId);
        assert outstandingAmount >= 0 : "Outstanding amount cannot be negative";

        StringBuilder builder = new StringBuilder();
        builder.append("Patient ID: ").append(patient.getPatientId()).append('\n');
        builder.append("Name: ").append(patient.getFullName()).append('\n');
        builder.append("DOB: ").append(patient.getDateOfBirth()).append('\n');
        builder.append("Gender: ").append(patient.getGender()).append('\n');
        builder.append("Blood Group: ").append(patient.getBloodGroup()).append('\n');
        builder.append("Phone: ").append(patient.getPhone()).append('\n');
        builder.append("Medical History: ");

        if (patient.getMedicalHistory().isEmpty()) {
            builder.append("None");
        } else {
            builder.append(String.join(" | ", patient.getMedicalHistory()));
        }

        builder.append("\n\nAppointments:\n");
        appendRecordLines(builder, getAppointmentsByPatient(patientId));
        builder.append("\nPrescriptions:\n");
        appendRecordLines(builder, getPrescriptionsByPatient(patientId));
        builder.append("\nBilling:\n");
        appendRecordLines(builder, getBillingByPatient(patientId));
        builder.append("\nOutstanding Amount: ")
                .append(String.format("%.2f", outstandingAmount));
        return builder.toString();
    }

    public Path exportPatientReport(String patientId) {
        String report = buildPatientReport(patientId);
        Path reportDirectory = getStorageLocation().getParent().resolve("reports");
        Path reportPath = reportDirectory.resolve(patientId + "-report.txt");

        try {
            Files.createDirectories(reportDirectory);
            try (BufferedWriter writer = Files.newBufferedWriter(
                    reportPath,
                    StandardCharsets.UTF_8
            )) {
                writer.write(report);
            }
        } catch (IOException ex) {
            throw new MedicVaultException("Failed to export patient report for " + patientId, ex);
        }

        recordActivity("Exported report for " + patientId);
        return reportPath.toAbsolutePath();
    }

    private void appendRecordLines(StringBuilder builder, List<? extends VaultRecord> records) {
        if (records.isEmpty()) {
            builder.append("None\n");
            return;
        }

        for (VaultRecord record : records) {
            builder.append("- ").append(record.summary()).append('\n');
        }
    }

    private void ensurePatientExists(String patientId) {
        requireText(patientId, "Patient ID is required.");
        if (!patients.containsKey(patientId)) {
            throw new MedicVaultException("Patient not found: " + patientId);
        }
    }

    private void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new MedicVaultException(message);
        }
    }

    private void recordActivity(String activity) {
        recentActivityLog.record(activity);
    }

    private void persist() {
        storage.save(new MediVaultSnapshot(patients, appointments, prescriptions, billingRecords));
    }

    public static final class VaultStatistics {
        private final int patientCount;
        private final int appointmentCount;
        private final int prescriptionCount;
        private final int billingCount;
        private final long unpaidBillingCount;

        public VaultStatistics(int patientCount, int appointmentCount, int prescriptionCount,
                               int billingCount, long unpaidBillingCount) {
            this.patientCount = patientCount;
            this.appointmentCount = appointmentCount;
            this.prescriptionCount = prescriptionCount;
            this.billingCount = billingCount;
            this.unpaidBillingCount = unpaidBillingCount;
        }

        public int getPatientCount() {
            return patientCount;
        }

        public int getAppointmentCount() {
            return appointmentCount;
        }

        public int getPrescriptionCount() {
            return prescriptionCount;
        }

        public int getBillingCount() {
            return billingCount;
        }

        public long getUnpaidBillingCount() {
            return unpaidBillingCount;
        }
    }
}

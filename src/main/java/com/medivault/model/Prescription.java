package com.medivault.model;

import java.io.Serial;
import java.time.LocalDate;
import java.util.List;

public class Prescription extends VaultRecord {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String doctorName;
    private final List<String> medications;
    private final String instructions;
    private final LocalDate issueDate;

    public Prescription(String prescriptionId, String patientId, String doctorName, List<String> medications,
                        String instructions, LocalDate issueDate) {
        super(prescriptionId, patientId, issueDate.atStartOfDay());
        this.doctorName = doctorName;
        this.medications = List.copyOf(medications);
        this.instructions = instructions;
        this.issueDate = issueDate;
    }

    public String getPrescriptionId() {
        return getRecordId();
    }

    public String getDoctorName() {
        return doctorName;
    }

    public List<String> getMedications() {
        return medications;
    }

    public String getInstructions() {
        return instructions;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    @Override
    public String getRecordType() {
        return "Prescription";
    }

    @Override
    public String summary() {
        return "Prescription{" +
                "prescriptionId='" + getPrescriptionId() + '\'' +
                ", patientId='" + getPatientId() + '\'' +
                ", doctorName='" + doctorName + '\'' +
                ", medications=" + medications +
                ", instructions='" + instructions + '\'' +
                ", issueDate=" + issueDate +
                '}';
    }
}

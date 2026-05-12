package com.medivault.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Patient implements Serializable, Comparable<Patient>, Identifiable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String patientId;
    private final String fullName;
    private final LocalDate dateOfBirth;
    private final Gender gender;
    private final String bloodGroup;
    private final String phone;
    private final List<String> medicalHistory = new ArrayList<>();

    public Patient(String patientId, String fullName, LocalDate dateOfBirth, Gender gender,
                   String bloodGroup, String phone) {
        this.patientId = patientId;
        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.bloodGroup = bloodGroup;
        this.phone = phone;
    }

    public String getPatientId() {
        return patientId;
    }

    @Override
    public String getId() {
        return patientId;
    }

    public String getFullName() {
        return fullName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public Gender getGender() {
        return gender;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public String getPhone() {
        return phone;
    }

    public List<String> getMedicalHistory() {
        return List.copyOf(medicalHistory);
    }

    public void addMedicalHistory(String note) {
        if (note != null && !note.isBlank()) {
            medicalHistory.add(note.trim());
        }
    }

    @Override
    public int compareTo(Patient other) {
        int nameResult = fullName.compareToIgnoreCase(other.fullName);
        if (nameResult != 0) {
            return nameResult;
        }
        return patientId.compareToIgnoreCase(other.patientId);
    }

    @Override
    public String toString() {
        return "Patient{" +
                "patientId='" + patientId + '\'' +
                ", fullName='" + fullName + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", gender=" + gender +
                ", bloodGroup='" + bloodGroup + '\'' +
                ", phone='" + phone + '\'' +
                ", medicalHistory=" + medicalHistory +
                '}';
    }
}

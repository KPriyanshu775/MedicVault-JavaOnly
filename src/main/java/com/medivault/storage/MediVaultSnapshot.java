package com.medivault.storage;

import com.medivault.model.Appointment;
import com.medivault.model.BillingRecord;
import com.medivault.model.Patient;
import com.medivault.model.Prescription;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MediVaultSnapshot implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final Map<String, Patient> patients;
    private final List<Appointment> appointments;
    private final List<Prescription> prescriptions;
    private final List<BillingRecord> billingRecords;

    public MediVaultSnapshot(Map<String, Patient> patients, List<Appointment> appointments,
                             List<Prescription> prescriptions, List<BillingRecord> billingRecords) {
        this.patients = new LinkedHashMap<>(patients);
        this.appointments = new ArrayList<>(appointments);
        this.prescriptions = new ArrayList<>(prescriptions);
        this.billingRecords = new ArrayList<>(billingRecords);
    }

    public static MediVaultSnapshot empty() {
        return new MediVaultSnapshot(Map.of(), List.of(), List.of(), List.of());
    }

    public Map<String, Patient> getPatients() {
        return new LinkedHashMap<>(patients);
    }

    public List<Appointment> getAppointments() {
        return new ArrayList<>(appointments);
    }

    public List<Prescription> getPrescriptions() {
        return new ArrayList<>(prescriptions);
    }

    public List<BillingRecord> getBillingRecords() {
        return new ArrayList<>(billingRecords);
    }
}

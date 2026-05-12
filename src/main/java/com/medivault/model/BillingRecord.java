package com.medivault.model;

import java.io.Serial;
import java.time.LocalDateTime;

public class BillingRecord extends VaultRecord {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String description;
    private final double amount;
    private boolean paid;

    public BillingRecord(String billingId, String patientId, String description, double amount) {
        super(billingId, patientId, LocalDateTime.now());
        this.description = description;
        this.amount = amount;
        this.paid = false;
    }

    public String getBillingId() {
        return getRecordId();
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    public boolean isPaid() {
        return paid;
    }

    public void markPaid() {
        paid = true;
    }

    @Override
    public String getRecordType() {
        return "Billing";
    }

    @Override
    public String summary() {
        return "BillingRecord{" +
                "billingId='" + getBillingId() + '\'' +
                ", patientId='" + getPatientId() + '\'' +
                ", description='" + description + '\'' +
                ", amount=" + amount +
                ", paid=" + paid +
                '}';
    }
}

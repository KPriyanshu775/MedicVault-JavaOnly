package com.medivault.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

public abstract class VaultRecord implements Serializable, Comparable<VaultRecord>, Identifiable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String recordId;
    private final String patientId;
    private final LocalDateTime createdAt;

    protected VaultRecord(String recordId, String patientId, LocalDateTime createdAt) {
        this.recordId = recordId;
        this.patientId = patientId;
        this.createdAt = createdAt;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getPatientId() {
        return patientId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String getId() {
        return recordId;
    }

    @Override
    public int compareTo(VaultRecord other) {
        int createdAtResult = createdAt.compareTo(other.createdAt);
        if (createdAtResult != 0) {
            return createdAtResult;
        }
        return recordId.compareTo(other.recordId);
    }

    public abstract String getRecordType();

    public abstract String summary();

    @Override
    public String toString() {
        return summary();
    }
}

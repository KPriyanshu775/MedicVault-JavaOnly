package com.medivault.model;

import java.io.Serial;
import java.time.LocalDateTime;

public class Appointment extends VaultRecord {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String doctorName;
    private final String reason;
    private final LocalDateTime dateTime;
    private AppointmentStatus status;

    public Appointment(String appointmentId, String patientId, String doctorName,
                       String reason, LocalDateTime dateTime) {
        super(appointmentId, patientId, LocalDateTime.now());
        this.doctorName = doctorName;
        this.reason = reason;
        this.dateTime = dateTime;
        this.status = AppointmentStatus.SCHEDULED;
    }

    public String getAppointmentId() {
        return getRecordId();
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    @Override
    public String getRecordType() {
        return "Appointment";
    }

    @Override
    public String summary() {
        return "Appointment{" +
                "appointmentId='" + getAppointmentId() + '\'' +
                ", patientId='" + getPatientId() + '\'' +
                ", doctorName='" + doctorName + '\'' +
                ", reason='" + reason + '\'' +
                ", dateTime=" + dateTime +
                ", status=" + status +
                '}';
    }
}

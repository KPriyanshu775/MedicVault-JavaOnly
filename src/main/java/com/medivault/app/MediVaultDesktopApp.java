package com.medivault.app;

import com.medivault.model.Appointment;
import com.medivault.model.BillingRecord;
import com.medivault.model.Gender;
import com.medivault.model.Patient;
import com.medivault.model.Prescription;
import com.medivault.service.MediVaultService;
import com.medivault.util.IdGenerator;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

public class MediVaultDesktopApp extends JFrame {
    private static final DateTimeFormatter APPOINTMENT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final MediVaultService service;
    private final DefaultComboBoxModel<String> patientIdsModel = new DefaultComboBoxModel<>();
    private final JTextArea dashboard = new JTextArea();
    private final JTextArea patientReportArea = new JTextArea();

    public MediVaultDesktopApp(MediVaultService service) {
        super("Medic Vault Desktop");
        this.service = service;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 720);
        setMinimumSize(new Dimension(980, 720));
        setLocationRelativeTo(null);

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        header.add(new JLabel("Medic Vault Java-Only Desktop"), BorderLayout.WEST);
        header.add(new JLabel("Storage: " + service.getStorageLocation()), BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Register Patient", buildRegisterPanel());
        tabs.addTab("Appointment", buildAppointmentPanel());
        tabs.addTab("Prescription", buildPrescriptionPanel());
        tabs.addTab("Billing", buildBillingPanel());
        tabs.addTab("Patient Records", buildPatientRecordPanel());

        dashboard.setEditable(false);
        dashboard.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        patientReportArea.setEditable(false);
        patientReportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        patientReportArea.setText("Select a patient to view the full record.");

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                tabs,
                new JScrollPane(dashboard)
        );
        splitPane.setResizeWeight(0.72);

        JPanel root = new JPanel(new BorderLayout());
        root.add(header, BorderLayout.NORTH);
        root.add(splitPane, BorderLayout.CENTER);

        add(root);
        refreshPatientIds();
        refreshDashboard();
    }

    private JPanel buildRegisterPanel() {
        JPanel panel = createFormPanel();

        JTextField nameField = new JTextField();
        JTextField dobField = new JTextField("2000-01-01");
        JComboBox<Gender> genderBox = new JComboBox<>(Gender.values());
        JTextField bloodField = new JTextField("O+");
        JTextField phoneField = new JTextField();
        JTextField historyField = new JTextField();

        panel.add(label("Full Name"));
        panel.add(nameField);
        panel.add(label("Date of Birth (yyyy-MM-dd)"));
        panel.add(dobField);
        panel.add(label("Gender"));
        panel.add(genderBox);
        panel.add(label("Blood Group"));
        panel.add(bloodField);
        panel.add(label("Phone"));
        panel.add(phoneField);
        panel.add(label("Medical History Note"));
        panel.add(historyField);

        JButton submit = new JButton("Register Patient");
        submit.addActionListener(event -> handleAction(() -> {
            Patient patient = new Patient(
                    IdGenerator.nextId("PAT"),
                    nameField.getText().trim(),
                    LocalDate.parse(dobField.getText().trim()),
                    (Gender) genderBox.getSelectedItem(),
                    bloodField.getText().trim(),
                    phoneField.getText().trim()
            );
            patient.addMedicalHistory(historyField.getText().trim());
            service.registerPatient(patient);
            refreshPatientIds();
            refreshDashboard();
            patientReportArea.setText(service.buildPatientReport(patient.getPatientId()));
            JOptionPane.showMessageDialog(this, "Patient registered: " + patient.getPatientId());
        }));

        panel.add(submit);
        return panel;
    }

    private JPanel buildAppointmentPanel() {
        JPanel panel = createFormPanel();

        JComboBox<String> patientBox = new JComboBox<>(patientIdsModel);
        JTextField doctorField = new JTextField();
        JTextField reasonField = new JTextField();
        JTextField dateTimeField = new JTextField("2026-05-20 10:30");

        panel.add(label("Patient ID"));
        panel.add(patientBox);
        panel.add(label("Doctor Name"));
        panel.add(doctorField);
        panel.add(label("Reason"));
        panel.add(reasonField);
        panel.add(label("Appointment DateTime (yyyy-MM-dd HH:mm)"));
        panel.add(dateTimeField);

        JButton submit = new JButton("Schedule Appointment");
        submit.addActionListener(event -> handleAction(() -> {
            String patientId = selectedPatientId(patientBox);
            Appointment appointment = new Appointment(
                    IdGenerator.nextId("APT"),
                    patientId,
                    doctorField.getText().trim(),
                    reasonField.getText().trim(),
                    LocalDateTime.parse(dateTimeField.getText().trim(), APPOINTMENT_FORMAT)
            );
            service.addAppointment(appointment);
            refreshDashboard();
            patientReportArea.setText(service.buildPatientReport(patientId));
            JOptionPane.showMessageDialog(this, "Appointment created: " + appointment.getAppointmentId());
        }));

        panel.add(submit);
        return panel;
    }

    private JPanel buildPrescriptionPanel() {
        JPanel panel = createFormPanel();

        JComboBox<String> patientBox = new JComboBox<>(patientIdsModel);
        JTextField doctorField = new JTextField();
        JTextField medsField = new JTextField("Paracetamol 500mg, Vitamin D");
        JTextField instructionsField = new JTextField();

        panel.add(label("Patient ID"));
        panel.add(patientBox);
        panel.add(label("Doctor Name"));
        panel.add(doctorField);
        panel.add(label("Medications (comma separated)"));
        panel.add(medsField);
        panel.add(label("Instructions"));
        panel.add(instructionsField);

        JButton submit = new JButton("Add Prescription");
        submit.addActionListener(event -> handleAction(() -> {
            String patientId = selectedPatientId(patientBox);
            Prescription prescription = new Prescription(
                    IdGenerator.nextId("RX"),
                    patientId,
                    doctorField.getText().trim(),
                    Arrays.stream(medsField.getText().split(","))
                            .map(String::trim)
                            .filter(value -> !value.isBlank())
                            .toList(),
                    instructionsField.getText().trim(),
                    LocalDate.now()
            );
            service.addPrescription(prescription);
            refreshDashboard();
            patientReportArea.setText(service.buildPatientReport(patientId));
            JOptionPane.showMessageDialog(this, "Prescription created: " + prescription.getPrescriptionId());
        }));

        panel.add(submit);
        return panel;
    }

    private JPanel buildBillingPanel() {
        JPanel panel = createFormPanel();

        JComboBox<String> patientBox = new JComboBox<>(patientIdsModel);
        DefaultComboBoxModel<String> billingModel = new DefaultComboBoxModel<>();
        JComboBox<String> billingBox = new JComboBox<>(billingModel);
        JTextField descriptionField = new JTextField();
        JTextField amountField = new JTextField("500.00");

        patientBox.addActionListener(event -> refreshBillingOptions(selectedItem(patientBox), billingModel));

        panel.add(label("Patient ID"));
        panel.add(patientBox);
        panel.add(label("Description"));
        panel.add(descriptionField);
        panel.add(label("Amount"));
        panel.add(amountField);
        panel.add(label("Unpaid Billing ID"));
        panel.add(billingBox);

        JButton addBilling = new JButton("Add Billing Record");
        addBilling.addActionListener(event -> handleAction(() -> {
            String patientId = selectedPatientId(patientBox);
            BillingRecord billingRecord = new BillingRecord(
                    IdGenerator.nextId("BILL"),
                    patientId,
                    descriptionField.getText().trim(),
                    Double.parseDouble(amountField.getText().trim())
            );
            service.addBillingRecord(billingRecord);
            refreshBillingOptions(patientId, billingModel);
            refreshDashboard();
            patientReportArea.setText(service.buildPatientReport(patientId));
            JOptionPane.showMessageDialog(this, "Billing added: " + billingRecord.getBillingId());
        }));

        JButton markPaid = new JButton("Mark Selected Bill Paid");
        markPaid.addActionListener(event -> handleAction(() -> {
            String billingId = selectedItem(billingBox);
            if (billingId == null || billingId.isBlank()) {
                throw new IllegalStateException("No unpaid bill available for the selected patient.");
            }
            service.markBillingPaid(billingId);
            refreshBillingOptions(selectedPatientId(patientBox), billingModel);
            refreshDashboard();
            patientReportArea.setText(service.buildPatientReport(selectedPatientId(patientBox)));
            JOptionPane.showMessageDialog(this, "Billing marked as paid.");
        }));

        JButton summaryButton = new JButton("Show Patient Summary");
        summaryButton.addActionListener(event -> handleAction(() -> {
            String patientId = selectedPatientId(patientBox);
            patientReportArea.setText(service.buildPatientReport(patientId));
            JOptionPane.showMessageDialog(this,
                    "Outstanding Amount: " + String.format("%.2f", service.getOutstandingAmount(patientId)));
        }));

        panel.add(addBilling);
        panel.add(markPaid);
        panel.add(summaryButton);

        refreshBillingOptions(selectedItem(patientBox), billingModel);
        return panel;
    }

    private JPanel buildPatientRecordPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.X_AXIS));

        JComboBox<String> patientBox = new JComboBox<>(patientIdsModel);
        JButton refreshButton = new JButton("Load Record");
        refreshButton.addActionListener(event -> handleAction(() -> {
            String patientId = selectedPatientId(patientBox);
            patientReportArea.setText(service.buildPatientReport(patientId));
        }));
        JButton exportButton = new JButton("Export Report");
        exportButton.addActionListener(event -> handleAction(() -> exportPatientReport(patientBox)));

        top.add(label("Patient ID"));
        top.add(patientBox);
        top.add(refreshButton);
        top.add(exportButton);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(patientReportArea), BorderLayout.CENTER);
        return panel;
    }

    private void refreshPatientIds() {
        patientIdsModel.removeAllElements();
        for (Patient patient : service.getAllPatients()) {
            patientIdsModel.addElement(patient.getPatientId());
        }
    }

    private void refreshBillingOptions(String patientId, DefaultComboBoxModel<String> billingModel) {
        billingModel.removeAllElements();
        if (patientId == null || patientId.isBlank()) {
            return;
        }

        for (BillingRecord billingRecord : service.getBillingByPatient(patientId)) {
            if (!billingRecord.isPaid()) {
                billingModel.addElement(billingRecord.getBillingId());
            }
        }
    }

    private void refreshDashboard() {
        MediVaultService.VaultStatistics statistics = service.getStatistics();
        StringBuilder builder = new StringBuilder();
        builder.append("Patients: ").append(statistics.getPatientCount()).append('\n');
        builder.append("Appointments: ").append(statistics.getAppointmentCount()).append('\n');
        builder.append("Prescriptions: ").append(statistics.getPrescriptionCount()).append('\n');
        builder.append("Billing Records: ").append(statistics.getBillingCount()).append('\n');
        builder.append("Unpaid Bills: ").append(statistics.getUnpaidBillingCount()).append('\n');
        builder.append("Data File: ").append(service.getStorageLocation()).append("\n\n");

        for (Patient patient : service.getAllPatients()) {
            int appointmentCount = service.getAppointmentsByPatient(patient.getPatientId()).size();
            int prescriptionCount = service.getPrescriptionsByPatient(patient.getPatientId()).size();
            int billCount = service.getBillingByPatient(patient.getPatientId()).size();

            builder.append(patient.getPatientId())
                    .append(" | ")
                    .append(patient.getFullName())
                    .append(" | Appointments: ").append(appointmentCount)
                    .append(" | Prescriptions: ").append(prescriptionCount)
                    .append(" | Bills: ").append(billCount)
                    .append(" | Outstanding: ").append(String.format("%.2f", service.getOutstandingAmount(patient.getPatientId())))
                    .append('\n');
        }

        if (service.getAllPatients().isEmpty()) {
            builder.append("No patient records yet.");
        }

        builder.append("\nRecent Activity:\n");
        for (String activity : service.getRecentActivities()) {
            builder.append("- ").append(activity).append('\n');
        }

        dashboard.setText(builder.toString());
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return panel;
    }

    private JLabel label(String text) {
        return new JLabel(text);
    }

    private String selectedPatientId(JComboBox<String> patientBox) {
        String patientId = selectedItem(patientBox);
        if (patientId == null || patientId.isBlank()) {
            throw new IllegalStateException("Please register a patient first.");
        }
        return patientId;
    }

    private String selectedItem(JComboBox<String> comboBox) {
        Object value = comboBox.getSelectedItem();
        return value == null ? null : value.toString();
    }

    private void handleAction(Action action) {
        try {
            action.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportPatientReport(JComboBox<String> patientBox) {
        String patientId = selectedPatientId(patientBox);
        Thread exportThread = new Thread(() -> {
            try {
                Path reportPath = service.exportPatientReport(patientId);
                String report = service.buildPatientReport(patientId);
                SwingUtilities.invokeLater(() -> {
                    patientReportArea.setText(report);
                    refreshDashboard();
                    JOptionPane.showMessageDialog(this, "Report exported to:\n" + reportPath);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Export Error",
                        JOptionPane.ERROR_MESSAGE
                ));
            }
        }, "medivault-report-exporter");
        exportThread.start();
    }

    @FunctionalInterface
    private interface Action {
        void run();
    }
}

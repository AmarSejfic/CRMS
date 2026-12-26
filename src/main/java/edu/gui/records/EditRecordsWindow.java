package edu.gui.records;

import edu.model.CriminalRecord;
import edu.service.CriminalRecordService;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

public class EditRecordsWindow extends JFrame {

    private final CriminalRecordService service;
    private CriminalRecord loadedRecord;

    private JTextField recordIdField;
    private JTextField nameField;
    private JTextField crimeField;
    private JTextField sentenceField;
    private JComboBox<String> genderComboBox;
    private JTextField nationalityField;
    private JTextField bailStatusField;
    private JTextField jailTermField;

    public EditRecordsWindow() {
        service = new CriminalRecordService();

        setTitle("Edit Criminal Records");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        recordIdField = new JTextField(15);
        nameField = new JTextField(15);
        crimeField = new JTextField(15);
        sentenceField = new JTextField(15);
        genderComboBox = new JComboBox<>(new String[]{"Male", "Female", "Other", "Unknown"});
        nationalityField = new JTextField(15);
        bailStatusField = new JTextField(15);
        jailTermField = new JTextField(15);

        // Traka za pretragu
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.add(recordIdField, BorderLayout.CENTER);
        JButton searchButton = new JButton("Search");
        searchPanel.add(searchButton, BorderLayout.EAST);

        addRow(panel, gbc, 0, "Record ID:", searchPanel);
        addRow(panel, gbc, 1, "Name:", nameField);
        addRow(panel, gbc, 2, "Crime:", crimeField);
        addRow(panel, gbc, 3, "Sentence (Years):", sentenceField);
        addRow(panel, gbc, 4, "Gender:", genderComboBox);
        addRow(panel, gbc, 5, "Nationality:", nationalityField);
        addRow(panel, gbc, 6, "Bail Status:", bailStatusField);
        addRow(panel, gbc, 7, "Jail Term:", jailTermField);

        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton updateButton = new JButton("Update Record");
        JButton deleteButton = new JButton("Delete Record");
        JButton clearButton = new JButton("Clear Form");
        JButton exitButton = new JButton("Exit");
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);
        panel.add(buttonPanel, gbc);

        add(panel, BorderLayout.CENTER);

        searchButton.addActionListener(e -> searchRecord());
        updateButton.addActionListener(e -> updateRecord());
        deleteButton.addActionListener(e -> deleteRecord());
        clearButton.addActionListener(e -> clearForm());
        exitButton.addActionListener(e -> dispose());
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void searchRecord() {
        String recordId = recordIdField.getText().trim();
        if (recordId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Record ID.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Optional<CriminalRecord> found = service.findRecordByAppId(recordId);
            if (found.isPresent()) {
                loadedRecord = found.get();
                nameField.setText(loadedRecord.getName());
                crimeField.setText(loadedRecord.getCrime());
                sentenceField.setText(String.valueOf(loadedRecord.getSentenceYears()));
                genderComboBox.setSelectedItem(loadedRecord.getGender());
                nationalityField.setText(loadedRecord.getNationality());
                bailStatusField.setText(loadedRecord.getBailStatus());
                jailTermField.setText(loadedRecord.getJailTerm());
            } else {
                loadedRecord = null;
                JOptionPane.showMessageDialog(this, "No record found with ID: " + recordId,
                        "Not Found", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateRecord() {
        if (loadedRecord == null) {
            JOptionPane.showMessageDialog(this, "Search for a record first.",
                    "No Record Loaded", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = nameField.getText().trim();
        String crime = crimeField.getText().trim();
        String sentenceStr = sentenceField.getText().trim();
        String nationality = nationalityField.getText().trim();

        if (name.isEmpty() || crime.isEmpty() || sentenceStr.isEmpty() || nationality.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Name, Crime, Sentence and Nationality are required.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int sentenceYears;
        try {
            sentenceYears = Integer.parseInt(sentenceStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Sentence (Years) must be a valid number.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            CriminalRecord updated = new CriminalRecord(
                    loadedRecord.getRecordId(), name, crime, sentenceYears,
                    genderComboBox.getSelectedItem().toString(), nationality,
                    bailStatusField.getText().trim(), jailTermField.getText().trim());

            boolean ok = service.updateRecord(loadedRecord.getId(), updated);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Record updated successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Update failed: record no longer exists.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteRecord() {
        if (loadedRecord == null) {
            JOptionPane.showMessageDialog(this, "Search for a record first.",
                    "No Record Loaded", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete record " + loadedRecord.getRecordId() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean ok = service.deleteRecord(loadedRecord.getId());
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Record deleted successfully.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(this, "Delete failed: record not found.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        loadedRecord = null;
        recordIdField.setText("");
        nameField.setText("");
        crimeField.setText("");
        sentenceField.setText("");
        genderComboBox.setSelectedIndex(0);
        nationalityField.setText("");
        bailStatusField.setText("");
        jailTermField.setText("");
    }
}
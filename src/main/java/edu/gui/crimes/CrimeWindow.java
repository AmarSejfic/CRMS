package edu.gui.crimes;

import edu.model.Crime;
import edu.model.CrimeType;
import edu.service.CrimeService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class CrimeWindow extends JFrame {

    private static final Logger LOGGER = Logger.getLogger(CrimeWindow.class.getName());

    private final CrimeService service;
    private final String userRole;

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField crimeIdField;
    private JTextField titleField;
    private JComboBox<CrimeType> typeComboBox;
    private JTextField locationField;
    private JTextField dateField;
    private JComboBox<String> statusComboBox;
    private JTextField xCoordField;
    private JTextField yCoordField;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;

    public CrimeWindow(String userRole) {
        this.userRole = userRole;
        service = new CrimeService();

        setTitle("Crime Records");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        applyRolePermissions();
        loadCrimes();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Crime Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        crimeIdField = new JTextField(20);
        titleField = new JTextField(20);
        typeComboBox = new JComboBox<>(CrimeType.values());
        locationField = new JTextField(20);
        dateField = new JTextField(20);
        statusComboBox = new JComboBox<>(new String[]{
                "Reported", "Under Investigation", "Solved", "Unsolved", "Closed"});
        xCoordField = new JTextField(20);
        yCoordField = new JTextField(20);

        addRow(inputPanel, gbc, 0, "Crime ID:", crimeIdField);
        addRow(inputPanel, gbc, 1, "Title:", titleField);
        addRow(inputPanel, gbc, 2, "Type:", typeComboBox);
        addRow(inputPanel, gbc, 3, "Location:", locationField);
        addRow(inputPanel, gbc, 4, "Date:", dateField);
        addRow(inputPanel, gbc, 5, "Status:", statusComboBox);
        addRow(inputPanel, gbc, 6, "X-Coord:", xCoordField);
        addRow(inputPanel, gbc, 7, "Y-Coord:", yCoordField);

        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        addButton = new JButton("Add Crime");
        updateButton = new JButton("Update Selected Crime");
        deleteButton = new JButton("Delete Selected Crime");
        JButton clearButton = new JButton("Clear Fields");
        JButton exitButton = new JButton("Exit");
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);
        inputPanel.add(buttonPanel, gbc);

        add(inputPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Crime ID", "Title", "Type", "Location", "Date", "Status", "X-Coord", "Y-Coord"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        addButton.addActionListener(e -> addCrime());
        updateButton.addActionListener(e -> updateCrime());
        deleteButton.addActionListener(e -> deleteCrime());
        clearButton.addActionListener(e -> clearFields());
        exitButton.addActionListener(e -> dispose());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                displaySelectedCrime();
            }
        });
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void applyRolePermissions() {
        boolean mozeMijenjati = userRole.equalsIgnoreCase("Admin")
                || userRole.equalsIgnoreCase("Detective")
                || userRole.equalsIgnoreCase("Policeman");
        addButton.setEnabled(mozeMijenjati);
        updateButton.setEnabled(mozeMijenjati);
        deleteButton.setEnabled(mozeMijenjati);
    }

    private void loadCrimes() {
        tableModel.setRowCount(0);
        List<Crime> crimes = service.getAllCrimes();
        for (Crime c : crimes) {
            tableModel.addRow(new Object[]{
                    c.getCrimeId(),
                    c.getTitle(),
                    c.getType(),
                    c.getLocation(),
                    c.getDate(),
                    c.getStatus(),
                    c.getXCoordinate(),
                    c.getYCoordinate()
            });
        }
        LOGGER.info(crimes.size() + " crimes loaded into table.");
    }

    private String cell(int row, int col) {
        Object v = tableModel.getValueAt(row, col);
        return v == null ? "" : v.toString();
    }

    private void displaySelectedCrime() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        crimeIdField.setText(cell(row, 0));
        titleField.setText(cell(row, 1));
        String type = cell(row, 2);
        if (!type.isEmpty()) {
            typeComboBox.setSelectedItem(CrimeType.valueOf(type));
        }
        locationField.setText(cell(row, 3));
        dateField.setText(cell(row, 4));
        statusComboBox.setSelectedItem(cell(row, 5));
        xCoordField.setText(cell(row, 6));
        yCoordField.setText(cell(row, 7));
    }

    // Vraca Crime iz forme, ili null ako je unos neispravan (poruka je vec prikazana)
    private Crime buildCrimeFromForm() {
        String crimeId = crimeIdField.getText().trim();
        String title = titleField.getText().trim();

        if (crimeId.isEmpty() || title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Crime ID and Title are required.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        Integer x;
        Integer y;
        try {
            x = xCoordField.getText().trim().isEmpty()
                    ? null
                    : Integer.parseInt(xCoordField.getText().trim());
            y = yCoordField.getText().trim().isEmpty()
                    ? null
                    : Integer.parseInt(yCoordField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Coordinates must be whole numbers (or empty).",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        return new Crime(
                crimeId,
                title,
                (CrimeType) typeComboBox.getSelectedItem(),
                locationField.getText().trim(),
                dateField.getText().trim(),
                statusComboBox.getSelectedItem().toString(),
                x,
                y
        );
    }

    private void addCrime() {
        Crime crime = buildCrimeFromForm();
        if (crime == null) return;

        if (service.getCrimeByAppId(crime.getCrimeId()).isPresent()) {
            JOptionPane.showMessageDialog(this, "A crime with this Crime ID already exists.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        service.addCrime(crime);
        JOptionPane.showMessageDialog(this, "Crime added successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
        clearFields();
        loadCrimes();
    }

    private void updateCrime() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a crime to update.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String oldCrimeId = cell(row, 0);
        Optional<Crime> existing = service.getCrimeByAppId(oldCrimeId);
        if (existing.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selected crime no longer exists.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            loadCrimes();
            return;
        }

        Crime updated = buildCrimeFromForm();
        if (updated == null) return;

        if (!oldCrimeId.equals(updated.getCrimeId())
                && service.getCrimeByAppId(updated.getCrimeId()).isPresent()) {
            JOptionPane.showMessageDialog(this, "Another crime already uses this Crime ID.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (service.updateCrime(existing.get().getId(), updated)) {
            JOptionPane.showMessageDialog(this, "Crime updated successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadCrimes();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update crime.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCrime() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a crime to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String crimeId = cell(row, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete crime: " + crimeId + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (service.deleteCrimeByAppId(crimeId)) {
                JOptionPane.showMessageDialog(this, "Crime deleted successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadCrimes();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete crime.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearFields() {
        crimeIdField.setText("");
        titleField.setText("");
        typeComboBox.setSelectedIndex(0);
        locationField.setText("");
        dateField.setText("");
        statusComboBox.setSelectedIndex(0);
        xCoordField.setText("");
        yCoordField.setText("");
        table.clearSelection();
    }
}
package com.library.gui;

import com.library.dao.PublisherDAO;
import com.library.gui.components.NonEditableTableModel;
import com.library.models.Publisher;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PublisherForm extends JFrame {

    private JTextField txtName, txtPhone;
    private JTextArea txtAddress;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private JTable publisherTable;
    private DefaultTableModel tableModel;
    private final PublisherDAO publisherDAO = new PublisherDAO();
    private int selectedPublisherId = -1;

    private static final Color MAIN_BG = new Color(248, 248, 248);
    private static final Color CARD_BG = new Color(173, 216, 230);
    private static final Color ACCENT_BLUE_BUTTON = new Color(0, 123, 255);
    private static final Color DELETE_RED_BUTTON = new Color(220, 53, 69);
    private static final Color CLEAR_GRAY_BUTTON = new Color(108, 117, 125);
    private static final Color DARK_TEXT = Color.BLACK;
    private static final Color INPUT_FILL_COLOR = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(150, 190, 210);

    public PublisherForm() {
        setTitle("Publisher Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 550);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(MAIN_BG);

        add(createInputPanel(), BorderLayout.WEST);
        add(createTablePanel(), BorderLayout.CENTER);

        addActionListeners();
        loadPublishersToTable();

        setVisible(true);
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(DARK_TEXT.brighter()),
                "Manage Publishers",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 16),
                DARK_TEXT
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        txtName = new JTextField(15);
        txtAddress = new JTextArea(3, 15);
        txtAddress.setLineWrap(true);
        txtPhone = new JTextField(15);
        JScrollPane addressScroll = new JScrollPane(txtAddress);

        for (JTextField tf : new JTextField[]{txtName, txtPhone}) {
            tf.setForeground(DARK_TEXT);
            tf.setBackground(INPUT_FILL_COLOR);
            tf.setCaretColor(DARK_TEXT);
            tf.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
            tf.setPreferredSize(new Dimension(250, 30));
        }
        txtAddress.setForeground(DARK_TEXT);
        txtAddress.setBackground(INPUT_FILL_COLOR);
        txtAddress.setCaretColor(DARK_TEXT);
        addressScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        addressScroll.setPreferredSize(new Dimension(250, 60));

        int y = 0;
        y = addInputRow(panel, gbc, "Name:", txtName, y);
        y = addInputRow(panel, gbc, "Address:", addressScroll, y);
        y = addInputRow(panel, gbc, "Phone:", txtPhone, y);

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(Box.createVerticalStrut(20), gbc); y++;

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(CARD_BG);

        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");

        styleButton(btnAdd, ACCENT_BLUE_BUTTON);
        styleButton(btnUpdate, ACCENT_BLUE_BUTTON);
        styleButton(btnDelete, DELETE_RED_BUTTON);
        styleButton(btnClear, CLEAR_GRAY_BUTTON);

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(buttonPanel, gbc);
        panel.setPreferredSize(new Dimension(450, 480));

        return panel;
    }

    private int addInputRow(JPanel panel, GridBagConstraints gbc, String labelText, JComponent comp, int y) {
        JLabel label = new JLabel(labelText);
        label.setForeground(DARK_TEXT);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 1; panel.add(label, gbc);
        gbc.gridx = 1; gbc.gridy = y; gbc.gridwidth = 1; panel.add(comp, gbc);
        return y + 1;
    }

    private JPanel createTablePanel() {
        String[] columnNames = {"ID", "Name", "Address", "Phone"};
        tableModel = new NonEditableTableModel(columnNames, 0);
        publisherTable = new JTable(tableModel);
        publisherTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        publisherTable.setBackground(Color.WHITE);
        publisherTable.setForeground(DARK_TEXT);
        publisherTable.setGridColor(BORDER_COLOR);
        publisherTable.getTableHeader().setBackground(MAIN_BG);
        publisherTable.getTableHeader().setForeground(DARK_TEXT);

        publisherTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        publisherTable.getColumnModel().getColumn(0).setMaxWidth(40);

        publisherTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = publisherTable.getSelectedRow();
            if (selectedRow != -1 && !e.getValueIsAdjusting()) {
                selectedPublisherId = (int) tableModel.getValueAt(selectedRow, 0);
                txtName.setText((String) tableModel.getValueAt(selectedRow, 1));
                txtAddress.setText((String) tableModel.getValueAt(selectedRow, 2));
                txtPhone.setText((String) tableModel.getValueAt(selectedRow, 3));
            }
        });

        JPanel panel = new JPanel(new BorderLayout());
        JScrollPane scrollPane = new JScrollPane(publisherTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadPublishersToTable() {
        tableModel.setRowCount(0);
        List<Publisher> publishers = publisherDAO.getAllPublishers();
        for (Publisher pub : publishers) {
            tableModel.addRow(new Object[]{
                    pub.getPublisherId(),
                    pub.getName(),
                    pub.getAddress(),
                    pub.getPhoneNumber()
            });
        }
    }

    private void addActionListeners() {
        btnAdd.addActionListener(e -> {
            String name = txtName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Publisher Name is required.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Publisher newPub = new Publisher(name, txtAddress.getText().trim(), txtPhone.getText().trim());
            if (publisherDAO.addPublisher(newPub)) {
                JOptionPane.showMessageDialog(this, "Publisher Added Successfully!");
                loadPublishersToTable();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add publisher. (Name might be duplicate)", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            if (selectedPublisherId == -1) {
                JOptionPane.showMessageDialog(this, "Select a publisher to update.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String name = txtName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Publisher Name is required.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Publisher updatedPub = new Publisher(selectedPublisherId, name, txtAddress.getText().trim(), txtPhone.getText().trim());
            if (publisherDAO.updatePublisher(updatedPub)) {
                JOptionPane.showMessageDialog(this, "Publisher Updated Successfully!");
                loadPublishersToTable();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update publisher.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            if (selectedPublisherId == -1) {
                JOptionPane.showMessageDialog(this, "Select a publisher to delete.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this publisher?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (publisherDAO.deletePublisher(selectedPublisherId)) {
                    JOptionPane.showMessageDialog(this, "Publisher Deleted Successfully!");
                    loadPublishersToTable();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete publisher. (There might be books associated with this publisher)", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnClear.addActionListener(e -> clearFields());
    }

    private void clearFields() {
        txtName.setText("");
        txtAddress.setText("");
        txtPhone.setText("");
        selectedPublisherId = -1;
        publisherTable.clearSelection();
    }
}

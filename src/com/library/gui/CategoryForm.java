package com.library.gui;

import com.library.dao.CategoryDAO;
import com.library.gui.components.NonEditableTableModel;
import com.library.models.Category;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CategoryForm extends JFrame {

    private JTextField txtCategoryName;
    private JComboBox<String> cmbStatus;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private JTable categoryTable;
    private DefaultTableModel tableModel;
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private int selectedCategoryId = -1;

    private static final Color MAIN_BG = new Color(248, 248, 248);
    private static final Color CARD_BG = new Color(173, 216, 230);
    private static final Color ACCENT_BLUE_BUTTON = new Color(0, 123, 255);
    private static final Color DELETE_RED_BUTTON = new Color(220, 53, 69);
    private static final Color CLEAR_GRAY_BUTTON = new Color(108, 117, 125);
    private static final Color DARK_TEXT = Color.BLACK;
    private static final Color INPUT_FILL_COLOR = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(150, 190, 210);

    public CategoryForm() {
        setTitle("Category Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 550);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(MAIN_BG);

        add(createInputPanel(), BorderLayout.WEST);
        add(createTablePanel(), BorderLayout.CENTER);

        addActionListeners();
        loadCategoriesToTable();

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
                "Manage Categories",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 16),
                DARK_TEXT
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        txtCategoryName = new JTextField(15);
        cmbStatus = new JComboBox<>(new String[]{"Active", "Inactive"});

        txtCategoryName.setForeground(DARK_TEXT);
        txtCategoryName.setBackground(INPUT_FILL_COLOR);
        txtCategoryName.setCaretColor(DARK_TEXT);
        txtCategoryName.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        txtCategoryName.setPreferredSize(new Dimension(250, 30));

        cmbStatus.setForeground(DARK_TEXT);
        cmbStatus.setBackground(INPUT_FILL_COLOR);
        cmbStatus.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        cmbStatus.setPreferredSize(new Dimension(150, 30));

        int y = 0;

        JLabel nameLabel = new JLabel("Category Name:");
        nameLabel.setForeground(DARK_TEXT);
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 1; panel.add(nameLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y; gbc.gridwidth = 1; panel.add(txtCategoryName, gbc); y++;

        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setForeground(DARK_TEXT);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 1; panel.add(statusLabel, gbc);
        gbc.gridx = 1; gbc.gridy = y; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE;
        panel.add(cmbStatus, gbc); y++;

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(Box.createVerticalStrut(50), gbc); y++;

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

    private JPanel createTablePanel() {
        String[] columnNames = {"ID", "Category", "Status"};
        tableModel = new NonEditableTableModel(columnNames, 0);
        categoryTable = new JTable(tableModel);
        categoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        categoryTable.setBackground(Color.WHITE);
        categoryTable.setForeground(DARK_TEXT);
        categoryTable.setGridColor(BORDER_COLOR);
        categoryTable.getTableHeader().setBackground(MAIN_BG);
        categoryTable.getTableHeader().setForeground(DARK_TEXT);

        categoryTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        categoryTable.getColumnModel().getColumn(0).setMaxWidth(40);

        categoryTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = categoryTable.getSelectedRow();
            if (selectedRow != -1 && !e.getValueIsAdjusting()) {
                selectedCategoryId = (int) tableModel.getValueAt(selectedRow, 0);
                txtCategoryName.setText((String) tableModel.getValueAt(selectedRow, 1));
                cmbStatus.setSelectedItem((String) tableModel.getValueAt(selectedRow, 2));
            }
        });

        JPanel panel = new JPanel(new BorderLayout());
        JScrollPane scrollPane = new JScrollPane(categoryTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadCategoriesToTable() {
        tableModel.setRowCount(0);
        List<Category> categories = categoryDAO.getAllCategories();
        for (Category cat : categories) {
            tableModel.addRow(new Object[]{cat.getCategoryId(), cat.getCategoryName(), cat.getStatus()});
        }
    }

    private void addActionListeners() {
        btnAdd.addActionListener(e -> {
            String name = txtCategoryName.getText().trim();
            String status = (String) cmbStatus.getSelectedItem();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Category Name cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Category newCat = new Category(name, status);
            if (categoryDAO.addCategory(newCat)) {
                JOptionPane.showMessageDialog(this, "Category Added Successfully!");
                loadCategoriesToTable();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add category. Maybe name already exists?", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            if (selectedCategoryId == -1) {
                JOptionPane.showMessageDialog(this, "Please select a category to update.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String name = txtCategoryName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Category Name cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String status = (String) cmbStatus.getSelectedItem();
            Category updatedCat = new Category(selectedCategoryId, name, status);
            if (categoryDAO.updateCategory(updatedCat)) {
                JOptionPane.showMessageDialog(this, "Category Updated Successfully!");
                loadCategoriesToTable();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update category.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            if (selectedCategoryId == -1) {
                JOptionPane.showMessageDialog(this, "Please select a category to delete.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this category?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (categoryDAO.deleteCategory(selectedCategoryId)) {
                    JOptionPane.showMessageDialog(this, "Category Deleted Successfully!");
                    loadCategoriesToTable();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete category. (It might be linked to existing books)", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnClear.addActionListener(e -> clearFields());
    }

    private void clearFields() {
        txtCategoryName.setText("");
        cmbStatus.setSelectedIndex(0);
        selectedCategoryId = -1;
        categoryTable.clearSelection();
    }
}

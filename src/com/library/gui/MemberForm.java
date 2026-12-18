package com.library.gui;

import com.library.dao.MemberDAO;
import com.library.gui.components.NonEditableTableModel;
import com.library.models.Member;
import com.library.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MemberForm extends JFrame {

    private JTextField txtName, txtPhone, txtEmail;
    private JTextArea txtAddress;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private JTable memberTable;
    private DefaultTableModel tableModel;
    private final MemberDAO memberDAO = new MemberDAO();
    private int selectedMemberId = -1;

    private static final Color LIGHT_BLUE_BACKGROUND = new Color(173, 216, 230);
    private static final Color TEXT_COLOR = Color.BLACK;
    private static final Color ACCENT_BLUE = new Color(0, 123, 255);
    private static final Color INPUT_BG = new Color(255, 255, 255);

    public MemberForm() {
        setTitle("Member Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 550);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(LIGHT_BLUE_BACKGROUND);

        add(createInputPanel(), BorderLayout.WEST);
        add(createTablePanel(), BorderLayout.CENTER);

        addActionListeners();
        loadMembersToTable();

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
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TEXT_COLOR),
                "Manage Members",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 16),
                TEXT_COLOR
        ));
        panel.setBackground(LIGHT_BLUE_BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        txtName = new JTextField(15);
        txtAddress = new JTextArea(3, 15);
        txtAddress.setLineWrap(true);
        txtPhone = new JTextField(15);
        txtEmail = new JTextField(15);
        JScrollPane addressScroll = new JScrollPane(txtAddress);

        for (JTextField tf : new JTextField[]{txtName, txtPhone, txtEmail}) {
            tf.setForeground(Color.BLACK);
            tf.setBackground(INPUT_BG);
            tf.setCaretColor(Color.BLACK);
        }
        txtAddress.setForeground(Color.BLACK);
        txtAddress.setBackground(INPUT_BG);
        txtAddress.setCaretColor(Color.BLACK);
        addressScroll.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        int y = 0;
        y = addInputRow(panel, gbc, "Name:", txtName, y);
        y = addInputRow(panel, gbc, "Address:", addressScroll, y);
        y = addInputRow(panel, gbc, "Phone:", txtPhone, y);
        y = addInputRow(panel, gbc, "Email:", txtEmail, y);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(LIGHT_BLUE_BACKGROUND);

        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");

        styleButton(btnAdd, ACCENT_BLUE);
        styleButton(btnUpdate, ACCENT_BLUE);
        styleButton(btnDelete, Color.RED);
        styleButton(btnClear, Color.GRAY);

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(buttonPanel, gbc);

        panel.setPreferredSize(new Dimension(450, 480));
        return panel;
    }

    private int addInputRow(JPanel panel, GridBagConstraints gbc, String labelText, JComponent comp, int y) {
        JLabel label = new JLabel(labelText);
        label.setForeground(TEXT_COLOR);
        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.gridwidth = 1;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.gridy = y;
        gbc.gridwidth = 1;
        comp.setPreferredSize(new Dimension(250, 30));
        panel.add(comp, gbc);
        return y + 1;
    }

    private JPanel createTablePanel() {
        String[] columnNames = {"ID", "Name", "Address", "Phone", "Email"};
        tableModel = new NonEditableTableModel(columnNames, 0);
        memberTable = new JTable(tableModel);
        memberTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        memberTable.setBackground(Color.WHITE);
        memberTable.setForeground(Color.BLACK);
        memberTable.setGridColor(Color.LIGHT_GRAY);
        memberTable.setSelectionBackground(new Color(173, 216, 230));
        memberTable.setSelectionForeground(Color.BLACK);

        memberTable.getTableHeader().setBackground(new Color(200, 230, 250));
        memberTable.getTableHeader().setForeground(Color.BLACK);
        memberTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        memberTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        memberTable.getColumnModel().getColumn(0).setMaxWidth(40);

        memberTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = memberTable.getSelectedRow();
            if (selectedRow != -1 && !e.getValueIsAdjusting()) {
                selectedMemberId = (int) tableModel.getValueAt(selectedRow, 0);
                txtName.setText((String) tableModel.getValueAt(selectedRow, 1));
                txtAddress.setText((String) tableModel.getValueAt(selectedRow, 2));
                txtPhone.setText((String) tableModel.getValueAt(selectedRow, 3));
                txtEmail.setText((String) tableModel.getValueAt(selectedRow, 4));
            }
        });

        JPanel panel = new JPanel(new BorderLayout());
        JScrollPane scrollPane = new JScrollPane(memberTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadMembersToTable() {
        tableModel.setRowCount(0);
        List<Member> members = memberDAO.getAllMembers();
        for (Member member : members) {
            tableModel.addRow(new Object[]{
                    member.getMemberId(),
                    member.getName(),
                    member.getAddress(),
                    member.getPhoneNumber(),
                    member.getEmail()
            });
        }
    }

    private boolean validateMemberInputs() {
        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!ValidationUtil.isValidEmail(txtEmail.getText())) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void addActionListeners() {
        btnAdd.addActionListener(e -> {
            if (!validateMemberInputs()) {
                return;
            }
            Member newMember = new Member(
                    txtName.getText().trim(),
                    txtAddress.getText().trim(),
                    txtPhone.getText().trim(),
                    txtEmail.getText().trim()
            );
            if (memberDAO.addMember(newMember)) {
                JOptionPane.showMessageDialog(this, "Member Added Successfully!");
                loadMembersToTable();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add member.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            if (selectedMemberId == -1) {
                JOptionPane.showMessageDialog(this, "Select a member to update.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!validateMemberInputs()) {
                return;
            }
            Member updatedMember = new Member(
                    selectedMemberId,
                    txtName.getText().trim(),
                    txtAddress.getText().trim(),
                    txtPhone.getText().trim(),
                    txtEmail.getText().trim()
            );
            if (memberDAO.updateMember(updatedMember)) {
                JOptionPane.showMessageDialog(this, "Member Updated Successfully!");
                loadMembersToTable();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update member.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            if (selectedMemberId == -1) {
                JOptionPane.showMessageDialog(this, "Select a member to delete.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (memberDAO.hasActiveBorrowings(selectedMemberId)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Cannot delete member: they still have unreturned borrowed book(s).",
                        "Deletion Blocked",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this member?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (memberDAO.deleteMember(selectedMemberId)) {
                    JOptionPane.showMessageDialog(this, "Member Deleted Successfully!");
                    loadMembersToTable();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete member.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnClear.addActionListener(e -> clearFields());
    }

    private void clearFields() {
        txtName.setText("");
        txtAddress.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        selectedMemberId = -1;
        memberTable.clearSelection();
    }
}

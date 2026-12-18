package com.library.gui;

import com.library.dao.BorrowingDAO;
import com.library.dao.MemberDAO;
import com.library.gui.components.NonEditableTableModel;
import com.library.models.Member;
import com.library.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class ReturnBookForm extends JFrame {

    private final MemberDAO memberDAO = new MemberDAO();
    private final BorrowingDAO borrowingDAO = new BorrowingDAO();

    private JTextField txtMemberId, txtMemberName, txtReturnDate, txtDaysElapsed, txtFine;
    private JButton btnReturn, btnClear;
    private JTable borrowedTable;
    private DefaultTableModel tableModel;

    private static final double FINE_PER_DAY = 5.00;
    private static final Color ACCENT_BLUE = new Color(0, 123, 255);

    private final List<Object[]> currentLoanData = new ArrayList<>();
    private int selectedBorrowId = -1;
    private int selectedBookId = -1;

    public ReturnBookForm() {
        setTitle("Return Book");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(173, 216, 230));

        add(createInputPanel(), BorderLayout.WEST);
        add(createTablePanel(), BorderLayout.CENTER);

        setInitialDate();
        addActionListeners();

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
        panel.setBackground(new Color(173, 216, 230));
        panel.setBorder(BorderFactory.createTitledBorder("Return Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMemberId = new JTextField(15);
        txtMemberName = new JTextField(15);
        txtMemberName.setEditable(false);
        txtReturnDate = new JTextField(15);
        txtReturnDate.setEditable(false);
        txtDaysElapsed = new JTextField(15);
        txtDaysElapsed.setEditable(false);
        txtFine = new JTextField(15);
        txtFine.setEditable(false);

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Member ID:"), gbc);
        gbc.gridx = 1; panel.add(txtMemberId, gbc); y++;

        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Member Name:"), gbc);
        gbc.gridx = 1; panel.add(txtMemberName, gbc); y++;

        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Return Date:"), gbc);
        gbc.gridx = 1; panel.add(txtReturnDate, gbc); y++;

        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Days Overdue:"), gbc);
        gbc.gridx = 1; panel.add(txtDaysElapsed, gbc); y++;

        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Total Fine ($):"), gbc);
        gbc.gridx = 1; panel.add(txtFine, gbc); y++;

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(new Color(173, 216, 230));
        btnReturn = new JButton("Return Book");
        btnClear = new JButton("Clear");

        styleButton(btnReturn, ACCENT_BLUE);
        styleButton(btnClear, Color.GRAY);

        buttonPanel.add(btnReturn);
        buttonPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel createTablePanel() {
        String[] columnNames = {"Borrow ID", "Book Name", "Borrow Date", "Due Date", "Overdue Days"};
        tableModel = new NonEditableTableModel(columnNames, 0);
        borrowedTable = new JTable(tableModel);
        borrowedTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        borrowedTable.getColumnModel().getColumn(0).setPreferredWidth(0);
        borrowedTable.getColumnModel().getColumn(0).setMinWidth(0);
        borrowedTable.getColumnModel().getColumn(0).setMaxWidth(0);

        borrowedTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = borrowedTable.getSelectedRow();
            if (selectedRow != -1 && !e.getValueIsAdjusting()) {
                handleRowSelection(selectedRow);
            }
        });

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(borrowedTable), BorderLayout.CENTER);
        return panel;
    }

    private void setInitialDate() {
        txtReturnDate.setText(LocalDate.now().toString());
    }

    private void lookupMemberAndBooks(boolean showEmptyNotice) {
        clearLoanSelection();
        txtMemberName.setText("");

        String memberIdText = txtMemberId.getText().trim();
        if (memberIdText.isEmpty()) {
            return;
        }

        Integer memberId = ValidationUtil.parsePositiveInt(memberIdText);
        if (memberId == null) {
            JOptionPane.showMessageDialog(this, "Invalid Member ID format.", "Error", JOptionPane.ERROR_MESSAGE);
            txtMemberId.requestFocus();
            return;
        }

        Member member = memberDAO.getMemberById(memberId);
        if (member != null) {
            txtMemberName.setText(member.getName());
            loadBorrowedBooks(memberId, showEmptyNotice);
        } else {
            JOptionPane.showMessageDialog(this, "Member ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadBorrowedBooks(int memberId, boolean showEmptyNotice) {
        List<Object[]> borrowedList = borrowingDAO.getBorrowedBooksByMemberId(memberId);
        currentLoanData.addAll(borrowedList);

        for (Object[] loan : borrowedList) {
            LocalDate dueDate = (LocalDate) loan[3];
            long daysOverdue = calculateDaysOverdue(dueDate);

            tableModel.addRow(new Object[]{
                    loan[0],
                    loan[1],
                    loan[2].toString(),
                    loan[3].toString(),
                    daysOverdue > 0 ? daysOverdue : 0L
            });
        }

        if (showEmptyNotice && borrowedList.isEmpty() && !txtMemberName.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "This member has no books currently checked out.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleRowSelection(int selectedRow) {
        selectedBorrowId = (int) tableModel.getValueAt(selectedRow, 0);
        Object[] loanData = currentLoanData.get(selectedRow);
        selectedBookId = (int) loanData[4];

        long daysOverdue = ((Number) tableModel.getValueAt(selectedRow, 4)).longValue();
        double fine = calculateFine(daysOverdue);

        txtDaysElapsed.setText(String.valueOf(daysOverdue));
        txtFine.setText(String.format("%.2f", fine));
    }

    public static long calculateDaysOverdue(LocalDate dueDate) {
        LocalDate today = LocalDate.now();
        if (today.isAfter(dueDate)) {
            return ChronoUnit.DAYS.between(dueDate, today);
        }
        return 0;
    }

    public static double calculateFine(long daysOverdue) {
        return Math.max(0L, daysOverdue) * FINE_PER_DAY;
    }

    private void addActionListeners() {
        txtMemberId.addActionListener(e -> lookupMemberAndBooks(true));
        txtMemberId.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                if (e.isTemporary() || e.getOppositeComponent() == btnClear) {
                    return;
                }
                if (!txtMemberId.getText().trim().isEmpty()) {
                    lookupMemberAndBooks(true);
                }
            }
        });

        btnReturn.addActionListener(this::handleReturnBook);
        btnClear.addActionListener(e -> clearFields());
    }

    private void handleReturnBook(ActionEvent e) {
        if (selectedBorrowId == -1 || selectedBookId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book from the borrowed list to return.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Confirm return? Total Fine: $" + txtFine.getText(),
                "Confirm Return",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (borrowingDAO.returnBookTransaction(selectedBorrowId, selectedBookId)) {
                JOptionPane.showMessageDialog(this, "Book Returned Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                lookupMemberAndBooks(false);
            } else {
                JOptionPane.showMessageDialog(this, "Return failed. Check transaction logs for details.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearLoanSelection() {
        txtDaysElapsed.setText("");
        txtFine.setText("");
        selectedBorrowId = -1;
        selectedBookId = -1;
        tableModel.setRowCount(0);
        currentLoanData.clear();
        borrowedTable.clearSelection();
        setInitialDate();
    }

    private void clearFields() {
        txtMemberId.setText("");
        txtMemberName.setText("");
        clearLoanSelection();
    }
}

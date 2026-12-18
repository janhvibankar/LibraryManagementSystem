package com.library.gui;

import com.library.dao.BookDAO;
import com.library.dao.BorrowingDAO;
import com.library.dao.MemberDAO;
import com.library.gui.components.ComboItem;
import com.library.gui.components.NonEditableTableModel;
import com.library.models.Borrowing;
import com.library.models.Member;
import com.library.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class IssueBookForm extends JFrame {

    private final MemberDAO memberDAO = new MemberDAO();
    private final BookDAO bookDAO = new BookDAO();
    private final BorrowingDAO borrowingDAO = new BorrowingDAO();

    private JTextField txtMemberId, txtMemberName, txtIssueDate, txtDueDate;
    private JComboBox<ComboItem> cmbBook;
    private JButton btnIssue, btnClear;
    private JTable issuesTable;
    private DefaultTableModel tableModel;

    private static final Color ACCENT_BLUE = new Color(0, 123, 255);

    public IssueBookForm() {
        setTitle("Issue Book");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(173, 216, 230));

        JPanel inputPanel = createInputPanel();
        JPanel tablePanel = createTablePanel();

        loadBookData();
        loadIssuesTable();

        add(inputPanel, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        setInitialDates();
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
        panel.setBorder(BorderFactory.createTitledBorder("Issue Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMemberId = new JTextField(15);
        txtMemberName = new JTextField(15);
        txtMemberName.setEditable(false);
        cmbBook = new JComboBox<>();
        txtIssueDate = new JTextField(15);
        txtDueDate = new JTextField(15);

        int y = 0;

        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Member ID:"), gbc);
        gbc.gridx = 1; panel.add(txtMemberId, gbc); y++;

        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Member Name:"), gbc);
        gbc.gridx = 1; panel.add(txtMemberName, gbc); y++;

        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Book:"), gbc);
        gbc.gridx = 1; panel.add(cmbBook, gbc); y++;

        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Issue Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; panel.add(txtIssueDate, gbc); y++;

        gbc.gridx = 0; gbc.gridy = y; panel.add(new JLabel("Due Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; panel.add(txtDueDate, gbc); y++;

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(new Color(173, 216, 230));
        btnIssue = new JButton("Issue Book");
        btnClear = new JButton("Clear");

        styleButton(btnIssue, ACCENT_BLUE);
        styleButton(btnClear, Color.GRAY);

        buttonPanel.add(btnIssue);
        buttonPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel createTablePanel() {
        String[] columnNames = {"ID", "Member ID", "Book Name", "Issue Date", "Due Date"};
        tableModel = new NonEditableTableModel(columnNames, 0);
        issuesTable = new JTable(tableModel);
        issuesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(issuesTable), BorderLayout.CENTER);
        return panel;
    }

    private void loadBookData() {
        cmbBook.removeAllItems();

        List<Object[]> allBooks = bookDAO.getAllBooksWithNames();
        for (Object[] row : allBooks) {
            int bookId = (int) row[0];
            String bookName = (String) row[1];
            int availableCopies = (int) row[10];

            if (availableCopies > 0) {
                String displayString = bookName + " (Available: " + availableCopies + ")";
                cmbBook.addItem(new ComboItem(bookId, displayString));
            }
        }
    }

    private void loadIssuesTable() {
        tableModel.setRowCount(0);
        List<Object[]> issues = borrowingDAO.getAllIssuedBooks();

        for (Object[] issue : issues) {
            tableModel.addRow(new Object[]{
                    issue[0],
                    issue[1],
                    issue[3],
                    issue[4],
                    issue[5]
            });
        }
    }

    private void setInitialDates() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusWeeks(2);

        txtIssueDate.setText(today.format(formatter));
        txtDueDate.setText(dueDate.format(formatter));
    }

    private void addActionListeners() {
        txtMemberId.addActionListener(e -> lookupMember());
        txtMemberId.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                if (e.isTemporary() || e.getOppositeComponent() == btnClear) {
                    return;
                }
                if (!txtMemberId.getText().trim().isEmpty() && txtMemberName.getText().isEmpty()) {
                    lookupMember();
                }
            }
        });

        btnIssue.addActionListener(this::handleIssueBook);
        btnClear.addActionListener(e -> clearFields());
    }

    private boolean lookupMember() {
        txtMemberName.setText("");
        Integer memberId = ValidationUtil.parsePositiveInt(txtMemberId.getText());
        if (memberId == null) {
            JOptionPane.showMessageDialog(this, "Invalid Member ID format.", "Error", JOptionPane.ERROR_MESSAGE);
            txtMemberId.requestFocus();
            return false;
        }

        Member member = memberDAO.getMemberById(memberId);
        if (member != null) {
            txtMemberName.setText(member.getName());
            return true;
        }

        JOptionPane.showMessageDialog(this, "Member ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
        txtMemberId.requestFocus();
        return false;
    }

    private void handleIssueBook(ActionEvent e) {
        if (txtMemberName.getText().trim().isEmpty() && !lookupMember()) {
            return;
        }

        Integer memberId = ValidationUtil.parsePositiveInt(txtMemberId.getText());
        ComboItem selectedBook = (ComboItem) cmbBook.getSelectedItem();

        if (memberId == null || selectedBook == null) {
            JOptionPane.showMessageDialog(this, "Please select an available Book and valid Member.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate issueDate = ValidationUtil.parseIsoDate(txtIssueDate.getText());
        LocalDate dueDate = ValidationUtil.parseIsoDate(txtDueDate.getText());
        if (issueDate == null || dueDate == null) {
            JOptionPane.showMessageDialog(this, "Dates must be in valid YYYY-MM-DD format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (dueDate.isBefore(issueDate)) {
            JOptionPane.showMessageDialog(this, "Due Date cannot be earlier than Issue Date.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Borrowing newLoan = new Borrowing(selectedBook.getId(), memberId, issueDate, dueDate);

        if (borrowingDAO.issueBook(newLoan)) {
            JOptionPane.showMessageDialog(this, "Book Issued Successfully! (Transaction Complete)", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadBookData();
            loadIssuesTable();
        } else {
            JOptionPane.showMessageDialog(this, "Issue Failed! The book may no longer have available copies.", "Error", JOptionPane.ERROR_MESSAGE);
            loadBookData();
        }
    }

    private void clearFields() {
        txtMemberId.setText("");
        txtMemberName.setText("");
        if (cmbBook.getItemCount() > 0) {
            cmbBook.setSelectedIndex(0);
        } else {
            cmbBook.setSelectedIndex(-1);
        }
        setInitialDates();
    }
}

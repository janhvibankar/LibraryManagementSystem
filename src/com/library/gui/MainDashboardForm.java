package com.library.gui;

import com.library.dao.DashboardDAO;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainDashboardForm extends JFrame {

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    private JLabel lblTotalBooksValue;
    private JLabel lblTotalMembersValue;
    private JLabel lblTotalIssuedValue;
    private JLabel activityLabel;

    private static final Color NAVY_BLUE = new Color(23, 78, 120);
    private static final Color LIGHT_BLUE = new Color(236, 222, 222);
    private static final Color PRIMARY_TEXT = Color.WHITE;

    public MainDashboardForm() {
        setTitle("Library Management System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem refreshItem = new JMenuItem("Refresh Dashboard");
        refreshItem.addActionListener(e -> refreshDashboard());
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(this::handleLogout);
        fileMenu.add(refreshItem);
        fileMenu.addSeparator();
        fileMenu.add(logoutItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dashboard", createDashboardContent());
        tabbedPane.addTab("Master Data Management", createMasterDataPanel());
        tabbedPane.addTab("Borrowing & Returns", createTransactionPanel());
        add(tabbedPane, BorderLayout.CENTER);

        // Keep metrics up to date when returning from child forms
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                refreshDashboard();
            }
        });

        refreshDashboard();
        setVisible(true);
    }

    private JPanel createDashboardContent() {
        JPanel dashboardPanel = new JPanel();
        dashboardPanel.setLayout(new BoxLayout(dashboardPanel, BoxLayout.Y_AXIS));
        dashboardPanel.setBackground(NAVY_BLUE);
        dashboardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topMetricsPanel = new JPanel(new GridLayout(1, 3, 20, 20));
        topMetricsPanel.setBackground(NAVY_BLUE);

        lblTotalBooksValue = new JLabel("0", SwingConstants.LEFT);
        lblTotalMembersValue = new JLabel("0", SwingConstants.LEFT);
        lblTotalIssuedValue = new JLabel("0", SwingConstants.LEFT);

        topMetricsPanel.add(createMetricCard("Total Books", lblTotalBooksValue));
        topMetricsPanel.add(createMetricCard("Registered Members", lblTotalMembersValue));
        topMetricsPanel.add(createMetricCard("Books Issued", lblTotalIssuedValue));

        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        bottomPanel.setBackground(NAVY_BLUE);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        bottomPanel.add(createQuickActionsPanel());
        bottomPanel.add(createActivityFeedPanel());

        dashboardPanel.add(topMetricsPanel);
        dashboardPanel.add(bottomPanel);

        return dashboardPanel;
    }

    private JPanel createMetricCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(LIGHT_BLUE);
        card.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(Color.BLACK);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(Color.BLACK);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createQuickActionsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.WHITE),
                "Quick Actions", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 16), PRIMARY_TEXT
        ));
        panel.setBackground(NAVY_BLUE);

        JButton btnIssue = new JButton("Issue New Book");
        JButton btnReturn = new JButton("Return Book");
        JButton btnRefresh = new JButton("Refresh Stats");

        Dimension btnSize = new Dimension(180, 40);
        for (JButton btn : new JButton[]{btnIssue, btnReturn, btnRefresh}) {
            btn.setPreferredSize(btnSize);
            btn.setBackground(LIGHT_BLUE);
            btn.setForeground(Color.BLACK);
            btn.setFocusPainted(false);
        }

        btnIssue.addActionListener(e -> new IssueBookForm().setVisible(true));
        btnReturn.addActionListener(e -> new ReturnBookForm().setVisible(true));
        btnRefresh.addActionListener(e -> refreshDashboard());

        panel.add(btnIssue);
        panel.add(btnReturn);
        panel.add(btnRefresh);

        return panel;
    }

    private JPanel createActivityFeedPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.WHITE),
                "Today's Activity", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 16), PRIMARY_TEXT
        ));
        panel.setBackground(NAVY_BLUE);

        activityLabel = new JLabel();
        activityLabel.setForeground(Color.WHITE);
        activityLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        activityLabel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        panel.add(activityLabel, BorderLayout.NORTH);
        return panel;
    }

    public final void refreshDashboard() {
        int totalBooks = dashboardDAO.getTotalBooks();
        int availableBooks = dashboardDAO.getAvailableBooks();
        int totalMembers = dashboardDAO.getTotalMembers();
        int totalIssued = dashboardDAO.getTotalIssuedBooks();
        int issuedToday = dashboardDAO.getBooksIssuedToday();
        int returnedToday = dashboardDAO.getBooksReturnedToday();
        int overdueBooks = dashboardDAO.getOverdueBooksCount();

        lblTotalBooksValue.setText(String.valueOf(totalBooks));
        lblTotalMembersValue.setText(String.valueOf(totalMembers));
        lblTotalIssuedValue.setText(String.valueOf(totalIssued));

        activityLabel.setText("<html><ul>"
                + "<li>Books Issued Today: " + issuedToday + "</li>"
                + "<li>Books Returned Today: " + returnedToday + "</li>"
                + "<li>Currently Overdue Loans: " + overdueBooks + "</li>"
                + "<li>Available Copies in Stock: " + availableBooks + "</li>"
                + "</ul></html>");
    }

    private JPanel createMasterDataPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 30));
        panel.setBackground(NAVY_BLUE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.WHITE),
                "Manage Library Entities", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 16), Color.WHITE
        ));

        JButton btnCategory = new JButton("Category Management");
        JButton btnAuthor = new JButton("Author Management");
        JButton btnPublisher = new JButton("Publisher Management");
        JButton btnMember = new JButton("Member Management");
        JButton btnBook = new JButton("Book Management");

        Dimension size = new Dimension(220, 50);
        JButton[] buttons = {btnCategory, btnAuthor, btnPublisher, btnMember, btnBook};
        for (JButton btn : buttons) {
            btn.setPreferredSize(size);
            btn.setBackground(LIGHT_BLUE);
            btn.setForeground(Color.BLACK);
            panel.add(btn);
        }

        btnCategory.addActionListener(e -> new CategoryForm().setVisible(true));
        btnAuthor.addActionListener(e -> new AuthorForm().setVisible(true));
        btnPublisher.addActionListener(e -> new PublisherForm().setVisible(true));
        btnMember.addActionListener(e -> new MemberForm().setVisible(true));
        btnBook.addActionListener(e -> new BookForm().setVisible(true));

        return panel;
    }

    private JPanel createTransactionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 30));
        panel.setBackground(NAVY_BLUE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.WHITE),
                "Library Transactions", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 16), Color.WHITE
        ));

        JButton btnIssue = new JButton("Issue Book");
        JButton btnReturn = new JButton("Return Book");

        Dimension size = new Dimension(220, 50);
        btnIssue.setPreferredSize(size);
        btnReturn.setPreferredSize(size);

        btnIssue.setBackground(LIGHT_BLUE);
        btnReturn.setBackground(LIGHT_BLUE);
        btnIssue.setForeground(Color.BLACK);
        btnReturn.setForeground(Color.BLACK);

        btnIssue.addActionListener(e -> new IssueBookForm().setVisible(true));
        btnReturn.addActionListener(e -> new ReturnBookForm().setVisible(true));

        panel.add(btnIssue);
        panel.add(btnReturn);

        return panel;
    }

    private void handleLogout(ActionEvent e) {
        int response = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log out?", "Confirm Logout",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (response == JOptionPane.YES_OPTION) {
            dispose();
            new LoginForm();
        }
    }
}

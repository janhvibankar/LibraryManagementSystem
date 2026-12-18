package com.library.gui;

import com.library.dao.AuthorDAO;
import com.library.dao.BookDAO;
import com.library.dao.CategoryDAO;
import com.library.dao.PublisherDAO;
import com.library.gui.components.ComboItem;
import com.library.gui.components.NonEditableTableModel;
import com.library.models.Author;
import com.library.models.Book;
import com.library.models.Category;
import com.library.models.Publisher;
import com.library.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BookForm extends JFrame {

    private final BookDAO bookDAO = new BookDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final AuthorDAO authorDAO = new AuthorDAO();
    private final PublisherDAO publisherDAO = new PublisherDAO();

    private JTextField txtBookName, txtPages, txtEdition, txtISBN, txtQuantity;
    private JTextArea txtContents;
    private JComboBox<ComboItem> cmbCategory, cmbAuthor, cmbPublisher;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private JTable bookTable;
    private DefaultTableModel tableModel;

    private final List<Integer> rowCategoryIds = new ArrayList<>();
    private final List<Integer> rowAuthorIds = new ArrayList<>();
    private final List<Integer> rowPublisherIds = new ArrayList<>();

    private int selectedBookId = -1;
    private int selectedRowIndex = -1;

    private static final Color ACCENT_BLUE = new Color(0, 123, 255);

    public BookForm() {
        setTitle("Book Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(173, 216, 230));

        cmbCategory = new JComboBox<>();
        cmbAuthor = new JComboBox<>();
        cmbPublisher = new JComboBox<>();

        loadDropdownData();

        add(createInputPanel(), BorderLayout.WEST);
        add(createTablePanel(), BorderLayout.CENTER);

        loadBooksToTable();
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

    private void loadDropdownData() {
        cmbCategory.removeAllItems();
        cmbAuthor.removeAllItems();
        cmbPublisher.removeAllItems();

        for (Category cat : categoryDAO.getAllCategories()) {
            cmbCategory.addItem(new ComboItem(cat.getCategoryId(), cat.getCategoryName()));
        }

        for (Author auth : authorDAO.getAllAuthors()) {
            cmbAuthor.addItem(new ComboItem(auth.getAuthorId(), auth.getName()));
        }

        for (Publisher pub : publisherDAO.getAllPublishers()) {
            cmbPublisher.addItem(new ComboItem(pub.getPublisherId(), pub.getName()));
        }
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(173, 216, 230));
        panel.setBorder(BorderFactory.createTitledBorder("Book Details"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtBookName = new JTextField(20);
        txtContents = new JTextArea(3, 20);
        txtContents.setLineWrap(true);
        txtPages = new JTextField(20);
        txtEdition = new JTextField(20);
        txtISBN = new JTextField(20);
        txtQuantity = new JTextField(20);

        JScrollPane contentsScroll = new JScrollPane(txtContents);

        int y = 0;
        y = autoAdd(panel, gbc, "Book Name:", txtBookName, y);
        y = autoAdd(panel, gbc, "Category:", cmbCategory, y);
        y = autoAdd(panel, gbc, "Author:", cmbAuthor, y);
        y = autoAdd(panel, gbc, "Publisher:", cmbPublisher, y);

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 1; panel.add(new JLabel("Contents:"), gbc);
        gbc.gridx = 1;
        contentsScroll.setPreferredSize(new Dimension(200, 60));
        panel.add(contentsScroll, gbc);
        y++;

        y = autoAdd(panel, gbc, "No of Pages:", txtPages, y);
        y = autoAdd(panel, gbc, "Edition:", txtEdition, y);
        y = autoAdd(panel, gbc, "ISBN:", txtISBN, y);
        y = autoAdd(panel, gbc, "Quantity:", txtQuantity, y);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(new Color(173, 216, 230));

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

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);

        panel.setPreferredSize(new Dimension(450, 650));
        return panel;
    }

    private int autoAdd(JPanel panel, GridBagConstraints gbc, String labelText, JComponent comp, int y) {
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 1; panel.add(new JLabel(labelText), gbc);
        gbc.gridx = 1; gbc.gridy = y; gbc.gridwidth = 1; panel.add(comp, gbc);
        comp.setPreferredSize(new Dimension(200, 28));
        return y + 1;
    }

    private JPanel createTablePanel() {
        String[] columnNames = {"ID", "Name", "Category", "Author", "Publisher", "Contents", "Pages", "Edition", "ISBN", "Total", "Available"};
        tableModel = new NonEditableTableModel(columnNames, 0);
        bookTable = new JTable(tableModel);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        bookTable.getColumnModel().getColumn(0).setPreferredWidth(0);
        bookTable.getColumnModel().getColumn(0).setMinWidth(0);
        bookTable.getColumnModel().getColumn(0).setMaxWidth(0);

        bookTable.getSelectionModel().addListSelectionListener(e -> {
            int row = bookTable.getSelectedRow();
            if (row != -1 && !e.getValueIsAdjusting()) {
                populateFieldsFromTable(row);
            }
        });

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(bookTable), BorderLayout.CENTER);
        return panel;
    }

    private void loadBooksToTable() {
        tableModel.setRowCount(0);
        rowCategoryIds.clear();
        rowAuthorIds.clear();
        rowPublisherIds.clear();

        List<Object[]> books = bookDAO.getAllBooksWithNames();
        for (Object[] row : books) {
            Object[] displayRow = new Object[11];
            System.arraycopy(row, 0, displayRow, 0, 11);
            tableModel.addRow(displayRow);
            rowCategoryIds.add((int) row[11]);
            rowAuthorIds.add((int) row[12]);
            rowPublisherIds.add((int) row[13]);
        }
    }

    private void selectComboItemById(JComboBox<ComboItem> comboBox, int targetId) {
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            ComboItem item = comboBox.getItemAt(i);
            if (item != null && item.getId() == targetId) {
                comboBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private void populateFieldsFromTable(int row) {
        selectedRowIndex = row;
        selectedBookId = (int) tableModel.getValueAt(row, 0);

        txtBookName.setText((String) tableModel.getValueAt(row, 1));
        txtContents.setText((String) tableModel.getValueAt(row, 5));
        txtPages.setText(String.valueOf(tableModel.getValueAt(row, 6)));
        txtEdition.setText((String) tableModel.getValueAt(row, 7));
        txtISBN.setText((String) tableModel.getValueAt(row, 8));
        txtQuantity.setText(String.valueOf(tableModel.getValueAt(row, 9)));

        selectComboItemById(cmbCategory, rowCategoryIds.get(row));
        selectComboItemById(cmbAuthor, rowAuthorIds.get(row));
        selectComboItemById(cmbPublisher, rowPublisherIds.get(row));
    }

    private boolean validateBookInputs() {
        ComboItem catItem = (ComboItem) cmbCategory.getSelectedItem();
        ComboItem authItem = (ComboItem) cmbAuthor.getSelectedItem();
        ComboItem pubItem = (ComboItem) cmbPublisher.getSelectedItem();

        if (ValidationUtil.isBlank(txtBookName.getText())
                || ValidationUtil.isBlank(txtISBN.getText())
                || catItem == null || authItem == null || pubItem == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Book Name, ISBN, Category, Author, and Publisher are required.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }

        if (ValidationUtil.parsePositiveInt(txtPages.getText()) == null) {
            JOptionPane.showMessageDialog(this, "No of Pages must be a positive whole number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (ValidationUtil.parsePositiveInt(txtQuantity.getText()) == null) {
            JOptionPane.showMessageDialog(this, "Quantity must be a positive whole number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    private void addActionListeners() {
        btnAdd.addActionListener(e -> {
            if (!validateBookInputs()) {
                return;
            }

            ComboItem catItem = (ComboItem) cmbCategory.getSelectedItem();
            ComboItem authItem = (ComboItem) cmbAuthor.getSelectedItem();
            ComboItem pubItem = (ComboItem) cmbPublisher.getSelectedItem();
            int pages = Integer.parseInt(txtPages.getText().trim());
            int quantity = Integer.parseInt(txtQuantity.getText().trim());

            Book newBook = new Book(
                    txtBookName.getText().trim(),
                    catItem.getId(),
                    authItem.getId(),
                    pubItem.getId(),
                    txtContents.getText().trim(),
                    pages,
                    txtEdition.getText().trim(),
                    txtISBN.getText().trim(),
                    quantity
            );

            if (bookDAO.addBook(newBook)) {
                JOptionPane.showMessageDialog(this, "Book Added Successfully!");
                loadBooksToTable();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add book. (Check for duplicate ISBN)", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            if (selectedBookId == -1 || selectedRowIndex == -1) {
                JOptionPane.showMessageDialog(this, "Select a book to update.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!validateBookInputs()) {
                return;
            }

            int newQuantity = Integer.parseInt(txtQuantity.getText().trim());
            int pages = Integer.parseInt(txtPages.getText().trim());
            int currentTotal = (int) tableModel.getValueAt(selectedRowIndex, 9);
            int currentAvailable = (int) tableModel.getValueAt(selectedRowIndex, 10);

            int borrowedCount = currentTotal - currentAvailable;
            int newAvailable = newQuantity - borrowedCount;

            if (newAvailable < 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Quantity cannot be reduced below the number of currently borrowed books (" + borrowedCount + ").",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            ComboItem catItem = (ComboItem) cmbCategory.getSelectedItem();
            ComboItem authItem = (ComboItem) cmbAuthor.getSelectedItem();
            ComboItem pubItem = (ComboItem) cmbPublisher.getSelectedItem();

            Book updatedBook = new Book(
                    selectedBookId,
                    txtBookName.getText().trim(),
                    catItem.getId(),
                    authItem.getId(),
                    pubItem.getId(),
                    txtContents.getText().trim(),
                    pages,
                    txtEdition.getText().trim(),
                    txtISBN.getText().trim(),
                    newQuantity,
                    newAvailable
            );

            if (bookDAO.updateBook(updatedBook)) {
                JOptionPane.showMessageDialog(this, "Book Updated Successfully!");
                loadBooksToTable();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update book. (Check ISBN integrity)", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            if (selectedBookId == -1) {
                JOptionPane.showMessageDialog(this, "Select a book to delete.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this book?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (bookDAO.deleteBook(selectedBookId)) {
                    JOptionPane.showMessageDialog(this, "Book Deleted Successfully!");
                    loadBooksToTable();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete book. (It may have existing borrowing records)", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnClear.addActionListener(e -> clearFields());
    }

    private void clearFields() {
        txtBookName.setText("");
        txtContents.setText("");
        txtPages.setText("");
        txtEdition.setText("");
        txtISBN.setText("");
        txtQuantity.setText("");
        if (cmbCategory.getItemCount() > 0) cmbCategory.setSelectedIndex(0);
        if (cmbAuthor.getItemCount() > 0) cmbAuthor.setSelectedIndex(0);
        if (cmbPublisher.getItemCount() > 0) cmbPublisher.setSelectedIndex(0);
        selectedBookId = -1;
        selectedRowIndex = -1;
        bookTable.clearSelection();
    }
}

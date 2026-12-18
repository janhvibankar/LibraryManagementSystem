package com.library;

import com.library.dao.*;
import com.library.models.*;
import com.library.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * End-to-end integration test suite exercising live MySQL connectivity, DAO CRUD,
 * transactions, inventory constraints, member deletion guards, and authentication.
 * Requires DB_USER and DB_PASSWORD (via env or .env) and initialized library_db schema.
 */
public class DatabaseIntegrationTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.err.println("[FAIL] " + name);
        }
    }

    public static void main(String[] args) {
        String suffix = String.valueOf(System.currentTimeMillis());

        CategoryDAO categoryDAO = new CategoryDAO();
        AuthorDAO authorDAO = new AuthorDAO();
        PublisherDAO publisherDAO = new PublisherDAO();
        BookDAO bookDAO = new BookDAO();
        MemberDAO memberDAO = new MemberDAO();
        BorrowingDAO borrowingDAO = new BorrowingDAO();
        DashboardDAO dashboardDAO = new DashboardDAO();
        UserDAO userDAO = new UserDAO();

        Category testCategory = new Category("QA-Cat-" + suffix, "Active");
        Author testAuthor = new Author("QA-Author-" + suffix, "QA Address", "9990001111");
        Publisher testPublisher = new Publisher("QA-Pub-" + suffix, "QA Pub Address", "9990002222");
        Member testMember = new Member("QA-Member-" + suffix, "QA St", "9990003333", "qa" + suffix + "@example.com");
        Book testBook = null;
        String testUsername = "qa_user_" + suffix;

        try {
            // 1. Connectivity check
            try (Connection conn = DBConnection.getConnection()) {
                check("Database connection succeeds", conn != null && !conn.isClosed());
            }

            // 2. Legacy plaintext auth + automatic PBKDF2 migration test
            seedTestUser(testUsername, "TempPass123!");
            check("UserDAO authenticates legacy plaintext and upgrades", userDAO.authenticate(testUsername, "TempPass123!"));
            check("UserDAO authenticates migrated PBKDF2 password", userDAO.authenticate(testUsername, "TempPass123!"));
            check("UserDAO rejects invalid password", !userDAO.authenticate(testUsername, "WrongPassword"));

            // 3. Master data CRUD
            check("CategoryDAO add", categoryDAO.addCategory(testCategory));
            testCategory.setStatus("Inactive");
            check("CategoryDAO update", categoryDAO.updateCategory(testCategory));

            check("AuthorDAO add", authorDAO.addAuthor(testAuthor));
            testAuthor.setPhoneNumber("9990009999");
            check("AuthorDAO update", authorDAO.updateAuthor(testAuthor));

            check("PublisherDAO add", publisherDAO.addPublisher(testPublisher));
            testPublisher.setAddress("Updated QA Pub Address");
            check("PublisherDAO update", publisherDAO.updatePublisher(testPublisher));

            check("MemberDAO add", memberDAO.addMember(testMember));
            Member fetchedMember = memberDAO.getMemberById(testMember.getMemberId());
            check("MemberDAO getById", fetchedMember != null && fetchedMember.getName().equals(testMember.getName()));

            // 4. Book CRUD & inventory checks
            testBook = new Book(
                    "QA Book " + suffix,
                    testCategory.getCategoryId(),
                    testAuthor.getAuthorId(),
                    testPublisher.getPublisherId(),
                    "Integration Test Contents",
                    200,
                    "1st",
                    "QA-ISBN-" + suffix,
                    1
            );
            check("BookDAO add", bookDAO.addBook(testBook));
            check("BookDAO duplicate ISBN rejected", !bookDAO.addBook(new Book(
                    "Duplicate ISBN Book",
                    testCategory.getCategoryId(),
                    testAuthor.getAuthorId(),
                    testPublisher.getPublisherId(),
                    "Dup", 100, "1st", "QA-ISBN-" + suffix, 1
            )));

            // 5. Issue & Return transactions + inventory bounds + member delete guard
            LocalDate today = LocalDate.now();
            Borrowing invalidDateLoan = new Borrowing(testBook.getBookId(), testMember.getMemberId(), today, today.minusDays(1));
            check("BorrowingDAO rejects dueDate < borrowDate", !borrowingDAO.issueBook(invalidDateLoan));

            Borrowing validLoan = new Borrowing(testBook.getBookId(), testMember.getMemberId(), today, today.plusDays(14));
            check("BorrowingDAO issueBook succeeds", borrowingDAO.issueBook(validLoan));

            Borrowing secondLoan = new Borrowing(testBook.getBookId(), testMember.getMemberId(), today, today.plusDays(14));
            check("BorrowingDAO blocks issuing when available_copies == 0", !borrowingDAO.issueBook(secondLoan));

            check("MemberDAO detects active borrowings", memberDAO.hasActiveBorrowings(testMember.getMemberId()));
            check("MemberDAO blocks deletion while member has active loans", !memberDAO.deleteMember(testMember.getMemberId()));

            List<Object[]> memberLoans = borrowingDAO.getBorrowedBooksByMemberId(testMember.getMemberId());
            check("BorrowingDAO lists member active loan", memberLoans.size() == 1);

            check("BorrowingDAO returnBookTransaction succeeds",
                    borrowingDAO.returnBookTransaction(validLoan.getBorrowId(), testBook.getBookId()));
            check("BorrowingDAO prevents duplicate return",
                    !borrowingDAO.returnBookTransaction(validLoan.getBorrowId(), testBook.getBookId()));
            check("MemberDAO clears active borrowings flag after return",
                    !memberDAO.hasActiveBorrowings(testMember.getMemberId()));

            // 6. Dashboard queries execute cleanly
            check("DashboardDAO returns non-negative totals",
                    dashboardDAO.getTotalBooks() >= 0
                            && dashboardDAO.getTotalMembers() >= 0
                            && dashboardDAO.getTotalIssuedBooks() >= 0);

            // 7. Cleanup of test records (deletes returned borrowings + member, then book, then refs)
            check("MemberDAO deletes member after return", memberDAO.deleteMember(testMember.getMemberId()));
            check("BookDAO delete", bookDAO.deleteBook(testBook.getBookId()));
            check("CategoryDAO delete", categoryDAO.deleteCategory(testCategory.getCategoryId()));
            check("AuthorDAO delete", authorDAO.deleteAuthor(testAuthor.getAuthorId()));
            check("PublisherDAO delete", publisherDAO.deletePublisher(testPublisher.getPublisherId()));

        } catch (Exception e) {
            failed++;
            System.err.println("[ERROR] Unexpected test exception: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cleanupTestUser(testUsername);
        }

        System.out.println();
        System.out.println("Integration Test Summary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void seedTestUser(String username, String password) throws SQLException {
        String sql = "INSERT INTO Users (username, password, role) VALUES (?, ?, 'ADMIN')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
        }
    }

    private static void cleanupTestUser(String username) {
        String sql = "DELETE FROM Users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Warning: Failed to clean up QA test user: " + e.getMessage());
        }
    }
}

package libysystems.model;

import java.time.LocalDateTime;

public class Transaction {
    private int transactionId;
    private int bookId;
    private int memberId;
    private String bookTitle;
    private String memberName;
    private LocalDateTime issueDate;
    private LocalDateTime dueDate;
    private LocalDateTime returnDate;
    private String status; // "issued", "returned", "overdue"

    // Default constructor
    public Transaction() {
    }

    // Constructor for new transaction
    public Transaction(int bookId, int memberId, String bookTitle, String memberName) {
        this.bookId = bookId;
        this.memberId = memberId;
        this.bookTitle = bookTitle;
        this.memberName = memberName;
        this.issueDate = LocalDateTime.now();
        this.dueDate = LocalDateTime.now().plusDays(14); // 2 weeks loan period
        this.status = "issued";
    }

    // Full constructor (used when loading from database)
    public Transaction(int transactionId, int bookId, int memberId, String bookTitle, String memberName,
                      LocalDateTime issueDate, LocalDateTime dueDate, LocalDateTime returnDate, String status) {
        this.transactionId = transactionId;
        this.bookId = bookId;
        this.memberId = memberId;
        this.bookTitle = bookTitle;
        this.memberName = memberName;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    // Getters and setters
    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public LocalDateTime getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDateTime issueDate) { this.issueDate = issueDate; }

    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }

    public LocalDateTime getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDateTime returnDate) { this.returnDate = returnDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // Helper methods for table display
    public String getIssueDateString() {
        return issueDate != null ? issueDate.toLocalDate().toString() : "";
    }

    public String getDueDateString() {
        return dueDate != null ? dueDate.toLocalDate().toString() : "";
    }

    public String getReturnDateString() {
        return returnDate != null ? returnDate.toLocalDate().toString() : "";
    }

    @Override
    public String toString() {
        return bookTitle + " - " + memberName + " (" + status + ")";
    }
}
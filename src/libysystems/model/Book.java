package libysystems.model;

import java.time.LocalDateTime;

public class Book {
    private int id; // we keep "id" as internal name
    private String title;
    private String author;
    private String isbn;
    private String genre;
    private int totalQuantity;
    private int availableQuantity;
    private LocalDateTime addedDate;

    // Default constructor
    public Book() {
    }

    // Constructor most used when creating a new book
    public Book(String title, String author, String isbn, String genre, int totalQuantity) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.genre = genre;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = totalQuantity;
    }

    // Full constructor (used when reading from database)
    public Book(int id, String title, String author, String isbn,
                String genre, int totalQuantity, int availableQuantity, LocalDateTime addedDate) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.genre = genre;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
        this.addedDate = addedDate;
    }

    // ───────────────────────────────────────────────
    // IMPORTANT: Getters with names expected by TableView
    // ───────────────────────────────────────────────
    public int getBookId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getQuantity() {           // matches "quantity" in PropertyValueFactory
        return totalQuantity;
    }

    public int getAvailable() {          // matches "available" in PropertyValueFactory
        return availableQuantity;
    }

    // ───────────────────────────────────────────────
    // Other getters & setters (you can keep or remove)
    // ───────────────────────────────────────────────
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(int totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public LocalDateTime getAddedDate() {
        return addedDate;
    }

    public void setAddedDate(LocalDateTime addedDate) {
        this.addedDate = addedDate;
    }

    @Override
    public String toString() {
        return title + " - " + author + " (ISBN: " + isbn + ", Available: " + availableQuantity + ")";
    }
}
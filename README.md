# Library Management System

A comprehensive JavaFX-based Library Management System with role-based authentication and PostgreSQL database integration.

## Features

### 🔐 Role-Based Authentication
- **Admin**: Full system access - manage books, members, users, and view reports
- **Librarian**: Manage books, members, and handle book transactions (borrow/return)
- **Student**: Browse book catalog, reserve/borrow books, check borrowed books, manage reservations, and view profile

### 📚 Book Management
- Add, edit, delete books
- Search and filter books
- Track available vs total copies
- ISBN validation

### 👥 Member Management
- Add, edit, delete library members
- Member status tracking (Active, Suspended, Inactive)
- Contact information management

### 👤 User Management (Admin Only)
- Create and manage system users
- Role assignment and modification
- User deletion with safety checks

### 📖 Transaction Management
- Book borrowing and returning
- Due date tracking
- Transaction history
- Overdue book identification

### 🎓 Student Features
- Browse book catalog with search functionality
- Reserve books for later pickup
- Borrow books immediately (if available)
- View personal borrowed books and transaction history
- Manage book reservations (view and cancel)
- Profile management

## Technology Stack

- **Frontend**: JavaFX with programmatic UI creation
- **Backend**: Java
- **Database**: PostgreSQL
- **Architecture**: MVC pattern with organized packages

## Project Structure

```
src/libysystems/
├── model/                  # Data models
│   ├── Book.java
│   ├── Member.java
│   ├── User.java
│   └── Transaction.java
├── database/               # Database connection
│   └── DBConnection.java
├── resources/              # FXML files (backup)
├── Libsystems.java        # Main application
└── LibraryApp.java        # Application launcher
```

## Setup Instructions

### Prerequisites
- Java 17 or higher
- JavaFX SDK
- PostgreSQL database
- NetBeans IDE (recommended)

### Database Setup
1. Install PostgreSQL
2. Create a database named `library_db`
3. Update database credentials in `src/libysystems/database/DBConnection.java`:
   ```java
   private static final String HOST = "localhost";
   private static final String PORT = "5432";
   private static final String DB_NAME = "library_db";
   private static final String USER = "your_username";
   private static final String PASSWORD = "your_password";
   ```

### Database Schema
The application will work with sample data if database is not available, but for full functionality, create these tables:

```sql
-- Users table
CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Books table
CREATE TABLE books (
    book_id SERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(100) NOT NULL,
    isbn VARCHAR(20) UNIQUE NOT NULL,
    genre VARCHAR(50),
    quantity INTEGER NOT NULL DEFAULT 1,
    available INTEGER NOT NULL DEFAULT 1,
    added_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Members table
CREATE TABLE members (
    id SERIAL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20),
    address TEXT,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'Active'
);

-- Transactions table
CREATE TABLE transactions (
    transaction_id SERIAL PRIMARY KEY,
    book_id INTEGER REFERENCES books(book_id),
    member_id INTEGER REFERENCES members(id),
    issue_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    due_date TIMESTAMP NOT NULL,
    return_date TIMESTAMP,
    status VARCHAR(20) DEFAULT 'issued'
);

-- Sample data
INSERT INTO users (username, password, role) VALUES 
('admin', 'admin123', 'admin'),
('librarian', 'libpass123', 'librarian'),
('student', 'studpass123', 'student');
```

### Running the Application

1. **Using NetBeans**:
   - Open the project in NetBeans
   - Set main class to `libysystems.LibraryApp`
   - Run the project

2. **Using Command Line**:
   ```bash
   # Compile
   javac --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -d build src/libysystems/*.java src/libysystems/model/*.java src/libysystems/database/*.java
   
   # Run
   java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -cp build libysystems.LibraryApp
   ```

## Default Login Credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | admin | admin123 |
| Librarian | librarian | libpass123 |
| Student | student | studpass123 |

## Features by Role

### Admin Dashboard
- ✅ Manage Books (Add, Edit, Delete, Search)
- ✅ Manage Members (Add, Edit, Delete, Search)
- ✅ Manage Users (Add, Edit Role, Delete)
- ✅ Reports & Analytics (placeholder)

### Librarian Dashboard
- ✅ Manage Books (Add, Edit, Delete, Search)
- ✅ Manage Members (Add, Edit, Delete, Search)
- ✅ Borrow/Return Books (Full transaction management)

### Student Dashboard
- ✅ Browse Book Catalog (Search and reserve books)
- ✅ Reserve/Borrow Books (Immediate borrowing or reservation for later)
- ✅ My Borrowed Books (View personal transactions)
- ✅ My Reservations (View and cancel reservations)
- ✅ My Profile (View and edit profile information)

## Key Features

### Database Integration
- PostgreSQL connection with fallback to sample data
- Transaction management for data consistency
- Prepared statements for security

### User Interface
- Modern, professional design
- Responsive layouts
- Role-based UI elements
- Search and filter functionality

### Security
- Role-based access control
- Input validation
- SQL injection prevention
- Password protection

### Error Handling
- Graceful database connection failures
- User-friendly error messages
- Data validation with feedback

## Development Notes

- Uses programmatic JavaFX UI creation for better control
- MVC architecture with separated concerns
- Organized package structure
- Sample data fallback for development
- Professional styling and UX

## Future Enhancements

- [ ] Advanced reporting and analytics
- [ ] Email notifications for overdue books
- [ ] Book reservation system
- [ ] Fine calculation and payment tracking
- [ ] Barcode scanning integration
- [ ] Export functionality (PDF, Excel)
- [ ] Advanced search filters
- [ ] User profile picture upload

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is developed for educational purposes.
package libysystems;

import libysystems.model.Book;
import libysystems.model.Member;
import libysystems.model.User;
import libysystems.model.Transaction;
import libysystems.database.DBConnection;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;

public class Libsystems extends Application {

    @Override
    public void start(Stage stage) {
        try {
            VBox root = createLoginScreen(stage);
            Scene scene = new Scene(root, 600, 400);
            stage.setScene(scene);
            stage.setTitle("Library Management System - Login");
            stage.show();
        } catch (Exception e) {
            System.err.println("Error loading application: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private VBox createLoginScreen(Stage stage) {
        VBox vbox = new VBox(20);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(40));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        Label title = new Label("Library Management System");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label subtitle = new Label("Please Login");
        subtitle.setStyle("-fx-font-size: 16px; -fx-text-fill: #7f8c8d;");
        
        TextField txtUsername = new TextField();
        txtUsername.setPromptText("Username");
        txtUsername.setPrefWidth(300);
        txtUsername.setStyle("-fx-font-size: 14px; -fx-padding: 10;");
        
        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Password");
        txtPassword.setPrefWidth(300);
        txtPassword.setStyle("-fx-font-size: 14px; -fx-padding: 10;");
        
        Button btnLogin = new Button("Login");
        btnLogin.setPrefWidth(300);
        btnLogin.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12;");
        
        Label lblMessage = new Label("");
        lblMessage.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        
        btnLogin.setOnAction(e -> {
            String username = txtUsername.getText().trim();
            String password = txtPassword.getText().trim();
            
            if (username.isEmpty() || password.isEmpty()) {
                lblMessage.setText("Please enter username and password");
                lblMessage.setStyle("-fx-text-fill: red;");
                return;
            }
            
            String userRole = authenticateUser(username, password);
            
            if (userRole != null) {
                lblMessage.setText("Login successful!");
                lblMessage.setStyle("-fx-text-fill: green;");
                
                try {
                    VBox mainMenu = createRoleBasedMainMenu(stage, username, userRole);
                    Scene scene = new Scene(mainMenu, 920, 580);
                    stage.setScene(scene);
                    stage.setTitle("Library Management System - " + userRole.toUpperCase() + " Dashboard");
                } catch (Exception ex) {
                    lblMessage.setText("Error loading main menu");
                    ex.printStackTrace();
                }
            } else {
                lblMessage.setText("Invalid username or password");
                lblMessage.setStyle("-fx-text-fill: red;");
            }
        });
        
        vbox.getChildren().addAll(title, subtitle, txtUsername, txtPassword, btnLogin, lblMessage);
        return vbox;
    }
    
    private String authenticateUser(String username, String password) {
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement("SELECT role FROM users WHERE username = ? AND password = ?")) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("role");
                }
            }
        } catch (java.sql.SQLException e) {
            System.out.println("Database authentication failed, using hardcoded credentials: " + e.getMessage());
        }
        
        if ("admin".equals(username) && "admin123".equals(password)) {
            return "admin";
        } else if ("librarian".equals(username) && "libpass123".equals(password)) {
            return "librarian";
        } else if ("student".equals(username) && "studpass123".equals(password)) {
            return "student";
        }
        
        return null;
    }
    
    private VBox createRoleBasedMainMenu(Stage stage, String username, String role) {
        VBox vbox = new VBox(30);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(40));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        Label title = new Label("Welcome " + username + " (" + role.toUpperCase() + ")");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label subtitle = new Label("Library Management System");
        subtitle.setStyle("-fx-font-size: 18px; -fx-text-fill: #7f8c8d;");
        
        FlowPane buttonPane = new FlowPane();
        buttonPane.setAlignment(Pos.CENTER);
        buttonPane.setHgap(25);
        buttonPane.setVgap(25);
        
        Button btnLogout = new Button("Logout");
        btnLogout.setPrefSize(240, 80);
        btnLogout.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold; -fx-background-radius: 10;");
        btnLogout.setOnAction(e -> {
            VBox loginScreen = createLoginScreen(stage);
            Scene scene = new Scene(loginScreen, 600, 400);
            stage.setScene(scene);
            stage.setTitle("Library Management System - Login");
        });
        
        switch (role.toLowerCase()) {
            case "admin":
                Button btnBooksAdmin = new Button("Manage Books");
                btnBooksAdmin.setPrefSize(240, 80);
                btnBooksAdmin.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold; -fx-background-radius: 10;");
                btnBooksAdmin.setOnAction(e -> openBooksManagement(stage, role));
                
                Button btnMembersAdmin = new Button("Manage Members");
                btnMembersAdmin.setPrefSize(240, 80);
                btnMembersAdmin.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold; -fx-background-radius: 10;");
                btnMembersAdmin.setOnAction(e -> openMembersManagement(stage, role));
                
                buttonPane.getChildren().addAll(btnBooksAdmin, btnMembersAdmin);
                break;
                
            case "librarian":
                Button btnBooksLib = new Button("Manage Books");
                btnBooksLib.setPrefSize(240, 80);
                btnBooksLib.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold; -fx-background-radius: 10;");
                btnBooksLib.setOnAction(e -> openBooksManagement(stage, role));
                
                Button btnMembersLib = new Button("Manage Members");
                btnMembersLib.setPrefSize(240, 80);
                btnMembersLib.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold; -fx-background-radius: 10;");
                btnMembersLib.setOnAction(e -> openMembersManagement(stage, role));
                
                Button btnTransactions = new Button("Borrow/Return Books");
                btnTransactions.setPrefSize(240, 80);
                btnTransactions.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold; -fx-background-radius: 10;");
                btnTransactions.setOnAction(e -> openTransactionManagement(stage, role));
                
                buttonPane.getChildren().addAll(btnBooksLib, btnMembersLib, btnTransactions);
                break;
                
            case "student":
                Button btnCatalog = new Button("Browse Book Catalog");
                btnCatalog.setPrefSize(240, 80);
                btnCatalog.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold; -fx-background-radius: 10;");
                btnCatalog.setOnAction(e -> openBooksManagement(stage, role));
                
                Button btnMyBooks = new Button("My Borrowed Books");
                btnMyBooks.setPrefSize(240, 80);
                btnMyBooks.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold; -fx-background-radius: 10;");
                btnMyBooks.setOnAction(e -> openMyBorrowedBooks(stage, username));
                
                Button btnMyReservations = new Button("My Reservations");
                btnMyReservations.setPrefSize(240, 80);
                btnMyReservations.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold; -fx-background-radius: 10;");
                btnMyReservations.setOnAction(e -> openMyReservations(stage, username));
                
                Button btnProfile = new Button("My Profile");
                btnProfile.setPrefSize(240, 80);
                btnProfile.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold; -fx-background-radius: 10;");
                btnProfile.setOnAction(e -> openMyProfile(stage, username));
                
                buttonPane.getChildren().addAll(btnCatalog, btnMyBooks, btnMyReservations, btnProfile);
                break;
        }
        
        buttonPane.getChildren().add(btnLogout);
        vbox.getChildren().addAll(title, subtitle, buttonPane);
        return vbox;
    }
    
    private void openBooksManagement(Stage stage, String userRole) {
        try {
            VBox booksScreen = createBooksScreen(stage, userRole);
            Scene scene = new Scene(booksScreen, 980, 620);
            stage.setScene(scene);
            stage.setTitle("student".equals(userRole.toLowerCase()) ? "Book Catalog - STUDENT" : "Books Management - " + userRole.toUpperCase());
        } catch (Exception ex) {
            System.err.println("Error loading Books screen: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private VBox createBooksScreen(Stage stage, String userRole) {
        VBox vbox = new VBox(15);
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setStyle("-fx-background-color: #34495e;");
        
        Label title = new Label("student".equals(userRole.toLowerCase()) ? "Book Catalog (Browse Only)" : "Books Management");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button btnAdd = new Button("Add Book");
        btnAdd.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        Button btnRefresh = new Button("Refresh");
        btnRefresh.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        Button btnBack = new Button("Back");
        btnBack.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        header.getChildren().addAll(title, spacer, btnAdd, btnRefresh, btnBack);
        
        HBox searchBox = new HBox(15);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(10, 25, 10, 25));
        
        TextField txtSearch = new TextField();
        txtSearch.setPromptText("Search books...");
        txtSearch.setPrefWidth(450);
        txtSearch.setStyle("-fx-font-size: 14px; -fx-padding: 8;");
        
        searchBox.getChildren().add(txtSearch);
        
        // Add helpful message for students
        if ("student".equals(userRole.toLowerCase())) {
            Label studentInfo = new Label("📚 Browse and reserve books - Select a book and click 'Reserve Book' to borrow or reserve");
            studentInfo.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d; -fx-padding: 0 0 0 15;");
            searchBox.getChildren().add(studentInfo);
        }
        
        TableView<Book> table = new TableView<>();
        table.setStyle("-fx-border-color: #bdc3c7;");
        
        TableColumn<Book, Integer> colId = new TableColumn<>("ID");
        colId.setPrefWidth(60);
        colId.setCellValueFactory(new PropertyValueFactory<>("bookId"));
        
        TableColumn<Book, String> colTitle = new TableColumn<>("Title");
        colTitle.setPrefWidth(300);
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        
        TableColumn<Book, String> colAuthor = new TableColumn<>("Author");
        colAuthor.setPrefWidth(180);
        colAuthor.setCellValueFactory(new PropertyValueFactory<>("author"));
        
        TableColumn<Book, String> colISBN = new TableColumn<>("ISBN");
        colISBN.setPrefWidth(140);
        colISBN.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        
        TableColumn<Book, String> colGenre = new TableColumn<>("Genre");
        colGenre.setPrefWidth(120);
        colGenre.setCellValueFactory(new PropertyValueFactory<>("genre"));
        
        TableColumn<Book, Integer> colAvailable = new TableColumn<>("Available");
        colAvailable.setPrefWidth(90);
        colAvailable.setCellValueFactory(new PropertyValueFactory<>("available"));
        
        TableColumn<Book, Integer> colTotal = new TableColumn<>("Total");
        colTotal.setPrefWidth(80);
        colTotal.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        
        table.getColumns().addAll(colId, colTitle, colAuthor, colISBN, colGenre, colAvailable, colTotal);
        
        ObservableList<Book> books = FXCollections.observableArrayList();
        table.setItems(books);
        loadBooksFromDatabase(books);
        
        ObservableList<Book> allBooks = FXCollections.observableArrayList(books);
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.isEmpty()) {
                table.setItems(allBooks);
            } else {
                ObservableList<Book> filtered = FXCollections.observableArrayList();
                String search = newVal.toLowerCase();
                for (Book book : allBooks) {
                    if (book.getTitle().toLowerCase().contains(search) ||
                        book.getAuthor().toLowerCase().contains(search) ||
                        book.getIsbn().toLowerCase().contains(search)) {
                        filtered.add(book);
                    }
                }
                table.setItems(filtered);
            }
        });
        
        HBox actions = new HBox(15);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setPadding(new Insets(15, 25, 15, 25));
        actions.setStyle("-fx-background-color: #ecf0f1;");
        
        Button btnEdit = new Button("Edit");
        btnEdit.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        Button btnDelete = new Button("Delete");
        btnDelete.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        actions.getChildren().addAll(btnEdit, btnDelete);
        
        btnBack.setOnAction(e -> {
            VBox mainMenu = createRoleBasedMainMenu(stage, "User", userRole);
            Scene scene = new Scene(mainMenu, 920, 580);
            stage.setScene(scene);
            stage.setTitle("Library Management System - " + userRole.toUpperCase() + " Dashboard");
        });
        
        if ("student".equals(userRole.toLowerCase())) {
            btnAdd.setDisable(true);
            btnAdd.setText("View Only");
            btnEdit.setDisable(true);
            btnDelete.setDisable(true);
        }
        
        btnAdd.setOnAction(e -> {
            if (!"student".equals(userRole.toLowerCase())) {
                showAddBookDialog(stage, books, allBooks);
            }
        });
        
        btnEdit.setOnAction(e -> {
            Book selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("No Selection", "Please select a book to edit");
            } else if ("student".equals(userRole.toLowerCase())) {
                showAlert("Access Denied", "Students can only view books");
            } else {
                showEditBookDialog(stage, selected, books, allBooks);
            }
        });
        
        btnDelete.setOnAction(e -> {
            Book selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("No Selection", "Please select a book to delete");
            } else if ("student".equals(userRole.toLowerCase())) {
                showAlert("Access Denied", "Students can only view books");
            } else {
                deleteBook(selected, books, allBooks);
            }
        });
        
        // Add Reserve Book functionality for students
        if ("student".equals(userRole.toLowerCase())) {
            Button btnReserve = new Button("Reserve Book");
            btnReserve.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
            btnReserve.setOnAction(e -> {
                Book selected = table.getSelectionModel().getSelectedItem();
                if (selected == null) {
                    showAlert("No Selection", "Please select a book to reserve");
                } else if (selected.getAvailable() <= 0) {
                    showAlert("Not Available", "This book is currently not available for borrowing");
                } else {
                    showReserveBookDialog(stage, selected, userRole);
                }
            });
            actions.getChildren().add(0, btnReserve); // Add at the beginning
        }
        
        btnRefresh.setOnAction(e -> {
            books.clear();
            allBooks.clear();
            loadBooksFromDatabase(books);
            allBooks.addAll(books);
            table.setItems(books);
        });
        
        vbox.getChildren().addAll(header, searchBox, table, actions);
        VBox.setVgrow(table, Priority.ALWAYS);
        
        return vbox;
    }
    
    private void openMembersManagement(Stage stage, String userRole) {
        try {
            VBox membersScreen = createMembersScreen(stage, userRole);
            Scene scene = new Scene(membersScreen, 980, 620);
            stage.setScene(scene);
            stage.setTitle("Members Management - " + userRole.toUpperCase());
        } catch (Exception ex) {
            System.err.println("Error loading Members screen: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private VBox createMembersScreen(Stage stage, String userRole) {
        VBox vbox = new VBox(15);
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setStyle("-fx-background-color: #34495e;");
        
        Label title = new Label("Members Management");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button btnAdd = new Button("Add Member");
        btnAdd.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        Button btnRefresh = new Button("Refresh");
        btnRefresh.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        Button btnBack = new Button("Back");
        btnBack.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        header.getChildren().addAll(title, spacer, btnAdd, btnRefresh, btnBack);
        
        HBox searchBox = new HBox(15);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(10, 25, 10, 25));
        
        TextField txtSearch = new TextField();
        txtSearch.setPromptText("Search members...");
        txtSearch.setPrefWidth(450);
        txtSearch.setStyle("-fx-font-size: 14px; -fx-padding: 8;");
        
        searchBox.getChildren().add(txtSearch);
        
        TableView<Member> table = new TableView<>();
        table.setStyle("-fx-border-color: #bdc3c7;");
        
        TableColumn<Member, Integer> colId = new TableColumn<>("ID");
        colId.setPrefWidth(60);
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        
        TableColumn<Member, String> colName = new TableColumn<>("Name");
        colName.setPrefWidth(250);
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        
        TableColumn<Member, String> colEmail = new TableColumn<>("Email");
        colEmail.setPrefWidth(220);
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        
        TableColumn<Member, String> colPhone = new TableColumn<>("Phone");
        colPhone.setPrefWidth(140);
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        
        TableColumn<Member, String> colStatus = new TableColumn<>("Status");
        colStatus.setPrefWidth(100);
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        table.getColumns().addAll(colId, colName, colEmail, colPhone, colStatus);
        
        ObservableList<Member> members = FXCollections.observableArrayList();
        table.setItems(members);
        loadMembersFromDatabase(members);
        
        ObservableList<Member> allMembers = FXCollections.observableArrayList(members);
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.isEmpty()) {
                table.setItems(allMembers);
            } else {
                ObservableList<Member> filtered = FXCollections.observableArrayList();
                String search = newVal.toLowerCase();
                for (Member member : allMembers) {
                    if (member.getFullName().toLowerCase().contains(search) ||
                        member.getEmail().toLowerCase().contains(search) ||
                        (member.getPhone() != null && member.getPhone().toLowerCase().contains(search))) {
                        filtered.add(member);
                    }
                }
                table.setItems(filtered);
            }
        });
        
        HBox actions = new HBox(15);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setPadding(new Insets(15, 25, 15, 25));
        actions.setStyle("-fx-background-color: #ecf0f1;");
        
        Button btnEdit = new Button("Edit");
        btnEdit.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        Button btnDelete = new Button("Delete");
        btnDelete.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        actions.getChildren().addAll(btnEdit, btnDelete);
        
        btnBack.setOnAction(e -> {
            VBox mainMenu = createRoleBasedMainMenu(stage, "User", userRole);
            Scene scene = new Scene(mainMenu, 920, 580);
            stage.setScene(scene);
            stage.setTitle("Library Management System - " + userRole.toUpperCase() + " Dashboard");
        });
        
        if ("student".equals(userRole.toLowerCase())) {
            btnAdd.setDisable(true);
            btnAdd.setText("View Only");
            btnEdit.setDisable(true);
            btnDelete.setDisable(true);
        }
        
        btnAdd.setOnAction(e -> {
            if (!"student".equals(userRole.toLowerCase())) {
                showAddMemberDialog(stage, members, allMembers);
            }
        });
        
        btnEdit.setOnAction(e -> {
            Member selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("No Selection", "Please select a member to edit");
            } else if ("student".equals(userRole.toLowerCase())) {
                showAlert("Access Denied", "Students cannot manage members");
            } else {
                showEditMemberDialog(stage, selected, members, allMembers);
            }
        });
        
        btnDelete.setOnAction(e -> {
            Member selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("No Selection", "Please select a member to delete");
            } else if ("student".equals(userRole.toLowerCase())) {
                showAlert("Access Denied", "Students cannot manage members");
            } else {
                deleteMember(selected, members, allMembers);
            }
        });
        
        btnRefresh.setOnAction(e -> {
            members.clear();
            allMembers.clear();
            loadMembersFromDatabase(members);
            allMembers.addAll(members);
            table.setItems(members);
        });
        
        vbox.getChildren().addAll(header, searchBox, table, actions);
        VBox.setVgrow(table, Priority.ALWAYS);
        
        return vbox;
    }
    
    private void openUserManagement(Stage stage, String userRole) {
        try {
            VBox userScreen = createUserManagementScreen(stage, userRole);
            Scene scene = new Scene(userScreen, 980, 620);
            stage.setScene(scene);
            stage.setTitle("User Management - ADMIN ONLY");
        } catch (Exception ex) {
            System.err.println("Error loading User Management screen: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private VBox createUserManagementScreen(Stage stage, String userRole) {
        VBox vbox = new VBox(15);
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setStyle("-fx-background-color: #e67e22;");
        
        Label title = new Label("User Management (Admin Only)");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button btnAddUser = new Button("Add User");
        btnAddUser.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        Button btnBack = new Button("Back");
        btnBack.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        header.getChildren().addAll(title, spacer, btnAddUser, btnBack);
        
        TableView<User> table = new TableView<>();
        table.setStyle("-fx-border-color: #bdc3c7;");
        
        TableColumn<User, Integer> colId = new TableColumn<>("ID");
        colId.setPrefWidth(80);
        colId.setCellValueFactory(new PropertyValueFactory<>("userId"));
        
        TableColumn<User, String> colUsername = new TableColumn<>("Username");
        colUsername.setPrefWidth(200);
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        
        TableColumn<User, String> colRole = new TableColumn<>("Role");
        colRole.setPrefWidth(150);
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        
        TableColumn<User, String> colCreated = new TableColumn<>("Created Date");
        colCreated.setPrefWidth(200);
        colCreated.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        
        table.getColumns().addAll(colId, colUsername, colRole, colCreated);
        
        ObservableList<User> users = FXCollections.observableArrayList();
        loadUsersFromDatabase(users);
        table.setItems(users);
        
        HBox actions = new HBox(15);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setPadding(new Insets(15, 25, 15, 25));
        actions.setStyle("-fx-background-color: #ecf0f1;");
        
        Button btnEdit = new Button("Edit Role");
        btnEdit.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        Button btnDelete = new Button("Delete User");
        btnDelete.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        actions.getChildren().addAll(btnEdit, btnDelete);
        
        btnBack.setOnAction(e -> {
            VBox mainMenu = createRoleBasedMainMenu(stage, "Admin", userRole);
            Scene scene = new Scene(mainMenu, 920, 580);
            stage.setScene(scene);
            stage.setTitle("Library Management System - ADMIN Dashboard");
        });
        
        btnAddUser.setOnAction(e -> showAddUserDialog(stage, users));
        btnEdit.setOnAction(e -> {
            User selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("No Selection", "Please select a user to edit");
            } else {
                showEditUserDialog(stage, selected, users);
            }
        });
        btnDelete.setOnAction(e -> {
            User selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("No Selection", "Please select a user to delete");
            } else {
                deleteUser(selected, users);
            }
        });
        
        vbox.getChildren().addAll(header, table, actions);
        VBox.setVgrow(table, Priority.ALWAYS);
        
        return vbox;
    }
    
    private void openTransactionManagement(Stage stage, String userRole) {
        try {
            VBox transactionScreen = createTransactionScreen(stage, userRole);
            Scene scene = new Scene(transactionScreen, 980, 620);
            stage.setScene(scene);
            stage.setTitle("Borrow/Return Books - LIBRARIAN");
        } catch (Exception ex) {
            System.err.println("Error loading Transaction screen: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private VBox createTransactionScreen(Stage stage, String userRole) {
        VBox vbox = new VBox(15);
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setStyle("-fx-background-color: #f39c12;");
        
        Label title = new Label("Borrow & Return Books");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button btnBorrow = new Button("Borrow Book");
        btnBorrow.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        Button btnReturn = new Button("Return Book");
        btnReturn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        Button btnRefresh = new Button("Refresh");
        btnRefresh.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        Button btnBack = new Button("Back");
        btnBack.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        header.getChildren().addAll(title, spacer, btnBorrow, btnReturn, btnRefresh, btnBack);
        
        TableView<Transaction> table = new TableView<>();
        table.setStyle("-fx-border-color: #bdc3c7;");
        
        TableColumn<Transaction, Integer> colId = new TableColumn<>("ID");
        colId.setPrefWidth(60);
        colId.setCellValueFactory(new PropertyValueFactory<>("transactionId"));
        
        TableColumn<Transaction, String> colMember = new TableColumn<>("Member");
        colMember.setPrefWidth(200);
        colMember.setCellValueFactory(new PropertyValueFactory<>("memberName"));
        
        TableColumn<Transaction, String> colBook = new TableColumn<>("Book");
        colBook.setPrefWidth(300);
        colBook.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        
        TableColumn<Transaction, String> colBorrowDate = new TableColumn<>("Issue Date");
        colBorrowDate.setPrefWidth(120);
        colBorrowDate.setCellValueFactory(new PropertyValueFactory<>("issueDateString"));
        
        TableColumn<Transaction, String> colDueDate = new TableColumn<>("Due Date");
        colDueDate.setPrefWidth(120);
        colDueDate.setCellValueFactory(new PropertyValueFactory<>("dueDateString"));
        
        TableColumn<Transaction, String> colStatus = new TableColumn<>("Status");
        colStatus.setPrefWidth(100);
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        table.getColumns().addAll(colId, colMember, colBook, colBorrowDate, colDueDate, colStatus);
        
        ObservableList<Transaction> transactions = FXCollections.observableArrayList();
        table.setItems(transactions);
        loadTransactionsFromDatabase(transactions);
        
        btnBack.setOnAction(e -> {
            VBox mainMenu = createRoleBasedMainMenu(stage, "Librarian", userRole);
            Scene scene = new Scene(mainMenu, 920, 580);
            stage.setScene(scene);
            stage.setTitle("Library Management System - LIBRARIAN Dashboard");
        });
        
        btnBorrow.setOnAction(e -> showBorrowBookDialog(stage, transactions));
        btnReturn.setOnAction(e -> {
            Transaction selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("No Selection", "Please select a transaction to return");
            } else if (!"issued".equals(selected.getStatus())) {
                showAlert("Invalid Selection", "This book is already returned");
            } else {
                returnBook(selected, transactions);
            }
        });
        
        btnRefresh.setOnAction(e -> {
            transactions.clear();
            loadTransactionsFromDatabase(transactions);
        });
        
        vbox.getChildren().addAll(header, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        
        return vbox;
    }
    
    private void openMyBorrowedBooks(Stage stage, String username) {
        try {
            VBox borrowedBooksScreen = createMyBorrowedBooksScreen(stage, username);
            Scene scene = new Scene(borrowedBooksScreen, 980, 620);
            stage.setScene(scene);
            stage.setTitle("My Borrowed Books - " + username);
        } catch (Exception ex) {
            System.err.println("Error loading My Borrowed Books screen: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private VBox createMyBorrowedBooksScreen(Stage stage, String username) {
        VBox vbox = new VBox(15);
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setStyle("-fx-background-color: #27ae60;");
        
        Label title = new Label("My Borrowed Books - " + username);
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button btnRefresh = new Button("Refresh");
        btnRefresh.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        Button btnBack = new Button("Back");
        btnBack.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        header.getChildren().addAll(title, spacer, btnRefresh, btnBack);
        
        TableView<Transaction> table = new TableView<>();
        table.setStyle("-fx-border-color: #bdc3c7;");
        
        TableColumn<Transaction, String> colBook = new TableColumn<>("Book Title");
        colBook.setPrefWidth(350);
        colBook.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        
        TableColumn<Transaction, String> colBorrowDate = new TableColumn<>("Borrowed Date");
        colBorrowDate.setPrefWidth(150);
        colBorrowDate.setCellValueFactory(new PropertyValueFactory<>("issueDateString"));
        
        TableColumn<Transaction, String> colDueDate = new TableColumn<>("Due Date");
        colDueDate.setPrefWidth(150);
        colDueDate.setCellValueFactory(new PropertyValueFactory<>("dueDateString"));
        
        TableColumn<Transaction, String> colReturnDate = new TableColumn<>("Return Date");
        colReturnDate.setPrefWidth(150);
        colReturnDate.setCellValueFactory(new PropertyValueFactory<>("returnDateString"));
        
        TableColumn<Transaction, String> colStatus = new TableColumn<>("Status");
        colStatus.setPrefWidth(120);
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        table.getColumns().addAll(colBook, colBorrowDate, colDueDate, colReturnDate, colStatus);
        
        ObservableList<Transaction> myTransactions = FXCollections.observableArrayList();
        table.setItems(myTransactions);
        loadMyBorrowedBooks(myTransactions, username);
        
        btnBack.setOnAction(e -> {
            VBox mainMenu = createRoleBasedMainMenu(stage, username, "student");
            Scene scene = new Scene(mainMenu, 920, 580);
            stage.setScene(scene);
            stage.setTitle("Library Management System - STUDENT Dashboard");
        });
        
        btnRefresh.setOnAction(e -> {
            myTransactions.clear();
            loadMyBorrowedBooks(myTransactions, username);
        });
        
        vbox.getChildren().addAll(header, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        
        return vbox;
    }
    
    private void loadMyBorrowedBooks(ObservableList<Transaction> transactions, String username) {
        // Try different combinations of column names for members table
        String[] sqlVariants = {
            "SELECT t.transaction_id, t.book_id, t.member_id, b.title as book_title, " +
            "m.full_name as member_name, t.issue_date, t.due_date, t.return_date, t.status " +
            "FROM transactions t " +
            "JOIN books b ON t.book_id = b.book_id " +
            "JOIN members m ON t.member_id = m.id " +
            "WHERE m.full_name LIKE ? OR m.email LIKE ? " +
            "ORDER BY t.transaction_id DESC",
            
            "SELECT t.transaction_id, t.book_id, t.member_id, b.title as book_title, " +
            "m.name as member_name, t.issue_date, t.due_date, t.return_date, t.status " +
            "FROM transactions t " +
            "JOIN books b ON t.book_id = b.book_id " +
            "JOIN members m ON t.member_id = m.id " +
            "WHERE m.name LIKE ? OR m.email LIKE ? " +
            "ORDER BY t.transaction_id DESC",
            
            "SELECT t.transaction_id, t.book_id, t.member_id, b.title as book_title, " +
            "m.full_name as member_name, t.issue_date, t.due_date, t.return_date, t.status " +
            "FROM transactions t " +
            "JOIN books b ON t.book_id = b.book_id " +
            "JOIN members m ON t.member_id = m.member_id " +
            "WHERE m.full_name LIKE ? OR m.email LIKE ? " +
            "ORDER BY t.transaction_id DESC",
            
            "SELECT t.transaction_id, t.book_id, t.member_id, b.title as book_title, " +
            "m.name as member_name, t.issue_date, t.due_date, t.return_date, t.status " +
            "FROM transactions t " +
            "JOIN books b ON t.book_id = b.book_id " +
            "JOIN members m ON t.member_id = m.member_id " +
            "WHERE m.name LIKE ? OR m.email LIKE ? " +
            "ORDER BY t.transaction_id DESC"
        };
        
        try (java.sql.Connection conn = DBConnection.getConnection()) {
            
            for (String sql : sqlVariants) {
                try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    
                    pstmt.setString(1, "%" + username + "%");
                    pstmt.setString(2, "%" + username + "%");
                    
                    try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                        while (rs.next()) {
                            Transaction transaction = new Transaction(
                                rs.getInt("transaction_id"),
                                rs.getInt("book_id"),
                                rs.getInt("member_id"),
                                rs.getString("book_title"),
                                rs.getString("member_name"),
                                rs.getTimestamp("issue_date") != null ? rs.getTimestamp("issue_date").toLocalDateTime() : null,
                                rs.getTimestamp("due_date") != null ? rs.getTimestamp("due_date").toLocalDateTime() : null,
                                rs.getTimestamp("return_date") != null ? rs.getTimestamp("return_date").toLocalDateTime() : null,
                                rs.getString("status")
                            );
                            transactions.add(transaction);
                        }
                    }
                    
                    // If we successfully loaded data, break out of the loop
                    if (!transactions.isEmpty()) {
                        return;
                    }
                    
                } catch (java.sql.SQLException e) {
                    // Try next variant if this one fails
                    System.out.println("SQL variant failed for borrowed books: " + e.getMessage());
                    continue;
                }
            }
            
        } catch (java.sql.SQLException e) {
            System.out.println("Database not available, showing sample borrowed books: " + e.getMessage());
        }
        
        // If all database attempts failed, show sample data
        if (transactions.isEmpty()) {
            transactions.add(new Transaction(1, 1, 1, "Java Programming", username, 
                                           java.time.LocalDateTime.now().minusDays(5),
                                           java.time.LocalDateTime.now().plusDays(9), null, "issued"));
            transactions.add(new Transaction(2, 3, 1, "Web Development", username, 
                                           java.time.LocalDateTime.now().minusDays(10),
                                           java.time.LocalDateTime.now().minusDays(3), 
                                           java.time.LocalDateTime.now().minusDays(1), "returned"));
        }
    }
    
    private void openMyProfile(Stage stage, String username) {
        try {
            VBox profileScreen = createMyProfileScreen(stage, username);
            Scene scene = new Scene(profileScreen, 600, 500);
            stage.setScene(scene);
            stage.setTitle("My Profile - " + username);
        } catch (Exception ex) {
            System.err.println("Error loading My Profile screen: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private VBox createMyProfileScreen(Stage stage, String username) {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(30));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        Label title = new Label("My Profile");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        title.setAlignment(Pos.CENTER);
        
        VBox profileCard = new VBox(15);
        profileCard.setPadding(new Insets(25));
        profileCard.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 0);");
        
        Member userProfile = getUserProfile(username);
        
        if (userProfile != null) {
            Label nameLabel = new Label("Name: " + userProfile.getFullName());
            nameLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");
            
            Label emailLabel = new Label("Email: " + userProfile.getEmail());
            emailLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");
            
            Label phoneLabel = new Label("Phone: " + (userProfile.getPhone() != null ? userProfile.getPhone() : "Not provided"));
            phoneLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");
            
            Label addressLabel = new Label("Address: " + (userProfile.getAddress() != null ? userProfile.getAddress() : "Not provided"));
            addressLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");
            
            Label statusLabel = new Label("Status: " + userProfile.getStatus());
            statusLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #27ae60; -fx-font-weight: bold;");
            
            Label memberSinceLabel = new Label("Member Since: " + 
                (userProfile.getRegistrationDate() != null ? 
                 userProfile.getRegistrationDate().toLocalDate().toString() : "Unknown"));
            memberSinceLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #7f8c8d;");
            
            profileCard.getChildren().addAll(nameLabel, emailLabel, phoneLabel, addressLabel, statusLabel, memberSinceLabel);
        } else {
            Label noProfileLabel = new Label("Profile information not available");
            noProfileLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #e74c3c;");
            profileCard.getChildren().add(noProfileLabel);
        }
        
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button btnEditProfile = new Button("Edit Profile");
        btnEditProfile.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 12 25;");
        btnEditProfile.setOnAction(e -> showAlert("Edit Profile", "Profile editing feature - Coming soon!"));
        
        Button btnBack = new Button("Back to Dashboard");
        btnBack.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 12 25;");
        btnBack.setOnAction(e -> {
            VBox mainMenu = createRoleBasedMainMenu(stage, username, "student");
            Scene scene = new Scene(mainMenu, 920, 580);
            stage.setScene(scene);
            stage.setTitle("Library Management System - STUDENT Dashboard");
        });
        
        buttonBox.getChildren().addAll(btnEditProfile, btnBack);
        
        vbox.getChildren().addAll(title, profileCard, buttonBox);
        vbox.setAlignment(Pos.CENTER);
        
        return vbox;
    }
    
    private Member getUserProfile(String username) {
        // Try different combinations of column names
        String[] sqlVariants = {
            "SELECT id, full_name, email, phone, address, registration_date, status FROM members WHERE full_name LIKE ? OR email LIKE ? LIMIT 1",
            "SELECT id, name as full_name, email, phone, address, registration_date, status FROM members WHERE name LIKE ? OR email LIKE ? LIMIT 1",
            "SELECT id, full_name, email, phone, address, membership_date as registration_date, status FROM members WHERE full_name LIKE ? OR email LIKE ? LIMIT 1",
            "SELECT id, name as full_name, email, phone, address, membership_date as registration_date, status FROM members WHERE name LIKE ? OR email LIKE ? LIMIT 1",
            "SELECT id, full_name, email, phone, address, status FROM members WHERE full_name LIKE ? OR email LIKE ? LIMIT 1",
            "SELECT id, name as full_name, email, phone, address, status FROM members WHERE name LIKE ? OR email LIKE ? LIMIT 1",
            "SELECT member_id as id, full_name, email, phone, address, registration_date, status FROM members WHERE full_name LIKE ? OR email LIKE ? LIMIT 1",
            "SELECT member_id as id, name as full_name, email, phone, address, registration_date, status FROM members WHERE name LIKE ? OR email LIKE ? LIMIT 1"
        };
        
        try (java.sql.Connection conn = DBConnection.getConnection()) {
            
            for (String sql : sqlVariants) {
                try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    
                    pstmt.setString(1, "%" + username + "%");
                    pstmt.setString(2, "%" + username + "%");
                    
                    try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) {
                            java.time.LocalDateTime regDate = null;
                            try {
                                java.sql.Timestamp timestamp = rs.getTimestamp("registration_date");
                                if (timestamp != null) {
                                    regDate = timestamp.toLocalDateTime();
                                }
                            } catch (java.sql.SQLException e) {
                                // registration_date column doesn't exist, that's okay
                            }
                            
                            return new Member(
                                rs.getInt("id"),
                                rs.getString("full_name"),
                                rs.getString("email"),
                                rs.getString("phone"),
                                rs.getString("address"),
                                regDate,
                                rs.getString("status")
                            );
                        }
                    }
                    
                } catch (java.sql.SQLException e) {
                    // Try next variant if this one fails
                    System.out.println("SQL variant failed for user profile: " + e.getMessage());
                    continue;
                }
            }
            
        } catch (java.sql.SQLException e) {
            System.out.println("Database not available, showing sample profile: " + e.getMessage());
        }
        
        // If database lookup failed, return sample data
        return new Member(1, username, username.toLowerCase() + "@email.com", "123-456-7890", 
                        "123 Student Street", java.time.LocalDateTime.now().minusMonths(6), "Active");
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void loadBooksFromDatabase(ObservableList<Book> books) {
        String sql = "SELECT book_id, title, author, isbn, genre, quantity, available FROM books ORDER BY book_id";
        
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
             java.sql.ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Book book = new Book(
                    rs.getInt("book_id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("isbn"),
                    rs.getString("genre"),
                    rs.getInt("quantity"),
                    rs.getInt("available"),
                    null
                );
                books.add(book);
            }
            
        } catch (java.sql.SQLException e) {
            System.out.println("Database not available, showing sample data: " + e.getMessage());
            books.add(new Book(1, "Java Programming", "John Smith", "1234567890", "Programming", 5, 3, null));
            books.add(new Book(2, "Database Design", "Jane Doe", "0987654321", "Technology", 3, 2, null));
            books.add(new Book(3, "Web Development", "Alice Johnson", "1122334455", "Programming", 4, 4, null));
        }
    }
    
    private void showAddBookDialog(Stage parentStage, ObservableList<Book> books, ObservableList<Book> allBooks) {
        Stage dialog = new Stage();
        dialog.setTitle("Add New Book");
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(parentStage);
        
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        Label title = new Label("Add New Book");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        
        TextField txtTitle = new TextField();
        txtTitle.setPromptText("Book Title");
        txtTitle.setPrefWidth(300);
        
        TextField txtAuthor = new TextField();
        txtAuthor.setPromptText("Author Name");
        txtAuthor.setPrefWidth(300);
        
        TextField txtISBN = new TextField();
        txtISBN.setPromptText("ISBN (10 or 13 digits)");
        txtISBN.setPrefWidth(300);
        
        TextField txtGenre = new TextField();
        txtGenre.setPromptText("Genre (optional)");
        txtGenre.setPrefWidth(300);
        
        TextField txtQuantity = new TextField();
        txtQuantity.setPromptText("Total Copies");
        txtQuantity.setPrefWidth(300);
        
        grid.add(new Label("Title *:"), 0, 0);
        grid.add(txtTitle, 1, 0);
        grid.add(new Label("Author *:"), 0, 1);
        grid.add(txtAuthor, 1, 1);
        grid.add(new Label("ISBN *:"), 0, 2);
        grid.add(txtISBN, 1, 2);
        grid.add(new Label("Genre:"), 0, 3);
        grid.add(txtGenre, 1, 3);
        grid.add(new Label("Quantity *:"), 0, 4);
        grid.add(txtQuantity, 1, 4);
        
        HBox buttons = new HBox(15);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        
        Button btnCancel = new Button("Cancel");
        btnCancel.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-padding: 10 20;");
        btnCancel.setOnAction(e -> dialog.close());
        
        Button btnSave = new Button("Save Book");
        btnSave.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        btnSave.setOnAction(e -> {
            if (saveBook(txtTitle.getText(), txtAuthor.getText(), txtISBN.getText(), 
                        txtGenre.getText(), txtQuantity.getText(), books, allBooks)) {
                dialog.close();
            }
        });
        
        buttons.getChildren().addAll(btnCancel, btnSave);
        vbox.getChildren().addAll(title, grid, buttons);
        
        Scene scene = new Scene(vbox, 400, 350);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
    
    private boolean saveBook(String title, String author, String isbn, String genre, String quantityStr,
                           ObservableList<Book> books, ObservableList<Book> allBooks) {
        if (title.trim().isEmpty() || author.trim().isEmpty() || isbn.trim().isEmpty() || quantityStr.trim().isEmpty()) {
            showAlert("Missing Fields", "Title, Author, ISBN, and Quantity are required.");
            return false;
        }
        
        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr.trim());
            if (quantity <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert("Invalid Quantity", "Quantity must be a positive number.");
            return false;
        }
        
        if (!isbn.trim().matches("\\d{10}|\\d{13}")) {
            showAlert("Invalid ISBN", "ISBN must be 10 or 13 digits.");
            return false;
        }
        
        String sql = "INSERT INTO books (title, author, isbn, genre, quantity, available) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, title.trim());
            pstmt.setString(2, author.trim());
            pstmt.setString(3, isbn.trim());
            pstmt.setString(4, genre.trim().isEmpty() ? null : genre.trim());
            pstmt.setInt(5, quantity);
            pstmt.setInt(6, quantity);
            
            int rows = pstmt.executeUpdate();
            
            if (rows > 0) {
                try (java.sql.ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int newId = generatedKeys.getInt(1);
                        Book newBook = new Book(newId, title.trim(), author.trim(), isbn.trim(), 
                                              genre.trim().isEmpty() ? null : genre.trim(), quantity, quantity, null);
                        books.add(newBook);
                        allBooks.add(newBook);
                    }
                }
                showAlert("Success", "Book added successfully!");
                return true;
            } else {
                showAlert("Error", "Failed to add book.");
                return false;
            }
            
        } catch (java.sql.SQLException e) {
            if (e.getMessage().contains("duplicate key") || e.getMessage().contains("unique")) {
                showAlert("Duplicate ISBN", "A book with this ISBN already exists.");
            } else {
                showAlert("Database Error", "Failed to add book: " + e.getMessage());
            }
            return false;
        }
    }
    
    private void showEditBookDialog(Stage parentStage, Book book, ObservableList<Book> books, ObservableList<Book> allBooks) {
        Stage dialog = new Stage();
        dialog.setTitle("Edit Book - " + book.getTitle());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(parentStage);
        
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        Label title = new Label("Edit Book");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        
        TextField txtTitle = new TextField(book.getTitle());
        txtTitle.setPrefWidth(300);
        
        TextField txtAuthor = new TextField(book.getAuthor());
        txtAuthor.setPrefWidth(300);
        
        TextField txtISBN = new TextField(book.getIsbn());
        txtISBN.setPrefWidth(300);
        
        TextField txtGenre = new TextField(book.getGenre() != null ? book.getGenre() : "");
        txtGenre.setPrefWidth(300);
        
        TextField txtQuantity = new TextField(String.valueOf(book.getQuantity()));
        txtQuantity.setPrefWidth(300);
        
        TextField txtAvailable = new TextField(String.valueOf(book.getAvailable()));
        txtAvailable.setPrefWidth(300);
        
        grid.add(new Label("Title *:"), 0, 0);
        grid.add(txtTitle, 1, 0);
        grid.add(new Label("Author *:"), 0, 1);
        grid.add(txtAuthor, 1, 1);
        grid.add(new Label("ISBN *:"), 0, 2);
        grid.add(txtISBN, 1, 2);
        grid.add(new Label("Genre:"), 0, 3);
        grid.add(txtGenre, 1, 3);
        grid.add(new Label("Total Copies *:"), 0, 4);
        grid.add(txtQuantity, 1, 4);
        grid.add(new Label("Available *:"), 0, 5);
        grid.add(txtAvailable, 1, 5);
        
        HBox buttons = new HBox(15);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        
        Button btnCancel = new Button("Cancel");
        btnCancel.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-padding: 10 20;");
        btnCancel.setOnAction(e -> dialog.close());
        
        Button btnUpdate = new Button("Update Book");
        btnUpdate.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        btnUpdate.setOnAction(e -> {
            if (updateBook(book, txtTitle.getText(), txtAuthor.getText(), txtISBN.getText(), 
                          txtGenre.getText(), txtQuantity.getText(), txtAvailable.getText(), books, allBooks)) {
                dialog.close();
            }
        });
        
        buttons.getChildren().addAll(btnCancel, btnUpdate);
        vbox.getChildren().addAll(title, grid, buttons);
        
        Scene scene = new Scene(vbox, 400, 400);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
    
    private boolean updateBook(Book book, String title, String author, String isbn, String genre, 
                             String quantityStr, String availableStr, ObservableList<Book> books, 
                             ObservableList<Book> allBooks) {
        if (title.trim().isEmpty() || author.trim().isEmpty() || isbn.trim().isEmpty() || 
            quantityStr.trim().isEmpty() || availableStr.trim().isEmpty()) {
            showAlert("Missing Fields", "All fields except Genre are required.");
            return false;
        }
        
        int quantity, available;
        try {
            quantity = Integer.parseInt(quantityStr.trim());
            available = Integer.parseInt(availableStr.trim());
            if (quantity <= 0 || available < 0) throw new NumberFormatException();
            if (available > quantity) {
                showAlert("Invalid Values", "Available copies cannot exceed total copies.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Invalid Numbers", "Quantity and Available must be valid numbers.");
            return false;
        }
        
        String sql = "UPDATE books SET title = ?, author = ?, isbn = ?, genre = ?, quantity = ?, available = ? WHERE book_id = ?";
        
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, title.trim());
            pstmt.setString(2, author.trim());
            pstmt.setString(3, isbn.trim());
            pstmt.setString(4, genre.trim().isEmpty() ? null : genre.trim());
            pstmt.setInt(5, quantity);
            pstmt.setInt(6, available);
            pstmt.setInt(7, book.getBookId());
            
            int rows = pstmt.executeUpdate();
            
            if (rows > 0) {
                book.setTitle(title.trim());
                book.setAuthor(author.trim());
                book.setIsbn(isbn.trim());
                book.setGenre(genre.trim().isEmpty() ? null : genre.trim());
                book.setTotalQuantity(quantity);
                book.setAvailableQuantity(available);
                
                books.setAll(books);
                allBooks.setAll(allBooks);
                
                showAlert("Success", "Book updated successfully!");
                return true;
            } else {
                showAlert("Error", "Failed to update book.");
                return false;
            }
            
        } catch (java.sql.SQLException e) {
            showAlert("Database Error", "Failed to update book: " + e.getMessage());
            return false;
        }
    }
    
    private void deleteBook(Book book, ObservableList<Book> books, ObservableList<Book> allBooks) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Delete");
        confirmation.setHeaderText("Delete Book");
        confirmation.setContentText("Are you sure you want to delete: " + book.getTitle() + "?");
        
        if (confirmation.showAndWait().get() == ButtonType.OK) {
            String sql = "DELETE FROM books WHERE book_id = ?";
            
            try (java.sql.Connection conn = DBConnection.getConnection();
                 java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setInt(1, book.getBookId());
                int rows = pstmt.executeUpdate();
                
                if (rows > 0) {
                    books.remove(book);
                    allBooks.remove(book);
                    showAlert("Success", "Book deleted successfully!");
                } else {
                    showAlert("Error", "Failed to delete book.");
                }
                
            } catch (java.sql.SQLException e) {
                showAlert("Database Error", "Failed to delete book: " + e.getMessage());
            }
        }
    }

    // ===== MEMBER MANAGEMENT METHODS =====
    
    private void loadMembersFromDatabase(ObservableList<Member> members) {
        // Try different combinations of column names
        String[] sqlVariants = {
            "SELECT id, full_name, email, phone, address, registration_date, status FROM members ORDER BY id",
            "SELECT id, name as full_name, email, phone, address, registration_date, status FROM members ORDER BY id",
            "SELECT id, full_name, email, phone, address, membership_date as registration_date, status FROM members ORDER BY id",
            "SELECT id, name as full_name, email, phone, address, membership_date as registration_date, status FROM members ORDER BY id",
            "SELECT id, full_name, email, phone, address, status FROM members ORDER BY id",
            "SELECT id, name as full_name, email, phone, address, status FROM members ORDER BY id"
        };
        
        try (java.sql.Connection conn = DBConnection.getConnection()) {
            
            for (String sql : sqlVariants) {
                try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
                     java.sql.ResultSet rs = pstmt.executeQuery()) {
                    
                    while (rs.next()) {
                        java.time.LocalDateTime regDate = null;
                        try {
                            java.sql.Timestamp timestamp = rs.getTimestamp("registration_date");
                            if (timestamp != null) {
                                regDate = timestamp.toLocalDateTime();
                            }
                        } catch (java.sql.SQLException e) {
                            // registration_date column doesn't exist, that's okay
                        }
                        
                        Member member = new Member(
                            rs.getInt("id"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("address"),
                            regDate,
                            rs.getString("status")
                        );
                        members.add(member);
                    }
                    
                    // If we successfully loaded data, break out of the loop
                    if (!members.isEmpty()) {
                        return;
                    }
                    
                } catch (java.sql.SQLException e) {
                    // Try next variant if this one fails
                    continue;
                }
            }
            
        } catch (java.sql.SQLException e) {
            System.out.println("Database not available, showing sample members: " + e.getMessage());
        }
        
        // If all database attempts failed, show sample data
        if (members.isEmpty()) {
            members.add(new Member(1, "John Doe", "john.doe@email.com", "123-456-7890", "123 Main St", 
                                 java.time.LocalDateTime.now(), "Active"));
            members.add(new Member(2, "Jane Smith", "jane.smith@email.com", "098-765-4321", "456 Oak Ave", 
                                 java.time.LocalDateTime.now(), "Active"));
            members.add(new Member(3, "Bob Johnson", "bob.johnson@email.com", "555-123-4567", "789 Pine Rd", 
                                 java.time.LocalDateTime.now(), "Suspended"));
        }
    }
    
    private void showAddMemberDialog(Stage parentStage, ObservableList<Member> members, ObservableList<Member> allMembers) {
        Stage dialog = new Stage();
        dialog.setTitle("Add New Member");
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(parentStage);
        
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        Label title = new Label("Add New Member");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        
        TextField txtName = new TextField();
        txtName.setPromptText("Full Name");
        txtName.setPrefWidth(300);
        
        TextField txtEmail = new TextField();
        txtEmail.setPromptText("Email Address");
        txtEmail.setPrefWidth(300);
        
        TextField txtPhone = new TextField();
        txtPhone.setPromptText("Phone Number");
        txtPhone.setPrefWidth(300);
        
        TextArea txtAddress = new TextArea();
        txtAddress.setPromptText("Address");
        txtAddress.setPrefWidth(300);
        txtAddress.setPrefRowCount(3);
        
        ComboBox<String> cmbStatus = new ComboBox<>();
        cmbStatus.getItems().addAll("Active", "Suspended", "Inactive");
        cmbStatus.setValue("Active");
        cmbStatus.setPrefWidth(300);
        
        grid.add(new Label("Full Name *:"), 0, 0);
        grid.add(txtName, 1, 0);
        grid.add(new Label("Email *:"), 0, 1);
        grid.add(txtEmail, 1, 1);
        grid.add(new Label("Phone:"), 0, 2);
        grid.add(txtPhone, 1, 2);
        grid.add(new Label("Address:"), 0, 3);
        grid.add(txtAddress, 1, 3);
        grid.add(new Label("Status:"), 0, 4);
        grid.add(cmbStatus, 1, 4);
        
        HBox buttons = new HBox(15);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        
        Button btnCancel = new Button("Cancel");
        btnCancel.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-padding: 10 20;");
        btnCancel.setOnAction(e -> dialog.close());
        
        Button btnSave = new Button("Save Member");
        btnSave.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        btnSave.setOnAction(e -> {
            if (saveMember(txtName.getText(), txtEmail.getText(), txtPhone.getText(), 
                          txtAddress.getText(), cmbStatus.getValue(), members, allMembers)) {
                dialog.close();
            }
        });
        
        buttons.getChildren().addAll(btnCancel, btnSave);
        vbox.getChildren().addAll(title, grid, buttons);
        
        Scene scene = new Scene(vbox, 450, 400);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
    
    private boolean saveMember(String name, String email, String phone, String address, String status,
                              ObservableList<Member> members, ObservableList<Member> allMembers) {
        if (name.trim().isEmpty() || email.trim().isEmpty()) {
            showAlert("Missing Fields", "Name and Email are required.");
            return false;
        }
        
        if (!email.trim().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showAlert("Invalid Email", "Please enter a valid email address.");
            return false;
        }
        
        // Try different combinations of column names
        String[] sqlVariants = {
            "INSERT INTO members (full_name, email, phone, address, registration_date, status) VALUES (?, ?, ?, ?, ?, ?)",
            "INSERT INTO members (name, email, phone, address, registration_date, status) VALUES (?, ?, ?, ?, ?, ?)",
            "INSERT INTO members (full_name, email, phone, address, membership_date, status) VALUES (?, ?, ?, ?, ?, ?)",
            "INSERT INTO members (name, email, phone, address, membership_date, status) VALUES (?, ?, ?, ?, ?, ?)",
            "INSERT INTO members (full_name, email, phone, address, status) VALUES (?, ?, ?, ?, ?)",
            "INSERT INTO members (name, email, phone, address, status) VALUES (?, ?, ?, ?, ?)"
        };
        
        try (java.sql.Connection conn = DBConnection.getConnection()) {
            
            for (String sql : sqlVariants) {
                try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                    
                    pstmt.setString(1, name.trim());
                    pstmt.setString(2, email.trim());
                    pstmt.setString(3, phone.trim().isEmpty() ? null : phone.trim());
                    pstmt.setString(4, address.trim().isEmpty() ? null : address.trim());
                    
                    // Check if this SQL variant includes a date column
                    if (sql.contains("registration_date") || sql.contains("membership_date")) {
                        pstmt.setTimestamp(5, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()));
                        pstmt.setString(6, status);
                    } else {
                        pstmt.setString(5, status);
                    }
                    
                    int rows = pstmt.executeUpdate();
                    
                    if (rows > 0) {
                        try (java.sql.ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                            if (generatedKeys.next()) {
                                int newId = generatedKeys.getInt(1);
                                Member newMember = new Member(newId, name.trim(), email.trim(), 
                                                            phone.trim().isEmpty() ? null : phone.trim(),
                                                            address.trim().isEmpty() ? null : address.trim(),
                                                            java.time.LocalDateTime.now(), status);
                                members.add(newMember);
                                allMembers.add(newMember);
                            }
                        }
                        showAlert("Success", "Member added successfully!");
                        return true;
                    }
                    
                } catch (java.sql.SQLException e) {
                    // Try next variant if this one fails
                    continue;
                }
            }
            
            // If all variants failed
            showAlert("Database Error", "Failed to add member. Please check database schema.");
            return false;
            
        } catch (java.sql.SQLException e) {
            if (e.getMessage().contains("duplicate key") || e.getMessage().contains("unique")) {
                showAlert("Duplicate Email", "A member with this email already exists.");
            } else {
                showAlert("Database Error", "Failed to add member: " + e.getMessage());
            }
            return false;
        }
    }
    
    private void showEditMemberDialog(Stage parentStage, Member member, ObservableList<Member> members, ObservableList<Member> allMembers) {
        Stage dialog = new Stage();
        dialog.setTitle("Edit Member - " + member.getFullName());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(parentStage);
        
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        Label title = new Label("Edit Member");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        
        TextField txtName = new TextField(member.getFullName());
        txtName.setPrefWidth(300);
        
        TextField txtEmail = new TextField(member.getEmail());
        txtEmail.setPrefWidth(300);
        
        TextField txtPhone = new TextField(member.getPhone() != null ? member.getPhone() : "");
        txtPhone.setPrefWidth(300);
        
        TextArea txtAddress = new TextArea(member.getAddress() != null ? member.getAddress() : "");
        txtAddress.setPrefWidth(300);
        txtAddress.setPrefRowCount(3);
        
        ComboBox<String> cmbStatus = new ComboBox<>();
        cmbStatus.getItems().addAll("Active", "Suspended", "Inactive");
        cmbStatus.setValue(member.getStatus());
        cmbStatus.setPrefWidth(300);
        
        grid.add(new Label("Full Name *:"), 0, 0);
        grid.add(txtName, 1, 0);
        grid.add(new Label("Email *:"), 0, 1);
        grid.add(txtEmail, 1, 1);
        grid.add(new Label("Phone:"), 0, 2);
        grid.add(txtPhone, 1, 2);
        grid.add(new Label("Address:"), 0, 3);
        grid.add(txtAddress, 1, 3);
        grid.add(new Label("Status:"), 0, 4);
        grid.add(cmbStatus, 1, 4);
        
        HBox buttons = new HBox(15);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        
        Button btnCancel = new Button("Cancel");
        btnCancel.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-padding: 10 20;");
        btnCancel.setOnAction(e -> dialog.close());
        
        Button btnUpdate = new Button("Update Member");
        btnUpdate.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        btnUpdate.setOnAction(e -> {
            if (updateMember(member, txtName.getText(), txtEmail.getText(), txtPhone.getText(), 
                           txtAddress.getText(), cmbStatus.getValue(), members, allMembers)) {
                dialog.close();
            }
        });
        
        buttons.getChildren().addAll(btnCancel, btnUpdate);
        vbox.getChildren().addAll(title, grid, buttons);
        
        Scene scene = new Scene(vbox, 450, 400);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
    
    private boolean updateMember(Member member, String name, String email, String phone, String address, String status,
                               ObservableList<Member> members, ObservableList<Member> allMembers) {
        if (name.trim().isEmpty() || email.trim().isEmpty()) {
            showAlert("Missing Fields", "Name and Email are required.");
            return false;
        }
        
        if (!email.trim().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showAlert("Invalid Email", "Please enter a valid email address.");
            return false;
        }
        
        // Try different combinations of column names
        String[] sqlVariants = {
            "UPDATE members SET full_name = ?, email = ?, phone = ?, address = ?, status = ? WHERE id = ?",
            "UPDATE members SET name = ?, email = ?, phone = ?, address = ?, status = ? WHERE id = ?",
            "UPDATE members SET full_name = ?, email = ?, phone = ?, address = ?, status = ? WHERE member_id = ?",
            "UPDATE members SET name = ?, email = ?, phone = ?, address = ?, status = ? WHERE member_id = ?"
        };
        
        try (java.sql.Connection conn = DBConnection.getConnection()) {
            
            for (String sql : sqlVariants) {
                try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    
                    pstmt.setString(1, name.trim());
                    pstmt.setString(2, email.trim());
                    pstmt.setString(3, phone.trim().isEmpty() ? null : phone.trim());
                    pstmt.setString(4, address.trim().isEmpty() ? null : address.trim());
                    pstmt.setString(5, status);
                    pstmt.setInt(6, member.getId());
                    
                    int rows = pstmt.executeUpdate();
                    
                    if (rows > 0) {
                        member.setFullName(name.trim());
                        member.setEmail(email.trim());
                        member.setPhone(phone.trim().isEmpty() ? null : phone.trim());
                        member.setAddress(address.trim().isEmpty() ? null : address.trim());
                        member.setStatus(status);
                        
                        members.setAll(members);
                        allMembers.setAll(allMembers);
                        
                        showAlert("Success", "Member updated successfully!");
                        return true;
                    }
                    
                } catch (java.sql.SQLException e) {
                    // Try next variant if this one fails
                    System.out.println("SQL variant failed: " + sql + " - " + e.getMessage());
                    continue;
                }
            }
            
            // If all variants failed
            showAlert("Database Error", "Failed to update member. Please check database schema or member ID: " + member.getId());
            return false;
            
        } catch (java.sql.SQLException e) {
            showAlert("Database Error", "Failed to update member: " + e.getMessage());
            return false;
        }
    }
    
    private void deleteMember(Member member, ObservableList<Member> members, ObservableList<Member> allMembers) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Delete");
        confirmation.setHeaderText("Delete Member");
        confirmation.setContentText("Are you sure you want to delete: " + member.getFullName() + "?");
        
        if (confirmation.showAndWait().get() == ButtonType.OK) {
            // Try different possible primary key column names
            String[] sqlVariants = {
                "DELETE FROM members WHERE id = ?",
                "DELETE FROM members WHERE member_id = ?"
            };
            
            try (java.sql.Connection conn = DBConnection.getConnection()) {
                
                for (String sql : sqlVariants) {
                    try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
                        
                        pstmt.setInt(1, member.getId());
                        int rows = pstmt.executeUpdate();
                        
                        if (rows > 0) {
                            members.remove(member);
                            allMembers.remove(member);
                            showAlert("Success", "Member deleted successfully!");
                            return;
                        }
                        
                    } catch (java.sql.SQLException e) {
                        // Try next variant if this one fails
                        continue;
                    }
                }
                
                // If all variants failed
                showAlert("Error", "Failed to delete member. Member may not exist or may be referenced by other records.");
                
            } catch (java.sql.SQLException e) {
                if (e.getMessage().contains("foreign key") || e.getMessage().contains("constraint")) {
                    showAlert("Cannot Delete", "Cannot delete member. This member has active transactions or is referenced by other records.");
                } else {
                    showAlert("Database Error", "Failed to delete member: " + e.getMessage());
                }
            }
        }
    }
    
    // ===== USER MANAGEMENT METHODS =====
    
    private void loadUsersFromDatabase(ObservableList<User> users) {
        String sql = "SELECT user_id, username, password, role, created_at FROM users ORDER BY user_id";
        
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
             java.sql.ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                User user = new User(
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("role"),
                    rs.getTimestamp("created_at") != null ? 
                        rs.getTimestamp("created_at").toLocalDateTime() : null
                );
                user.setCreatedAt(rs.getTimestamp("created_at").toString());
                users.add(user);
            }
            
        } catch (java.sql.SQLException e) {
            System.out.println("Database not available, showing sample users: " + e.getMessage());
            users.add(new User(1, "admin", "admin123", "admin", java.time.LocalDateTime.now()));
            users.add(new User(2, "librarian", "libpass123", "librarian", java.time.LocalDateTime.now()));
            users.add(new User(3, "student", "studpass123", "student", java.time.LocalDateTime.now()));
        }
    }
    
    private void showAddUserDialog(Stage parentStage, ObservableList<User> users) {
        Stage dialog = new Stage();
        dialog.setTitle("Add New User");
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(parentStage);
        
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        Label title = new Label("Add New User");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        
        TextField txtUsername = new TextField();
        txtUsername.setPromptText("Username");
        txtUsername.setPrefWidth(300);
        
        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Password");
        txtPassword.setPrefWidth(300);
        
        ComboBox<String> cmbRole = new ComboBox<>();
        cmbRole.getItems().addAll("admin", "librarian", "student");
        cmbRole.setValue("student");
        cmbRole.setPrefWidth(300);
        
        grid.add(new Label("Username *:"), 0, 0);
        grid.add(txtUsername, 1, 0);
        grid.add(new Label("Password *:"), 0, 1);
        grid.add(txtPassword, 1, 1);
        grid.add(new Label("Role *:"), 0, 2);
        grid.add(cmbRole, 1, 2);
        
        HBox buttons = new HBox(15);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        
        Button btnCancel = new Button("Cancel");
        btnCancel.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-padding: 10 20;");
        btnCancel.setOnAction(e -> dialog.close());
        
        Button btnSave = new Button("Save User");
        btnSave.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        btnSave.setOnAction(e -> {
            if (saveUser(txtUsername.getText(), txtPassword.getText(), cmbRole.getValue(), users)) {
                dialog.close();
            }
        });
        
        buttons.getChildren().addAll(btnCancel, btnSave);
        vbox.getChildren().addAll(title, grid, buttons);
        
        Scene scene = new Scene(vbox, 400, 300);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
    
    private boolean saveUser(String username, String password, String role, ObservableList<User> users) {
        if (username.trim().isEmpty() || password.trim().isEmpty()) {
            showAlert("Missing Fields", "Username and Password are required.");
            return false;
        }
        
        if (username.trim().length() < 3) {
            showAlert("Invalid Username", "Username must be at least 3 characters long.");
            return false;
        }
        
        if (password.trim().length() < 6) {
            showAlert("Invalid Password", "Password must be at least 6 characters long.");
            return false;
        }
        
        String sql = "INSERT INTO users (username, password, role, created_at) VALUES (?, ?, ?, ?)";
        
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, username.trim());
            pstmt.setString(2, password.trim());
            pstmt.setString(3, role);
            pstmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()));
            
            int rows = pstmt.executeUpdate();
            
            if (rows > 0) {
                try (java.sql.ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int newId = generatedKeys.getInt(1);
                        User newUser = new User(newId, username.trim(), password.trim(), role, java.time.LocalDateTime.now());
                        newUser.setCreatedAt(java.time.LocalDateTime.now().toString());
                        users.add(newUser);
                    }
                }
                showAlert("Success", "User added successfully!");
                return true;
            } else {
                showAlert("Error", "Failed to add user.");
                return false;
            }
            
        } catch (java.sql.SQLException e) {
            if (e.getMessage().contains("duplicate key") || e.getMessage().contains("unique")) {
                showAlert("Duplicate Username", "A user with this username already exists.");
            } else {
                showAlert("Database Error", "Failed to add user: " + e.getMessage());
            }
            return false;
        }
    }
    
    private void showEditUserDialog(Stage parentStage, User user, ObservableList<User> users) {
        Stage dialog = new Stage();
        dialog.setTitle("Edit User - " + user.getUsername());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(parentStage);
        
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        Label title = new Label("Edit User Role");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        
        TextField txtUsername = new TextField(user.getUsername());
        txtUsername.setDisable(true);
        txtUsername.setPrefWidth(300);
        
        ComboBox<String> cmbRole = new ComboBox<>();
        cmbRole.getItems().addAll("admin", "librarian", "student");
        cmbRole.setValue(user.getRole());
        cmbRole.setPrefWidth(300);
        
        grid.add(new Label("Username:"), 0, 0);
        grid.add(txtUsername, 1, 0);
        grid.add(new Label("Role *:"), 0, 1);
        grid.add(cmbRole, 1, 1);
        
        HBox buttons = new HBox(15);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        
        Button btnCancel = new Button("Cancel");
        btnCancel.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-padding: 10 20;");
        btnCancel.setOnAction(e -> dialog.close());
        
        Button btnUpdate = new Button("Update Role");
        btnUpdate.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        btnUpdate.setOnAction(e -> {
            if (updateUserRole(user, cmbRole.getValue(), users)) {
                dialog.close();
            }
        });
        
        buttons.getChildren().addAll(btnCancel, btnUpdate);
        vbox.getChildren().addAll(title, grid, buttons);
        
        Scene scene = new Scene(vbox, 400, 250);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
    
    private boolean updateUserRole(User user, String newRole, ObservableList<User> users) {
        String sql = "UPDATE users SET role = ? WHERE user_id = ?";
        
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newRole);
            pstmt.setInt(2, user.getUserId());
            
            int rows = pstmt.executeUpdate();
            
            if (rows > 0) {
                user.setRole(newRole);
                users.setAll(users);
                showAlert("Success", "User role updated successfully!");
                return true;
            } else {
                showAlert("Error", "Failed to update user role.");
                return false;
            }
            
        } catch (java.sql.SQLException e) {
            showAlert("Database Error", "Failed to update user: " + e.getMessage());
            return false;
        }
    }
    
    private void deleteUser(User user, ObservableList<User> users) {
        if ("admin".equals(user.getRole()) && users.stream().filter(u -> "admin".equals(u.getRole())).count() <= 1) {
            showAlert("Cannot Delete", "Cannot delete the last admin user.");
            return;
        }
        
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Delete");
        confirmation.setHeaderText("Delete User");
        confirmation.setContentText("Are you sure you want to delete user: " + user.getUsername() + "?");
        
        if (confirmation.showAndWait().get() == ButtonType.OK) {
            String sql = "DELETE FROM users WHERE user_id = ?";
            
            try (java.sql.Connection conn = DBConnection.getConnection();
                 java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setInt(1, user.getUserId());
                int rows = pstmt.executeUpdate();
                
                if (rows > 0) {
                    users.remove(user);
                    showAlert("Success", "User deleted successfully!");
                } else {
                    showAlert("Error", "Failed to delete user.");
                }
                
            } catch (java.sql.SQLException e) {
                showAlert("Database Error", "Failed to delete user: " + e.getMessage());
            }
        }
    }
    
    // ===== TRANSACTION MANAGEMENT METHODS =====
    
    private void loadTransactionsFromDatabase(ObservableList<Transaction> transactions) {
        String sql = "SELECT t.transaction_id, t.book_id, t.member_id, b.title as book_title, " +
                    "m.full_name as member_name, t.issue_date, t.due_date, t.return_date, t.status " +
                    "FROM transactions t " +
                    "JOIN books b ON t.book_id = b.book_id " +
                    "JOIN members m ON t.member_id = m.id " +
                    "ORDER BY t.transaction_id DESC";
        
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
             java.sql.ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Transaction transaction = new Transaction(
                    rs.getInt("transaction_id"),
                    rs.getInt("book_id"),
                    rs.getInt("member_id"),
                    rs.getString("book_title"),
                    rs.getString("member_name"),
                    rs.getTimestamp("issue_date") != null ? rs.getTimestamp("issue_date").toLocalDateTime() : null,
                    rs.getTimestamp("due_date") != null ? rs.getTimestamp("due_date").toLocalDateTime() : null,
                    rs.getTimestamp("return_date") != null ? rs.getTimestamp("return_date").toLocalDateTime() : null,
                    rs.getString("status")
                );
                transactions.add(transaction);
            }
            
        } catch (java.sql.SQLException e) {
            System.out.println("Database not available, showing sample transactions: " + e.getMessage());
            transactions.add(new Transaction(1, 1, 1, "Java Programming", "John Doe", 
                                           java.time.LocalDateTime.now().minusDays(5),
                                           java.time.LocalDateTime.now().plusDays(9), null, "issued"));
            transactions.add(new Transaction(2, 2, 2, "Database Design", "Jane Smith", 
                                           java.time.LocalDateTime.now().minusDays(10),
                                           java.time.LocalDateTime.now().minusDays(3), 
                                           java.time.LocalDateTime.now().minusDays(1), "returned"));
        }
    }
    
    private void showBorrowBookDialog(Stage parentStage, ObservableList<Transaction> transactions) {
        Stage dialog = new Stage();
        dialog.setTitle("Borrow Book");
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(parentStage);
        
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        Label title = new Label("Borrow Book");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        
        ComboBox<Member> cmbMember = new ComboBox<>();
        cmbMember.setPrefWidth(300);
        loadMembersForComboBox(cmbMember);
        
        ComboBox<Book> cmbBook = new ComboBox<>();
        cmbBook.setPrefWidth(300);
        loadAvailableBooksForComboBox(cmbBook);
        
        DatePicker dateDue = new DatePicker();
        dateDue.setValue(java.time.LocalDate.now().plusDays(14));
        dateDue.setPrefWidth(300);
        
        grid.add(new Label("Member *:"), 0, 0);
        grid.add(cmbMember, 1, 0);
        grid.add(new Label("Book *:"), 0, 1);
        grid.add(cmbBook, 1, 1);
        grid.add(new Label("Due Date *:"), 0, 2);
        grid.add(dateDue, 1, 2);
        
        HBox buttons = new HBox(15);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        
        Button btnCancel = new Button("Cancel");
        btnCancel.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-padding: 10 20;");
        btnCancel.setOnAction(e -> dialog.close());
        
        Button btnBorrow = new Button("Borrow Book");
        btnBorrow.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        btnBorrow.setOnAction(e -> {
            if (borrowBook(cmbMember.getValue(), cmbBook.getValue(), dateDue.getValue(), transactions)) {
                dialog.close();
            }
        });
        
        buttons.getChildren().addAll(btnCancel, btnBorrow);
        vbox.getChildren().addAll(title, grid, buttons);
        
        Scene scene = new Scene(vbox, 450, 300);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
    
    private void loadMembersForComboBox(ComboBox<Member> comboBox) {
        ObservableList<Member> members = FXCollections.observableArrayList();
        loadMembersFromDatabase(members);
        comboBox.setItems(members.filtered(m -> "Active".equals(m.getStatus())));
    }
    
    private void loadAvailableBooksForComboBox(ComboBox<Book> comboBox) {
        ObservableList<Book> books = FXCollections.observableArrayList();
        loadBooksFromDatabase(books);
        comboBox.setItems(books.filtered(b -> b.getAvailable() > 0));
    }
    
    private boolean borrowBook(Member member, Book book, java.time.LocalDate dueDate, ObservableList<Transaction> transactions) {
        if (member == null || book == null || dueDate == null) {
            showAlert("Missing Selection", "Please select member, book, and due date.");
            return false;
        }
        
        if (dueDate.isBefore(java.time.LocalDate.now())) {
            showAlert("Invalid Date", "Due date cannot be in the past.");
            return false;
        }
        
        String sql = "INSERT INTO transactions (book_id, member_id, issue_date, due_date, status) VALUES (?, ?, ?, ?, ?)";
        String updateBookSql = "UPDATE books SET available = available - 1 WHERE book_id = ? AND available > 0";
        
        try (java.sql.Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);
                 java.sql.PreparedStatement updatePstmt = conn.prepareStatement(updateBookSql)) {
                
                pstmt.setInt(1, book.getBookId());
                pstmt.setInt(2, member.getId());
                pstmt.setTimestamp(3, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()));
                pstmt.setTimestamp(4, java.sql.Timestamp.valueOf(dueDate.atStartOfDay()));
                pstmt.setString(5, "issued");
                
                updatePstmt.setInt(1, book.getBookId());
                
                int transactionRows = pstmt.executeUpdate();
                int bookRows = updatePstmt.executeUpdate();
                
                if (transactionRows > 0 && bookRows > 0) {
                    try (java.sql.ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            int newId = generatedKeys.getInt(1);
                            Transaction newTransaction = new Transaction(newId, book.getBookId(), member.getId(),
                                                                       book.getTitle(), member.getFullName(),
                                                                       java.time.LocalDateTime.now(),
                                                                       dueDate.atStartOfDay(), null, "issued");
                            transactions.add(0, newTransaction);
                        }
                    }
                    conn.commit();
                    showAlert("Success", "Book borrowed successfully!");
                    return true;
                } else {
                    conn.rollback();
                    showAlert("Error", "Failed to borrow book. Book may not be available.");
                    return false;
                }
                
            } catch (java.sql.SQLException e) {
                conn.rollback();
                throw e;
            }
            
        } catch (java.sql.SQLException e) {
            showAlert("Database Error", "Failed to borrow book: " + e.getMessage());
            return false;
        }
    }
    
    private void returnBook(Transaction transaction, ObservableList<Transaction> transactions) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Return");
        confirmation.setHeaderText("Return Book");
        confirmation.setContentText("Confirm return of: " + transaction.getBookTitle() + 
                                   " by " + transaction.getMemberName() + "?");
        
        if (confirmation.showAndWait().get() == ButtonType.OK) {
            String sql = "UPDATE transactions SET return_date = ?, status = ? WHERE transaction_id = ?";
            String updateBookSql = "UPDATE books SET available = available + 1 WHERE book_id = ?";
            
            try (java.sql.Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false);
                
                try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
                     java.sql.PreparedStatement updatePstmt = conn.prepareStatement(updateBookSql)) {
                    
                    pstmt.setTimestamp(1, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()));
                    pstmt.setString(2, "returned");
                    pstmt.setInt(3, transaction.getTransactionId());
                    
                    updatePstmt.setInt(1, transaction.getBookId());
                    
                    int transactionRows = pstmt.executeUpdate();
                    int bookRows = updatePstmt.executeUpdate();
                    
                    if (transactionRows > 0 && bookRows > 0) {
                        transaction.setReturnDate(java.time.LocalDateTime.now());
                        transaction.setStatus("returned");
                        transactions.setAll(transactions);
                        
                        conn.commit();
                        showAlert("Success", "Book returned successfully!");
                    } else {
                        conn.rollback();
                        showAlert("Error", "Failed to return book.");
                    }
                    
                } catch (java.sql.SQLException e) {
                    conn.rollback();
                    throw e;
                }
                
            } catch (java.sql.SQLException e) {
                showAlert("Database Error", "Failed to return book: " + e.getMessage());
            }
        }
    }

    // ===== REPORTS & ANALYTICS METHODS =====
    
    private void openReportsAndAnalytics(Stage stage, String userRole) {
        try {
            VBox reportsScreen = createReportsScreen(stage, userRole);
            Scene scene = new Scene(reportsScreen, 980, 620);
            stage.setScene(scene);
            stage.setTitle("Reports & Analytics - ADMIN");
        } catch (Exception ex) {
            System.err.println("Error loading Reports screen: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private VBox createReportsScreen(Stage stage, String userRole) {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(30));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        Label title = new Label("Reports & Analytics Dashboard");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        title.setAlignment(Pos.CENTER);
        
        // Statistics Cards
        HBox statsBox = new HBox(20);
        statsBox.setAlignment(Pos.CENTER);
        
        VBox totalBooksCard = createStatCard("Total Books", getTotalBooks(), "#3498db");
        VBox totalMembersCard = createStatCard("Total Members", getTotalMembers(), "#27ae60");
        VBox activeTransactionsCard = createStatCard("Active Loans", getActiveTransactions(), "#f39c12");
        VBox overdueCard = createStatCard("Overdue Books", getOverdueBooks(), "#e74c3c");
        
        statsBox.getChildren().addAll(totalBooksCard, totalMembersCard, activeTransactionsCard, overdueCard);
        
        // Recent Activity Section
        Label recentLabel = new Label("Recent Activity");
        recentLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        TableView<Transaction> recentTable = new TableView<>();
        recentTable.setStyle("-fx-border-color: #bdc3c7;");
        recentTable.setPrefHeight(300);
        
        TableColumn<Transaction, String> colMember = new TableColumn<>("Member");
        colMember.setPrefWidth(200);
        colMember.setCellValueFactory(new PropertyValueFactory<>("memberName"));
        
        TableColumn<Transaction, String> colBook = new TableColumn<>("Book");
        colBook.setPrefWidth(300);
        colBook.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        
        TableColumn<Transaction, String> colDate = new TableColumn<>("Date");
        colDate.setPrefWidth(120);
        colDate.setCellValueFactory(new PropertyValueFactory<>("issueDateString"));
        
        TableColumn<Transaction, String> colStatus = new TableColumn<>("Status");
        colStatus.setPrefWidth(100);
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        recentTable.getColumns().addAll(colMember, colBook, colDate, colStatus);
        
        ObservableList<Transaction> recentTransactions = FXCollections.observableArrayList();
        loadRecentTransactions(recentTransactions);
        recentTable.setItems(recentTransactions);
        
        // Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button btnRefresh = new Button("Refresh Data");
        btnRefresh.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 12 25;");
        btnRefresh.setOnAction(e -> {
            // Refresh all data
            recentTransactions.clear();
            loadRecentTransactions(recentTransactions);
            // Update stat cards
            totalBooksCard.getChildren().set(1, createStatValue(getTotalBooks()));
            totalMembersCard.getChildren().set(1, createStatValue(getTotalMembers()));
            activeTransactionsCard.getChildren().set(1, createStatValue(getActiveTransactions()));
            overdueCard.getChildren().set(1, createStatValue(getOverdueBooks()));
        });
        
        Button btnExport = new Button("Export Report");
        btnExport.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 12 25;");
        btnExport.setOnAction(e -> showAlert("Export", "Export functionality - Coming soon!"));
        
        Button btnBack = new Button("Back to Dashboard");
        btnBack.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 12 25;");
        btnBack.setOnAction(e -> {
            VBox mainMenu = createRoleBasedMainMenu(stage, "Admin", userRole);
            Scene scene = new Scene(mainMenu, 920, 580);
            stage.setScene(scene);
            stage.setTitle("Library Management System - ADMIN Dashboard");
        });
        
        buttonBox.getChildren().addAll(btnRefresh, btnExport, btnBack);
        
        vbox.getChildren().addAll(title, statsBox, recentLabel, recentTable, buttonBox);
        
        return vbox;
    }
    
    private VBox createStatCard(String title, String value, String color) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 0);");
        card.setPrefWidth(200);
        card.setAlignment(Pos.CENTER);
        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");
        
        Label valueLabel = createStatValue(value);
        valueLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        
        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }
    
    private Label createStatValue(String value) {
        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold;");
        return valueLabel;
    }
    
    private String getTotalBooks() {
        String sql = "SELECT COUNT(*) FROM books";
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
             java.sql.ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return String.valueOf(rs.getInt(1));
            }
        } catch (java.sql.SQLException e) {
            System.out.println("Database not available for stats: " + e.getMessage());
        }
        return "15"; // Sample data
    }
    
    private String getTotalMembers() {
        String sql = "SELECT COUNT(*) FROM members";
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
             java.sql.ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return String.valueOf(rs.getInt(1));
            }
        } catch (java.sql.SQLException e) {
            System.out.println("Database not available for stats: " + e.getMessage());
        }
        return "8"; // Sample data
    }
    
    private String getActiveTransactions() {
        String sql = "SELECT COUNT(*) FROM transactions WHERE status = 'issued'";
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
             java.sql.ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return String.valueOf(rs.getInt(1));
            }
        } catch (java.sql.SQLException e) {
            System.out.println("Database not available for stats: " + e.getMessage());
        }
        return "5"; // Sample data
    }
    
    private String getOverdueBooks() {
        String sql = "SELECT COUNT(*) FROM transactions WHERE status = 'issued' AND due_date < CURRENT_TIMESTAMP";
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
             java.sql.ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return String.valueOf(rs.getInt(1));
            }
        } catch (java.sql.SQLException e) {
            System.out.println("Database not available for stats: " + e.getMessage());
        }
        return "2"; // Sample data
    }
    
    private void loadRecentTransactions(ObservableList<Transaction> transactions) {
        String sql = "SELECT t.transaction_id, t.book_id, t.member_id, b.title as book_title, " +
                    "m.full_name as member_name, t.issue_date, t.due_date, t.return_date, t.status " +
                    "FROM transactions t " +
                    "JOIN books b ON t.book_id = b.book_id " +
                    "JOIN members m ON t.member_id = m.id " +
                    "ORDER BY t.transaction_id DESC LIMIT 10";
        
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
             java.sql.ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Transaction transaction = new Transaction(
                    rs.getInt("transaction_id"),
                    rs.getInt("book_id"),
                    rs.getInt("member_id"),
                    rs.getString("book_title"),
                    rs.getString("member_name"),
                    rs.getTimestamp("issue_date") != null ? rs.getTimestamp("issue_date").toLocalDateTime() : null,
                    rs.getTimestamp("due_date") != null ? rs.getTimestamp("due_date").toLocalDateTime() : null,
                    rs.getTimestamp("return_date") != null ? rs.getTimestamp("return_date").toLocalDateTime() : null,
                    rs.getString("status")
                );
                transactions.add(transaction);
            }
            
        } catch (java.sql.SQLException e) {
            System.out.println("Database not available, showing sample recent transactions: " + e.getMessage());
            transactions.add(new Transaction(1, 1, 1, "Java Programming", "John Doe", 
                                           java.time.LocalDateTime.now().minusDays(1),
                                           java.time.LocalDateTime.now().plusDays(13), null, "issued"));
            transactions.add(new Transaction(2, 2, 2, "Database Design", "Jane Smith", 
                                           java.time.LocalDateTime.now().minusDays(2),
                                           java.time.LocalDateTime.now().plusDays(12), null, "issued"));
        }
    }

    private void openMyReservations(Stage stage, String username) {
        try {
            VBox reservationsScreen = createMyReservationsScreen(stage, username);
            Scene scene = new Scene(reservationsScreen, 980, 620);
            stage.setScene(scene);
            stage.setTitle("My Reservations - " + username);
        } catch (Exception ex) {
            System.err.println("Error loading My Reservations screen: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private VBox createMyReservationsScreen(Stage stage, String username) {
        VBox vbox = new VBox(15);
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setStyle("-fx-background-color: #f39c12;");
        
        Label title = new Label("My Reservations - " + username);
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button btnRefresh = new Button("Refresh");
        btnRefresh.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        Button btnBack = new Button("Back");
        btnBack.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        
        header.getChildren().addAll(title, spacer, btnRefresh, btnBack);
        
        TableView<Transaction> table = new TableView<>();
        table.setStyle("-fx-border-color: #bdc3c7;");
        
        TableColumn<Transaction, String> colBook = new TableColumn<>("Book Title");
        colBook.setPrefWidth(350);
        colBook.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        
        TableColumn<Transaction, String> colReserveDate = new TableColumn<>("Reserved Date");
        colReserveDate.setPrefWidth(150);
        colReserveDate.setCellValueFactory(new PropertyValueFactory<>("issueDateString"));
        
        TableColumn<Transaction, String> colPickupBy = new TableColumn<>("Pickup By");
        colPickupBy.setPrefWidth(150);
        colPickupBy.setCellValueFactory(new PropertyValueFactory<>("dueDateString"));
        
        TableColumn<Transaction, String> colStatus = new TableColumn<>("Status");
        colStatus.setPrefWidth(120);
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        table.getColumns().addAll(colBook, colReserveDate, colPickupBy, colStatus);
        
        ObservableList<Transaction> myReservations = FXCollections.observableArrayList();
        table.setItems(myReservations);
        loadMyReservations(myReservations, username);
        
        HBox actions = new HBox(15);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setPadding(new Insets(15, 25, 15, 25));
        
        Button btnCancel = new Button("Cancel Reservation");
        btnCancel.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20;");
        btnCancel.setOnAction(e -> {
            Transaction selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("No Selection", "Please select a reservation to cancel");
            } else if (!"reserved".equals(selected.getStatus())) {
                showAlert("Cannot Cancel", "This reservation cannot be cancelled");
            } else {
                cancelReservation(selected, myReservations);
            }
        });
        
        actions.getChildren().add(btnCancel);
        
        btnBack.setOnAction(e -> {
            VBox mainMenu = createRoleBasedMainMenu(stage, username, "student");
            Scene scene = new Scene(mainMenu, 920, 580);
            stage.setScene(scene);
            stage.setTitle("Library Management System - STUDENT Dashboard");
        });
        
        btnRefresh.setOnAction(e -> {
            myReservations.clear();
            loadMyReservations(myReservations, username);
        });
        
        vbox.getChildren().addAll(header, table, actions);
        VBox.setVgrow(table, Priority.ALWAYS);
        
        return vbox;
    }
    
    private void loadMyReservations(ObservableList<Transaction> transactions, String username) {
        // Try different combinations of column names for members table
        String[] sqlVariants = {
            "SELECT t.transaction_id, t.book_id, t.member_id, b.title as book_title, " +
            "m.full_name as member_name, t.issue_date, t.due_date, t.return_date, t.status " +
            "FROM transactions t " +
            "JOIN books b ON t.book_id = b.book_id " +
            "JOIN members m ON t.member_id = m.id " +
            "WHERE (m.full_name LIKE ? OR m.email LIKE ?) AND t.status = 'reserved' " +
            "ORDER BY t.transaction_id DESC",
            
            "SELECT t.transaction_id, t.book_id, t.member_id, b.title as book_title, " +
            "m.name as member_name, t.issue_date, t.due_date, t.return_date, t.status " +
            "FROM transactions t " +
            "JOIN books b ON t.book_id = b.book_id " +
            "JOIN members m ON t.member_id = m.id " +
            "WHERE (m.name LIKE ? OR m.email LIKE ?) AND t.status = 'reserved' " +
            "ORDER BY t.transaction_id DESC"
        };
        
        try (java.sql.Connection conn = DBConnection.getConnection()) {
            
            for (String sql : sqlVariants) {
                try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    
                    pstmt.setString(1, "%" + username + "%");
                    pstmt.setString(2, "%" + username + "%");
                    
                    try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                        while (rs.next()) {
                            Transaction transaction = new Transaction(
                                rs.getInt("transaction_id"),
                                rs.getInt("book_id"),
                                rs.getInt("member_id"),
                                rs.getString("book_title"),
                                rs.getString("member_name"),
                                rs.getTimestamp("issue_date") != null ? rs.getTimestamp("issue_date").toLocalDateTime() : null,
                                rs.getTimestamp("due_date") != null ? rs.getTimestamp("due_date").toLocalDateTime() : null,
                                rs.getTimestamp("return_date") != null ? rs.getTimestamp("return_date").toLocalDateTime() : null,
                                rs.getString("status")
                            );
                            transactions.add(transaction);
                        }
                    }
                    
                    // If we successfully loaded data, break out of the loop
                    if (!transactions.isEmpty()) {
                        return;
                    }
                    
                } catch (java.sql.SQLException e) {
                    // Try next variant if this one fails
                    System.out.println("SQL variant failed for reservations: " + e.getMessage());
                    continue;
                }
            }
            
        } catch (java.sql.SQLException e) {
            System.out.println("Database not available, showing sample reservations: " + e.getMessage());
        }
        
        // If all database attempts failed, show sample data
        if (transactions.isEmpty()) {
            transactions.add(new Transaction(1, 1, 1, "Advanced Java Programming", username, 
                                           java.time.LocalDateTime.now().minusDays(1),
                                           java.time.LocalDateTime.now().plusDays(2), null, "reserved"));
        }
    }
    
    private void cancelReservation(Transaction reservation, ObservableList<Transaction> reservations) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Cancel Reservation");
        confirmation.setHeaderText("Cancel Book Reservation");
        confirmation.setContentText("Are you sure you want to cancel your reservation for: " + reservation.getBookTitle() + "?");
        
        if (confirmation.showAndWait().get() == ButtonType.OK) {
            String sql = "DELETE FROM transactions WHERE transaction_id = ? AND status = 'reserved'";
            
            try (java.sql.Connection conn = DBConnection.getConnection();
                 java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setInt(1, reservation.getTransactionId());
                int rows = pstmt.executeUpdate();
                
                if (rows > 0) {
                    reservations.remove(reservation);
                    showAlert("Success", "Reservation cancelled successfully!");
                } else {
                    showAlert("Error", "Failed to cancel reservation.");
                }
                
            } catch (java.sql.SQLException e) {
                showAlert("Database Error", "Failed to cancel reservation: " + e.getMessage());
            }
        }
    }

    // ===== STUDENT BOOK RESERVATION METHODS =====
    
    private void showReserveBookDialog(Stage parentStage, Book book, String userRole) {
        Stage dialog = new Stage();
        dialog.setTitle("Reserve Book - " + book.getTitle());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(parentStage);
        
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(25));
        vbox.setStyle("-fx-background-color: #ecf0f1;");
        
        Label title = new Label("Reserve Book");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        VBox bookInfo = new VBox(10);
        bookInfo.setPadding(new Insets(15));
        bookInfo.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");
        
        Label bookTitle = new Label("📖 " + book.getTitle());
        bookTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label bookAuthor = new Label("✍️ Author: " + book.getAuthor());
        bookAuthor.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");
        
        Label bookISBN = new Label("🔢 ISBN: " + book.getIsbn());
        bookISBN.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");
        
        Label bookAvailable = new Label("📚 Available Copies: " + book.getAvailable() + " of " + book.getQuantity());
        bookAvailable.setStyle("-fx-font-size: 14px; -fx-text-fill: #27ae60; -fx-font-weight: bold;");
        
        bookInfo.getChildren().addAll(bookTitle, bookAuthor, bookISBN, bookAvailable);
        
        Label instructions = new Label("📋 Choose how you want to get this book:");
        instructions.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        VBox optionsBox = new VBox(15);
        
        Button btnBorrowNow = new Button("🚀 Borrow Now (Immediate)");
        btnBorrowNow.setPrefWidth(350);
        btnBorrowNow.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 15; -fx-background-radius: 8;");
        btnBorrowNow.setOnAction(e -> {
            if (borrowBookForStudent(book, userRole)) {
                dialog.close();
            }
        });
        
        Button btnReserveForLater = new Button("📅 Reserve for Later");
        btnReserveForLater.setPrefWidth(350);
        btnReserveForLater.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 15; -fx-background-radius: 8;");
        btnReserveForLater.setOnAction(e -> {
            if (reserveBookForStudent(book, userRole)) {
                dialog.close();
            }
        });
        
        optionsBox.getChildren().addAll(btnBorrowNow, btnReserveForLater);
        
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button btnCancel = new Button("Cancel");
        btnCancel.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 25;");
        btnCancel.setOnAction(e -> dialog.close());
        
        buttonBox.getChildren().add(btnCancel);
        
        vbox.getChildren().addAll(title, bookInfo, instructions, optionsBox, buttonBox);
        
        Scene scene = new Scene(vbox, 400, 500);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
    
    private boolean borrowBookForStudent(Book book, String userRole) {
        // Get current student's member information
        Member studentMember = getUserProfile(userRole); // userRole is actually the username for students
        
        if (studentMember == null) {
            showAlert("Error", "Could not find your member profile. Please contact the librarian.");
            return false;
        }
        
        // Use the existing borrowBook method
        java.time.LocalDate dueDate = java.time.LocalDate.now().plusDays(14); // 2 weeks loan
        
        String sql = "INSERT INTO transactions (book_id, member_id, issue_date, due_date, status) VALUES (?, ?, ?, ?, ?)";
        String updateBookSql = "UPDATE books SET available = available - 1 WHERE book_id = ? AND available > 0";
        
        try (java.sql.Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);
                 java.sql.PreparedStatement updatePstmt = conn.prepareStatement(updateBookSql)) {
                
                pstmt.setInt(1, book.getBookId());
                pstmt.setInt(2, studentMember.getId());
                pstmt.setTimestamp(3, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()));
                pstmt.setTimestamp(4, java.sql.Timestamp.valueOf(dueDate.atStartOfDay()));
                pstmt.setString(5, "issued");
                
                updatePstmt.setInt(1, book.getBookId());
                
                int transactionRows = pstmt.executeUpdate();
                int bookRows = updatePstmt.executeUpdate();
                
                if (transactionRows > 0 && bookRows > 0) {
                    conn.commit();
                    showAlert("Success", "📚 Book borrowed successfully!\n\n" +
                             "📖 Book: " + book.getTitle() + "\n" +
                             "📅 Due Date: " + dueDate + "\n\n" +
                             "Please return the book on time to avoid late fees.");
                    return true;
                } else {
                    conn.rollback();
                    showAlert("Error", "Failed to borrow book. Book may not be available.");
                    return false;
                }
                
            } catch (java.sql.SQLException e) {
                conn.rollback();
                throw e;
            }
            
        } catch (java.sql.SQLException e) {
            showAlert("Database Error", "Failed to borrow book: " + e.getMessage());
            return false;
        }
    }
    
    private boolean reserveBookForStudent(Book book, String userRole) {
        // Get current student's member information
        Member studentMember = getUserProfile(userRole);
        
        if (studentMember == null) {
            showAlert("Error", "Could not find your member profile. Please contact the librarian.");
            return false;
        }
        
        // Create a reservation (we'll use transactions table with status "reserved")
        String sql = "INSERT INTO transactions (book_id, member_id, issue_date, due_date, status) VALUES (?, ?, ?, ?, ?)";
        
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, book.getBookId());
            pstmt.setInt(2, studentMember.getId());
            pstmt.setTimestamp(3, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()));
            pstmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(3))); // 3 days to pick up
            pstmt.setString(5, "reserved");
            
            int rows = pstmt.executeUpdate();
            
            if (rows > 0) {
                showAlert("Success", "📋 Book reserved successfully!\n\n" +
                         "📖 Book: " + book.getTitle() + "\n" +
                         "⏰ Please pick up within 3 days\n" +
                         "📍 Visit the library to complete the borrowing process\n\n" +
                         "The book will be held for you until " + 
                         java.time.LocalDate.now().plusDays(3));
                return true;
            } else {
                showAlert("Error", "Failed to reserve book.");
                return false;
            }
            
        } catch (java.sql.SQLException e) {
            showAlert("Database Error", "Failed to reserve book: " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
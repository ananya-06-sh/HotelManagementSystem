import javafx.application.Application;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class HotelManagementApp extends Application {

    private HotelManager hotelManager = new HotelManager();
    private TableView<Room> roomTable = new TableView<>();
    private TableView<Booking> bookingTable = new TableView<>();
    private Label statsLabel = new Label();

    @Override
    public void start(Stage stage) {
        TabPane tabPane = new TabPane();

        Tab roomTab = new Tab("Room Management");
        roomTab.setClosable(false);
        roomTab.setContent(createRoomManagementTab());

        Tab bookingTab = new Tab("Booking");
        bookingTab.setClosable(false);
        bookingTab.setContent(createBookingTab());

        Tab checkoutTab = new Tab("Checkout");
        checkoutTab.setClosable(false);
        checkoutTab.setContent(createCheckoutTab());

        Tab recordsTab = new Tab("Booking Records");
        recordsTab.setClosable(false);
        recordsTab.setContent(createRecordsTab());

        tabPane.getTabs().addAll(roomTab, bookingTab, checkoutTab, recordsTab);

        Label title = new Label("Hotel Management System");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        updateStats();

        VBox root = new VBox(10, title, statsLabel, tabPane);
        root.setPadding(new Insets(15));

        Scene scene = new Scene(root, 900, 600);
        stage.setTitle("Smart Hotel Management System");
        stage.setScene(scene);
        stage.show();

        refreshRoomTable();
        refreshBookingTable();
    }

    private VBox createRoomManagementTab() {
        Label lblRoomNo = new Label("Room Number:");
        TextField txtRoomNo = new TextField();

        Label lblRoomType = new Label("Room Type:");
        ComboBox<String> cmbRoomType = new ComboBox<>();
        cmbRoomType.getItems().addAll("Single", "Double", "Deluxe");

        Label lblPrice = new Label("Price Per Day:");
        TextField txtPrice = new TextField();

        Label lblMessage = new Label();

        Button btnAddRoom = new Button("Add Room");
        Button btnViewAll = new Button("View All Rooms");
        Button btnAvailable = new Button("Show Available Rooms");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(lblRoomNo, 0, 0);
        form.add(txtRoomNo, 1, 0);
        form.add(lblRoomType, 0, 1);
        form.add(cmbRoomType, 1, 1);
        form.add(lblPrice, 0, 2);
        form.add(txtPrice, 1, 2);

        HBox buttons = new HBox(10, btnAddRoom, btnViewAll, btnAvailable);

        setupRoomTable();

        btnAddRoom.setOnAction(e -> {
            try {
                String roomNoText = txtRoomNo.getText().trim();
                String roomType = cmbRoomType.getValue();
                String priceText = txtPrice.getText().trim();

                if (roomNoText.isEmpty() || roomType == null || priceText.isEmpty()) {
                    lblMessage.setText("Please fill all fields.");
                    return;
                }

                int roomNo = Integer.parseInt(roomNoText);
                double price = Double.parseDouble(priceText);

                if (price <= 0) {
                    lblMessage.setText("Price must be greater than 0.");
                    return;
                }

                boolean added = hotelManager.addRoom(roomNo, roomType, price);

                if (added) {
                    lblMessage.setText("Room added successfully.");
                    txtRoomNo.clear();
                    txtPrice.clear();
                    cmbRoomType.setValue(null);
                    refreshRoomTable();
                    updateStats();
                } else {
                    lblMessage.setText("Room number already exists.");
                }

            } catch (NumberFormatException ex) {
                lblMessage.setText("Enter valid numeric values.");
            }
        });

        btnViewAll.setOnAction(e -> roomTable.setItems(hotelManager.getRooms()));
        btnAvailable.setOnAction(e -> roomTable.setItems(hotelManager.getAvailableRooms()));

        VBox layout = new VBox(15, form, buttons, lblMessage, roomTable);
        layout.setPadding(new Insets(15));
        return layout;
    }

    private VBox createBookingTab() {
        Label lblName = new Label("Customer Name:");
        TextField txtName = new TextField();

        Label lblContact = new Label("Contact Number:");
        TextField txtContact = new TextField();

        Label lblRoomNo = new Label("Room Number:");
        TextField txtRoomNo = new TextField();

        Label lblDays = new Label("Number of Days:");
        TextField txtDays = new TextField();

        Label lblMessage = new Label();

        Button btnBook = new Button("Book Room");
        Button btnClear = new Button("Clear");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(lblName, 0, 0);
        form.add(txtName, 1, 0);
        form.add(lblContact, 0, 1);
        form.add(txtContact, 1, 1);
        form.add(lblRoomNo, 0, 2);
        form.add(txtRoomNo, 1, 2);
        form.add(lblDays, 0, 3);
        form.add(txtDays, 1, 3);

        HBox buttons = new HBox(10, btnBook, btnClear);

        btnBook.setOnAction(e -> {
            try {
                String name = txtName.getText().trim();
                String contact = txtContact.getText().trim();
                String roomNoText = txtRoomNo.getText().trim();
                String daysText = txtDays.getText().trim();

                if (name.isEmpty() || contact.isEmpty() || roomNoText.isEmpty() || daysText.isEmpty()) {
                    lblMessage.setText("Please fill all fields.");
                    return;
                }

                if (!contact.matches("\\d{10}")) {
                    lblMessage.setText("Contact number must be 10 digits.");
                    return;
                }

                int roomNo = Integer.parseInt(roomNoText);
                int days = Integer.parseInt(daysText);

                if (days <= 0) {
                    lblMessage.setText("Days must be greater than 0.");
                    return;
                }

                String result = hotelManager.bookRoom(name, contact, roomNo, days);
                lblMessage.setText(result);

                if (result.contains("successful")) {
                    txtName.clear();
                    txtContact.clear();
                    txtRoomNo.clear();
                    txtDays.clear();
                }

                refreshRoomTable();
                refreshBookingTable();
                updateStats();

            } catch (NumberFormatException ex) {
                lblMessage.setText("Room number and days must be numeric.");
            }
        });

        btnClear.setOnAction(e -> {
            txtName.clear();
            txtContact.clear();
            txtRoomNo.clear();
            txtDays.clear();
            lblMessage.setText("");
        });

        VBox layout = new VBox(15, form, buttons, lblMessage);
        layout.setPadding(new Insets(15));
        return layout;
    }

    private VBox createCheckoutTab() {
        Label lblRoomNo = new Label("Room Number:");
        TextField txtRoomNo = new TextField();

        Label lblMessage = new Label();
        Button btnCheckout = new Button("Checkout");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(lblRoomNo, 0, 0);
        form.add(txtRoomNo, 1, 0);

        btnCheckout.setOnAction(e -> {
            try {
                String roomNoText = txtRoomNo.getText().trim();

                if (roomNoText.isEmpty()) {
                    lblMessage.setText("Enter room number.");
                    return;
                }

                int roomNo = Integer.parseInt(roomNoText);
                String result = hotelManager.checkoutRoom(roomNo);
                lblMessage.setText(result);

                if (result.contains("successful")) {
                    txtRoomNo.clear();
                }

                refreshRoomTable();
                refreshBookingTable();
                updateStats();

            } catch (NumberFormatException ex) {
                lblMessage.setText("Room number must be numeric.");
            }
        });

        VBox layout = new VBox(15, form, btnCheckout, lblMessage);
        layout.setPadding(new Insets(15));
        return layout;
    }

    private VBox createRecordsTab() {
        setupBookingTable();
        VBox layout = new VBox(10, bookingTable);
        layout.setPadding(new Insets(15));
        return layout;
    }

    private void setupRoomTable() {
        TableColumn<Room, Integer> colRoomNo = new TableColumn<>("Room Number");
        colRoomNo.setCellValueFactory(data ->
                new SimpleIntegerProperty(data.getValue().getRoomNumber()).asObject());

        TableColumn<Room, String> colType = new TableColumn<>("Room Type");
        colType.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getRoomType()));

        TableColumn<Room, Double> colPrice = new TableColumn<>("Price/Day");
        colPrice.setCellValueFactory(data ->
                new SimpleDoubleProperty(data.getValue().getPricePerDay()).asObject());

        TableColumn<Room, Boolean> colAvailable = new TableColumn<>("Available");
        colAvailable.setCellValueFactory(data ->
                new SimpleBooleanProperty(data.getValue().isAvailable()));

        roomTable.getColumns().clear();
        roomTable.getColumns().addAll(colRoomNo, colType, colPrice, colAvailable);
        roomTable.setPrefHeight(300);
    }

    private void setupBookingTable() {
        TableColumn<Booking, String> colName = new TableColumn<>("Customer Name");
        colName.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCustomerName()));

        TableColumn<Booking, String> colContact = new TableColumn<>("Contact");
        colContact.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getContactNumber()));

        TableColumn<Booking, Integer> colRoomNo = new TableColumn<>("Room Number");
        colRoomNo.setCellValueFactory(data ->
                new SimpleIntegerProperty(data.getValue().getRoomNumber()).asObject());

        TableColumn<Booking, Integer> colDays = new TableColumn<>("Days");
        colDays.setCellValueFactory(data ->
                new SimpleIntegerProperty(data.getValue().getDays()).asObject());

        TableColumn<Booking, Double> colBill = new TableColumn<>("Total Bill");
        colBill.setCellValueFactory(data ->
                new SimpleDoubleProperty(data.getValue().getTotalAmount()).asObject());

        bookingTable.getColumns().clear();
        bookingTable.getColumns().addAll(colName, colContact, colRoomNo, colDays, colBill);
        bookingTable.setPrefHeight(400);
    }

    private void refreshRoomTable() {
        roomTable.setItems(hotelManager.getRooms());
    }

    private void refreshBookingTable() {
        bookingTable.setItems(hotelManager.getBookings());
    }

    private void updateStats() {
        statsLabel.setText(
                "Total Rooms: " + hotelManager.getTotalRooms() +
                        " | Available: " + hotelManager.getAvailableRoomCount() +
                        " | Occupied: " + hotelManager.getOccupiedRoomCount()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class HotelManager {
    private ObservableList<Room> rooms;
    private ObservableList<Booking> bookings;

    public HotelManager() {
        rooms = FXCollections.observableArrayList();
        bookings = FXCollections.observableArrayList();

        rooms.add(new Room(101, "Single", 1500, true));
        rooms.add(new Room(102, "Double", 2500, true));
        rooms.add(new Room(103, "Deluxe", 4000, true));
    }

    public ObservableList<Room> getRooms() {
        return rooms;
    }

    public ObservableList<Booking> getBookings() {
        return bookings;
    }

    public boolean addRoom(int roomNumber, String roomType, double pricePerDay) {
        if (findRoom(roomNumber) != null) {
            return false;
        }
        rooms.add(new Room(roomNumber, roomType, pricePerDay, true));
        return true;
    }

    public Room findRoom(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                return room;
            }
        }
        return null;
    }

    public ObservableList<Room> getAvailableRooms() {
        ObservableList<Room> availableRooms = FXCollections.observableArrayList();
        for (Room room : rooms) {
            if (room.isAvailable()) {
                availableRooms.add(room);
            }
        }
        return availableRooms;
    }

    public String bookRoom(String customerName, String contactNumber, int roomNumber, int days) {
        Room room = findRoom(roomNumber);

        if (room == null) {
            return "Room does not exist.";
        }

        if (!room.isAvailable()) {
            return "Room is already occupied.";
        }

        double totalAmount = room.getPricePerDay() * days;
        room.setAvailable(false);
        bookings.add(new Booking(customerName, contactNumber, roomNumber, days, totalAmount));

        return "Booking successful. Total bill = Rs. " + totalAmount;
    }

    public String checkoutRoom(int roomNumber) {
        Room room = findRoom(roomNumber);

        if (room == null) {
            return "Room does not exist.";
        }

        if (room.isAvailable()) {
            return "Room is already available.";
        }

        Booking bookingToRemove = null;

        for (Booking booking : bookings) {
            if (booking.getRoomNumber() == roomNumber) {
                bookingToRemove = booking;
                break;
            }
        }

        room.setAvailable(true);

        if (bookingToRemove != null) {
            double bill = bookingToRemove.getTotalAmount();
            bookings.remove(bookingToRemove);
            return "Checkout successful. Final bill = Rs. " + bill;
        }

        return "Checkout successful.";
    }

    public int getTotalRooms() {
        return rooms.size();
    }

    public int getAvailableRoomCount() {
        int count = 0;
        for (Room room : rooms) {
            if (room.isAvailable()) {
                count++;
            }
        }
        return count;
    }

    public int getOccupiedRoomCount() {
        return getTotalRooms() - getAvailableRoomCount();
    }
}
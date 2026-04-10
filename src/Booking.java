public class Booking {
    private String customerName;
    private String contactNumber;
    private int roomNumber;
    private int days;
    private double totalAmount;

    public Booking(String customerName, String contactNumber, int roomNumber, int days, double totalAmount) {
        this.customerName = customerName;
        this.contactNumber = contactNumber;
        this.roomNumber = roomNumber;
        this.days = days;
        this.totalAmount = totalAmount;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public int getDays() {
        return days;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
}
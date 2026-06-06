import java.io.*;
import java.util.*;

class Room {
    private int roomNumber;
    private String category;
    private double price;
    private boolean available;

    public Room(int roomNumber, String category, double price, boolean available) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.price = price;
        this.available = available;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return "Room No: " + roomNumber +
                " | Category: " + category +
                " | Price: ₹" + price +
                " | Available: " + available;
    }
}

class Booking {
    private String customerName;
    private int roomNumber;
    private String category;
    private double amountPaid;

    public Booking(String customerName, int roomNumber, String category, double amountPaid) {
        this.customerName = customerName;
        this.roomNumber = roomNumber;
        this.category = category;
        this.amountPaid = amountPaid;
    }

    public String getCustomerName() {
        return customerName;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getCategory() {
        return category;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    @Override
    public String toString() {
        return "Customer: " + customerName +
                " | Room No: " + roomNumber +
                " | Category: " + category +
                " | Paid: ₹" + amountPaid;
    }
}

public class HotelReservationSystem {

    static ArrayList<Room> rooms = new ArrayList<>();
    static ArrayList<Booking> bookings = new ArrayList<>();
    static final String FILE_NAME = "bookings.txt";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // Add Rooms
        rooms.add(new Room(101, "Standard", 2000, true));
        rooms.add(new Room(102, "Standard", 2000, true));
        rooms.add(new Room(201, "Deluxe", 4000, true));
        rooms.add(new Room(202, "Deluxe", 4000, true));
        rooms.add(new Room(301, "Suite", 7000, true));

        loadBookings();

        int choice;

        do {
            System.out.println("\n===== HOTEL RESERVATION SYSTEM =====");
            System.out.println("1. View Available Rooms");
            System.out.println("2. Book Room");
            System.out.println("3. Cancel Reservation");
            System.out.println("4. View Booking Details");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    viewAvailableRooms();
                    break;

                case 2:
                    bookRoom(sc);
                    break;

                case 3:
                    cancelReservation(sc);
                    break;

                case 4:
                    viewBookings();
                    break;

                case 5:
                    saveBookings();
                    System.out.println("Thank You!");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

        } while (choice != 5);

        sc.close();
    }

    // View Rooms
    public static void viewAvailableRooms() {
        System.out.println("\n--- Available Rooms ---");

        for (Room room : rooms) {
            if (room.isAvailable()) {
                System.out.println(room);
            }
        }
    }

    // Book Room
    public static void bookRoom(Scanner sc) {

        System.out.print("Enter Customer Name: ");
        sc.nextLine();
        String name = sc.nextLine();

        System.out.print("Enter Room Category (Standard/Deluxe/Suite): ");
        String category = sc.nextLine();

        boolean found = false;

        for (Room room : rooms) {

            if (room.getCategory().equalsIgnoreCase(category)
                    && room.isAvailable()) {

                System.out.println("\nRoom Found:");
                System.out.println(room);

                System.out.print("Proceed Payment? (yes/no): ");
                String payment = sc.nextLine();

                if (payment.equalsIgnoreCase("yes")) {

                    room.setAvailable(false);

                    Booking booking = new Booking(
                            name,
                            room.getRoomNumber(),
                            room.getCategory(),
                            room.getPrice());

                    bookings.add(booking);

                    saveBookings();

                    System.out.println("\nBooking Successful!");
                    System.out.println(booking);

                } else {
                    System.out.println("Payment Failed!");
                }

                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println("No Rooms Available in this Category.");
        }
    }

    // Cancel Reservation
    public static void cancelReservation(Scanner sc) {

        System.out.print("Enter Room Number to Cancel: ");
        int roomNo = sc.nextInt();

        boolean cancelled = false;

        Iterator<Booking> iterator = bookings.iterator();

        while (iterator.hasNext()) {

            Booking booking = iterator.next();

            if (booking.getRoomNumber() == roomNo) {

                iterator.remove();

                for (Room room : rooms) {
                    if (room.getRoomNumber() == roomNo) {
                        room.setAvailable(true);
                    }
                }

                saveBookings();

                System.out.println("Reservation Cancelled Successfully!");

                cancelled = true;
                break;
            }
        }

        if (!cancelled) {
            System.out.println("Booking Not Found!");
        }
    }

    // View Bookings
    public static void viewBookings() {

        System.out.println("\n--- Booking Details ---");

        if (bookings.isEmpty()) {
            System.out.println("No Bookings Found.");
        } else {
            for (Booking booking : bookings) {
                System.out.println(booking);
            }
        }
    }

    // Save Bookings to File
    public static void saveBookings() {

        try {

            BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME));

            for (Booking booking : bookings) {

                bw.write(
                        booking.getCustomerName() + "," +
                        booking.getRoomNumber() + "," +
                        booking.getCategory() + "," +
                        booking.getAmountPaid());

                bw.newLine();
            }

            bw.close();

        } catch (IOException e) {
            System.out.println("Error Saving File.");
        }
    }

    // Load Bookings from File
    public static void loadBookings() {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return;
        }

        try {

            BufferedReader br = new BufferedReader(new FileReader(FILE_NAME));

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                String name = data[0];
                int roomNo = Integer.parseInt(data[1]);
                String category = data[2];
                double amount = Double.parseDouble(data[3]);

                bookings.add(new Booking(name, roomNo, category, amount));

                for (Room room : rooms) {
                    if (room.getRoomNumber() == roomNo) {
                        room.setAvailable(false);
                    }
                }
            }

            br.close();

        } catch (IOException e) {
            System.out.println("Error Loading File.");
        }
    }
}
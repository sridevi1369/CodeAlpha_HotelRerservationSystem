import java.io.*;
import java.util.*;

class Room {
    int roomId;
    String type;
    double price;
    boolean isBooked;

    Room(int roomId, String type, double price) {
        this.roomId = roomId;
        this.type = type;
        this.price = price;
        this.isBooked = false;
    }

    @Override
    public String toString() {
        return roomId + " | " + type + " | $" + price + " | " + (isBooked ? "Booked" : "Available");
    }
}

class Reservation implements Serializable {
    String customerName;
    int roomId;
    double amountPaid;

    Reservation(String customerName, int roomId, double amountPaid) {
        this.customerName = customerName;
        this.roomId = roomId;
        this.amountPaid = amountPaid;
    }

    @Override
    public String toString() {
        return "Customer: " + customerName + " | Room: " + roomId + " | Paid: $" + amountPaid;
    }
}

public class HotelReservationSystem {
    private static List<Room> rooms = new ArrayList<>();
    private static List<Reservation> reservations = new ArrayList<>();
    private static final String FILE_NAME = "reservations.txt";

    public static void main(String[] args) {
        initializeRooms();
        loadReservations();

        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n===== HOTEL RESERVATION SYSTEM =====");
            System.out.println("1) View Rooms");
            System.out.println("2) Book Room");
            System.out.println("3) Cancel Reservation");
            System.out.println("4) View Reservations");
            System.out.println("5) Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> viewRooms();
                case 2 -> bookRoom(sc);
                case 3 -> cancelReservation(sc);
                case 4 -> viewReservations();
                case 5 -> saveReservations();
                default -> System.out.println("[ERROR] Invalid choice!");
            }
        } while (choice != 5);

        sc.close();
    }

    private static void initializeRooms() {
        rooms.add(new Room(101, "Standard", 100));
        rooms.add(new Room(102, "Standard", 100));
        rooms.add(new Room(201, "Deluxe", 200));
        rooms.add(new Room(202, "Deluxe", 200));
        rooms.add(new Room(301, "Suite", 350));
        rooms.add(new Room(302, "Suite", 350));
    }

    private static void viewRooms() {
        System.out.println("\n--- ROOM LIST ---");
        for (Room r : rooms) {
            System.out.println(r);
        }
    }

    private static void bookRoom(Scanner sc) {
        System.out.print("Enter your name: ");
        String name = sc.nextLine();

        System.out.print("Enter room ID to book: ");
        int roomId = sc.nextInt();
        sc.nextLine();

        for (Room r : rooms) {
            if (r.roomId == roomId) {
                if (r.isBooked) {
                    System.out.println("[ERROR] Room already booked!");
                    return;
                }
                r.isBooked = true;
                Reservation res = new Reservation(name, roomId, r.price);
                reservations.add(res);
                System.out.println("[SUCCESS] Booking successful!");
                System.out.println("Payment simulated: $" + r.price);
                return;
            }
        }
        System.out.println("[ERROR] Room not found!");
    }

    private static void cancelReservation(Scanner sc) {
        System.out.print("Enter your name to cancel booking: ");
        String name = sc.nextLine();

        Iterator<Reservation> iterator = reservations.iterator();
        while (iterator.hasNext()) {
            Reservation res = iterator.next();
            if (res.customerName.equalsIgnoreCase(name)) {
                for (Room r : rooms) {
                    if (r.roomId == res.roomId) {
                        r.isBooked = false;
                    }
                }
                iterator.remove();
                System.out.println("[SUCCESS] Reservation cancelled.");
                return;
            }
        }
        System.out.println("[ERROR] No reservation found for " + name);
    }

    private static void viewReservations() {
        System.out.println("\n--- RESERVATIONS ---");
        if (reservations.isEmpty()) {
            System.out.println("No reservations yet.");
            return;
        }
        for (Reservation res : reservations) {
            System.out.println(res);
        }
    }

    private static void saveReservations() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(reservations);
            System.out.println("[INFO] Reservations saved successfully!");
        } catch (IOException e) {
            System.out.println("[ERROR] Saving reservations failed.");
        }
    }

    @SuppressWarnings("unchecked")
    private static void loadReservations() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            reservations = (List<Reservation>) ois.readObject();
            for (Reservation res : reservations) {
                for (Room r : rooms) {
                    if (r.roomId == res.roomId) {
                        r.isBooked = true;
                    }
                }
            }
            System.out.println("[INFO] Reservations loaded successfully!");
        } catch (Exception e) {
            System.out.println("[INFO] No previous reservations found.");
        }
    }
}
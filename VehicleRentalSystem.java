
import java.util.Scanner;
import java.util.ArrayList;

public class VehicleRentalSystem {

    static Scanner sc = new Scanner(System.in);

    static Vehicle[] vehicles = {
        new Car(101, "Hyundai", "Creta", 2000, 5),
        new Car(102, "Maruti", "Swift", 1500, 5),
        new Car(103, "Tata", "Nexon", 1800, 5),
        new Bike(201, "Royal Enfield", "Classic 350", 800, 350),
        new Bike(202, "Honda", "Activa", 400, 110),
        new Bike(203, "Yamaha", "R15", 700, 155)
    };

    static ArrayList<Rental> rentals = new ArrayList<>();

    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    static void displayVehicles() {
        System.out.println("\n===== AVAILABLE VEHICLES =====");

        for (Vehicle v : vehicles) {
            if (v.isAvailable()) {
                v.displayDetails();
                System.out.println("-------------------------");
            }
        }
    }

    static Vehicle findVehicle(int id) {
        for (Vehicle v : vehicles) {
            if (v.getVehicleId() == id) {
                return v;
            }
        }
        return null;
    }

    static synchronized Rental createRental(int vehicleId, String name,
                                            String phone, int days) {
        Vehicle vehicle = findVehicle(vehicleId);
        if (vehicle == null || !vehicle.isAvailable()) {
            throw new IllegalArgumentException("Vehicle is not available.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required.");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number is required.");
        }
        if (days <= 0) {
            throw new IllegalArgumentException("Rental days must be greater than zero.");
        }

        Rental rental = new Rental(new Customer(name.trim(), phone.trim()), vehicle, days);
        rentals.add(rental);
        return rental;
    }

    static synchronized boolean returnVehicleById(int vehicleId) {
        for (Rental rental : rentals) {
            if (rental.getVehicle().getVehicleId() == vehicleId
                    && rental.isActive()) {
                rental.returnVehicle();
                return true;
            }
        }
        return false;
    }

    static void bookVehicle() {
        displayVehicles();

        int id = readInt("\nEnter Vehicle ID: ");

        Vehicle v = findVehicle(id);

        if (v == null || !v.isAvailable()) {
            System.out.println("Vehicle not available!");
            return;
        }

        System.out.print("Enter Customer Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Phone Number: ");
        String phone = sc.nextLine();

        int days = readInt("Enter Rental Days: ");

        if (days <= 0) {
            System.out.println("Invalid rental days!");
            return;
        }

        Customer c = new Customer(name, phone);
        Rental r = new Rental(c, v, days);

        rentals.add(r);

        System.out.println("\nBooking Successful!");
        r.displayBill();
    }

    static void returnVehicle() {
        int id = readInt("\nEnter Vehicle ID to Return: ");

        for (Rental r : rentals) {
            if (r.getVehicle().getVehicleId() == id
                    && r.isActive()) {
                r.returnVehicle();
                return;
            }
        }

        System.out.println("No active booking found!");
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--web".equals(args[0])) {
            VehicleRentalWeb.start();
            return;
        }

        int choice;

        do {
            System.out.println("\n================================");
            System.out.println("      VEHICLE RENTAL SYSTEM");
            System.out.println("================================");

            System.out.println("1. Display Vehicles");
            System.out.println("2. Book Vehicle");
            System.out.println("3. Return Vehicle");
            System.out.println("4. Exit");

            choice = readInt("\nEnter your choice: ");

            switch (choice) {
                case 1:
                    displayVehicles();
                    break;

                case 2:
                    bookVehicle();
                    break;

                case 3:
                    returnVehicle();
                    break;

                case 4:
                    System.out.println("Thank you for using our system!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 4);

        sc.close();
    }
}

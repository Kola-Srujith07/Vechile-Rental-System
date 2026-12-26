
public class Rental {

    private Customer customer;
    private Vehicle vehicle;
    private int days;
    private double totalAmount;
    private boolean active;

    // Constructor
    public Rental(Customer customer, Vehicle vehicle, int days) {

        this.customer = customer;
        this.vehicle = vehicle;
        this.days = days;

        this.totalAmount = vehicle.getRentPerDay() * days;
        this.active = true;

        vehicle.setAvailable(false);
    }

    // Calculate rental amount
    public double calculateBill() {
        return totalAmount;
    }

    // Display rental bill
    public void displayBill() {

        System.out.println("\n==============================");
        System.out.println("       RENTAL RECEIPT");
        System.out.println("==============================");

        customer.displayCustomer();

        System.out.println("Vehicle: " + vehicle.getBrand()
                + " " + vehicle.getModel());

        System.out.println("Rental Days: " + days);

        System.out.println("Rent Per Day: Rs."
                + vehicle.getRentPerDay());

        System.out.println("------------------------------");

        System.out.println("Total Amount: Rs."
                + calculateBill());

        System.out.println("==============================");
    }

    // Return vehicle
    public void returnVehicle() {

        if (active) {
            vehicle.setAvailable(true);
            active = false;

            System.out.println("Vehicle returned successfully!");
        } else {
            System.out.println("Vehicle already returned!");
        }
    }
public Vehicle getVehicle() {
    return vehicle;
}

public Customer getCustomer() {
return customer;
}

public int getDays() {
return days;
}

public double getTotalAmount() {
return totalAmount;
}

public boolean isActive() {
return active;
}
}

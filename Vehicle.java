
public class Vehicle {

    private int vehicleId;
    private String brand;
    private String model;
    private double rentPerDay;
    private boolean available;

    // Constructor
    public Vehicle(int vehicleId, String brand,
                   String model, double rentPerDay) {

        this.vehicleId = vehicleId;
        this.brand = brand;
        this.model = model;
        this.rentPerDay = rentPerDay;
        this.available = true;
    }

    // Getters
    public int getVehicleId() {
        return vehicleId;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public double getRentPerDay() {
        return rentPerDay;
    }

    public String getType() {
        return "Vehicle";
    }

    public String getFeatureLabel() {
        return "";
    }

    public int getFeatureValue() {
        return 0;
    }

    public boolean isAvailable() {
        return available;
    }

    // Setter
    public void setAvailable(boolean available) {
        this.available = available;
    }

    // Display vehicle details
    public void displayDetails() {
        System.out.println("Vehicle ID: " + vehicleId);
        System.out.println("Brand: " + brand);
        System.out.println("Model: " + model);
        System.out.println("Rent Per Day: Rs." + rentPerDay);
        System.out.println("Available: " + available);
    }
}

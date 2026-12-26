
public class Bike extends Vehicle {

    private int engineCC;

    // Constructor
    public Bike(int id, String brand, String model,
                double rent, int engineCC) {

        super(id, brand, model, rent);
        this.engineCC = engineCC;
    }

    @Override
    public String getType() {
        return "Bike";
    }

    @Override
    public String getFeatureLabel() {
        return "Engine CC";
    }

    @Override
    public int getFeatureValue() {
        return engineCC;
    }

    // Method overriding
    @Override
    public void displayDetails() {

        System.out.println("\n--- BIKE DETAILS ---");

        super.displayDetails();

        System.out.println("Engine CC: " + engineCC);
    }
}

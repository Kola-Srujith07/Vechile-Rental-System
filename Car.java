
public class Car extends Vehicle {

    private int seats;

    public Car(int id, String brand, String model,
               double rent, int seats) {

        super(id, brand, model, rent);
        this.seats = seats;
    }

    @Override
    public String getType() {
        return "Car";
    }

    @Override
    public String getFeatureLabel() {
        return "Seats";
    }

    @Override
    public int getFeatureValue() {
        return seats;
    }

    @Override
    public void displayDetails() {
        System.out.println("\n--- CAR DETAILS ---");
        super.displayDetails();
        System.out.println("Seats: " + seats);
    }
}

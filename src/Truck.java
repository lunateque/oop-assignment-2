public class Truck extends Vehicle {
    private double capacity;
    private int numAxles;

    public Truck(String brand, int year, double capacity, int numAxles) {
        super(brand, year);
        if (capacity <= 0.0 || Double.isNaN(capacity) || Double.isInfinite(capacity)) {
            throw new IllegalArgumentException("capacity must be a positive finite number");
        }
        if (numAxles < 2) {
            throw new IllegalArgumentException("truck must have at least 2 axles");
        }
        this.capacity = capacity;
        this.numAxles = numAxles;
    }

    public double getCapacity() {
        return capacity;
    }

    public int getNumAxles() {
        return numAxles;
    }

    @Override
    public void startEngine() {
        System.out.println("Truck diesel engine started: " + brand + " (" + capacity + " t)");
    }

    @Override
    public void stopEngine() {
        System.out.println("Truck engine stopped: " + brand);
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Type: Truck | Capacity: " + capacity + " t | Axles: " + numAxles);
    }
}

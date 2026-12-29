public class Car extends Vehicle {
    private int doors;
    private String fuelType;

    public Car(String brand, int year, int doors, String fuelType) {
        super(brand, year);
        if (doors < 1 || doors > 8) {
            throw new IllegalArgumentException("doors must be between 1 and 8");
        }
        if (fuelType == null || fuelType.isBlank()) {
            throw new IllegalArgumentException("fuel type cannot be empty");
        }
        this.doors = doors;
        this.fuelType = fuelType.trim();
    }

    public int getDoors() {
        return doors;
    }

    public String getFuelType() {
        return fuelType;
    }

    @Override
    public void startEngine() {
        System.out.println("Car engine started: " + brand + " (" + fuelType + ")");
    }

    @Override
    public void stopEngine() {
        System.out.println("Car engine stopped: " + brand);
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Type: Car | Doors: " + doors + " | Fuel: " + fuelType);
    }
}

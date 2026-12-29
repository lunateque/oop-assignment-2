public abstract class Vehicle {
    // protected: readable in subclasses even across packages
    protected String brand;
    // package-private (default): accessible only inside the same package
    int year;
    // private: encapsulated; mutated only via setDriver
    private Driver driver;

    public Vehicle(String brand, int year) {
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("brand cannot be empty");
        }
        if (year < 1886 || year > 2030) {
            throw new IllegalArgumentException("year must be between 1886 and 2030");
        }
        this.brand = brand.trim();
        this.year = year;
        this.driver = null;
    }

    public abstract void startEngine();

    public abstract void stopEngine();

    public void displayInfo() {
        System.out.println("Vehicle: " + brand + " (" + year + ")");
    }

    public void displayAssignedDriver() {
        if (driver == null) {
            System.out.println("Driver: none assigned");
            return;
        }
        driver.displayDriverInfo();
    }

    public String getBrand() {
        return brand;
    }

    public int getYear() {
        return year;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }
}

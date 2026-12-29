public class Driver {
    private String name;
    private String licenseNumber;

    public Driver(String name, String licenseNumber) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("driver name cannot be empty");
        }
        if (licenseNumber == null || licenseNumber.isBlank()) {
            throw new IllegalArgumentException("license number cannot be empty");
        }
        this.name = name.trim();
        this.licenseNumber = licenseNumber.trim();
    }

    public String getName() {
        return name;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void displayDriverInfo() {
        System.out.println("Driver: " + name + " (License: " + licenseNumber + ")");
    }
}

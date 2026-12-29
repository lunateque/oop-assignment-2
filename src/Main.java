public class Main {
    public static void main(String[] args) {
        Driver primaryDriver = new Driver("Anuar Sakenov", "KZ-260974");
        Driver backupDriver = new Driver("Dias Nurlybek", "KZ-481205");

        Car car = new Car("Toyota Camry", 2023, 4, "Petrol");
        Motorcycle bike = new Motorcycle("Honda CB500F", 2022, false);
        Truck truck = new Truck("Volvo FH16", 2021, 25.0, 4);
        Car reserveCar = new Car("Hyundai Sonata", 2024, 4, "Hybrid");

        // Share one Driver reference across two vehicles to avoid duplication.
        car.setDriver(primaryDriver);
        truck.setDriver(primaryDriver);
        bike.setDriver(backupDriver);
        // reserveCar keeps driver == null to verify safe null handling.

        Vehicle[] vehicles = {car, bike, truck, reserveCar};

        System.out.println("=== Vehicle Fleet Run ===");
        for (int i = 0; i < vehicles.length; i++) {
            Vehicle vehicle = vehicles[i];
            System.out.println("\n[" + (i + 1) + "]");
            vehicle.startEngine();
            vehicle.displayInfo();
            vehicle.displayAssignedDriver();
            vehicle.stopEngine();
        }

        System.out.println("\n=== Driver Sharing Check ===");
        System.out.println("Car and Truck share same Driver instance: "
                + (car.getDriver() == truck.getDriver()));
        System.out.println("Reserve Car driver is null (handled safely): "
                + (reserveCar.getDriver() == null));
    }
}

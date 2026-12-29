import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class TestRunner {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("| # | Test | Result | Detail |");
        System.out.println("|---|------|--------|--------|");

        testVehicleIsAbstract();
        testAccessModifiers();
        testSuperChainingAndFields();
        testPolymorphicDispatch();
        testSharedDriverReferenceIdentity();
        testNullDriverHandledSafely();
        testReassignAndUnassignDriver();
        testInvalidInputsRejected();
        testTruckInvalidCapacityValues();
        testMotorcycleWithSidecar();
        testMainRunsWithoutError();

        System.out.println();
        System.out.println("Total: " + (passed + failed) + ", PASS: " + passed + ", FAIL: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(int id, String name, boolean ok, String detail) {
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println("| " + id + " | " + name + " | " + (ok ? "PASS" : "FAIL") + " | " + detail + " |");
    }

    private static String captureOutput(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream capture = new PrintStream(buffer);
        try {
            System.setOut(capture);
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }

    private static void testVehicleIsAbstract() {
        try {
            int clsMods = Vehicle.class.getModifiers();
            int startMods = Vehicle.class.getDeclaredMethod("startEngine").getModifiers();
            int stopMods = Vehicle.class.getDeclaredMethod("stopEngine").getModifiers();
            boolean ok = Modifier.isAbstract(clsMods)
                    && Modifier.isAbstract(startMods)
                    && Modifier.isAbstract(stopMods);
            check(1, "Vehicle and engine methods are abstract", ok, "class/start/stop abstract=" + ok);
        } catch (NoSuchMethodException e) {
            check(1, "Vehicle and engine methods are abstract", false, e.getMessage());
        }
    }

    private static void testAccessModifiers() {
        try {
            Field brand = Vehicle.class.getDeclaredField("brand");
            Field year = Vehicle.class.getDeclaredField("year");
            Field driver = Vehicle.class.getDeclaredField("driver");

            boolean brandOk = Modifier.isProtected(brand.getModifiers());
            int ym = year.getModifiers();
            boolean yearOk = !Modifier.isPublic(ym) && !Modifier.isProtected(ym) && !Modifier.isPrivate(ym);
            boolean driverOk = Modifier.isPrivate(driver.getModifiers());

            check(2, "Access modifiers (protected, default, private)",
                    brandOk && yearOk && driverOk,
                    "brand=protected(" + brandOk + "), year=default(" + yearOk + "), driver=private(" + driverOk + ")");
        } catch (NoSuchFieldException e) {
            check(2, "Access modifiers (protected, default, private)", false, e.getMessage());
        }
    }

    private static void testSuperChainingAndFields() {
        Car car = new Car("  Toyota  ", 2023, 4, " Petrol ");
        Motorcycle bike = new Motorcycle("Yamaha", 2020, true);
        Truck truck = new Truck("MAN", 2019, 18.5, 3);
        boolean ok = car.getBrand().equals("Toyota") && car.getYear() == 2023
                && car.getDoors() == 4 && car.getFuelType().equals("Petrol")
                && bike.getBrand().equals("Yamaha") && bike.getYear() == 2020 && bike.hasSidecar()
                && truck.getBrand().equals("MAN") && truck.getYear() == 2019
                && truck.getCapacity() == 18.5 && truck.getNumAxles() == 3;
        check(3, "super(brand, year) and subclass getters", ok, "trimmed fields match");
    }

    private static void testPolymorphicDispatch() {
        Vehicle[] fleet = {
            new Car("Mazda 6", 2021, 4, "Petrol"),
            new Motorcycle("Kawasaki", 2022, false),
            new Truck("Scania", 2020, 30.0, 5)
        };
        String out = captureOutput(() -> {
            for (Vehicle v : fleet) {
                v.startEngine();
                v.displayInfo();
                v.stopEngine();
            }
        });
        boolean ok = out.contains("Car engine started: Mazda 6 (Petrol)")
                && out.contains("Type: Car | Doors: 4 | Fuel: Petrol")
                && out.contains("Motorcycle engine started: Kawasaki (2022)")
                && out.contains("Type: Motorcycle | Sidecar: No")
                && out.contains("Truck diesel engine started: Scania (30.0 t)")
                && out.contains("Type: Truck | Capacity: 30.0 t | Axles: 5");
        check(4, "Polymorphic Vehicle[] dispatch", ok, "all 3 subclass overrides invoked");
    }

    private static void testSharedDriverReferenceIdentity() {
        Driver shared = new Driver("Anuar Sakenov", "KZ-260974");
        Car car = new Car("BMW 320i", 2022, 4, "Petrol");
        Truck truck = new Truck("DAF XF", 2021, 20.0, 4);
        car.setDriver(shared);
        truck.setDriver(shared);
        boolean ok = (car.getDriver() == shared)
                && (truck.getDriver() == shared)
                && (car.getDriver() == truck.getDriver());
        check(5, "Shared Driver reference identity (==)", ok, "same instance across 2 vehicles");
    }

    private static void testNullDriverHandledSafely() {
        Vehicle v = new Car("Kia K5", 2023, 4, "Petrol");
        String out = captureOutput(v::displayAssignedDriver);
        boolean ok = v.getDriver() == null && out.trim().equals("Driver: none assigned");
        check(6, "Null driver prints safe message", ok, out.trim());
    }

    private static void testReassignAndUnassignDriver() {
        Driver d1 = new Driver("Alice", "KZ-1001");
        Driver d2 = new Driver("Bob", "KZ-1002");
        Vehicle v = new Motorcycle("Ducati", 2024, false);
        v.setDriver(d1);
        boolean step1 = v.getDriver() == d1;
        v.setDriver(d2);
        boolean step2 = v.getDriver() == d2;
        v.setDriver(null);
        String out = captureOutput(v::displayAssignedDriver);
        boolean step3 = v.getDriver() == null && out.contains("none assigned");
        check(7, "Driver reassignment and clear to null", step1 && step2 && step3, "d1 -> d2 -> null");
    }

    private static void testInvalidInputsRejected() {
        int caught = 0;
        if (throwsIllegalArg(() -> new Car("", 2022, 4, "Petrol"))) caught++;
        if (throwsIllegalArg(() -> new Car("Ford", 1800, 4, "Petrol"))) caught++;
        if (throwsIllegalArg(() -> new Car("Ford", 2022, 0, "Petrol"))) caught++;
        if (throwsIllegalArg(() -> new Car("Ford", 2022, 4, "   "))) caught++;
        if (throwsIllegalArg(() -> new Truck("Volvo", 2020, 10.0, 1))) caught++;
        if (throwsIllegalArg(() -> new Driver("", "KZ-1"))) caught++;
        if (throwsIllegalArg(() -> new Driver("Anuar", " "))) caught++;
        check(8, "Invalid constructor inputs rejected", caught == 7, caught + "/7 threw IllegalArgumentException");
    }

    private static void testTruckInvalidCapacityValues() {
        int caught = 0;
        if (throwsIllegalArg(() -> new Truck("Volvo", 2020, 0.0, 3))) caught++;
        if (throwsIllegalArg(() -> new Truck("Volvo", 2020, -5.0, 3))) caught++;
        if (throwsIllegalArg(() -> new Truck("Volvo", 2020, Double.NaN, 3))) caught++;
        if (throwsIllegalArg(() -> new Truck("Volvo", 2020, Double.POSITIVE_INFINITY, 3))) caught++;
        check(9, "Truck rejects invalid capacity values", caught == 4, caught + "/4 rejected");
    }

    private static void testMotorcycleWithSidecar() {
        Motorcycle m = new Motorcycle("Ural", 2018, true);
        String out = captureOutput(m::displayInfo);
        boolean ok = m.hasSidecar() && out.contains("Sidecar: Yes") && out.contains("Ural (2018)");
        check(10, "Motorcycle with sidecar displays Yes", ok, "Sidecar: Yes present");
    }

    private static void testMainRunsWithoutError() {
        String out = captureOutput(() -> Main.main(new String[0]));
        boolean ok = out.contains("Toyota Camry")
                && out.contains("Honda CB500F")
                && out.contains("Volvo FH16")
                && out.contains("Hyundai Sonata")
                && out.contains("Driver: none assigned")
                && out.contains("share same Driver instance: true");
        check(11, "Main runs end-to-end with expected output", ok, "fleet, null, and sharing verified");
    }

    private static boolean throwsIllegalArg(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }
}

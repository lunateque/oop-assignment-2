# Vehicle Management System - CS 2155 OOP Assignment 2

Console program in Java demonstrating abstract classes, inheritance, `super` constructor chaining, method overriding, access modifiers (`private`, `protected`, package-private default), aggregation with shared object references, safe `null` handling, and polymorphic dispatch over a `Vehicle[]` array.

- **Course:** CS 2155 Object-Oriented Programming (Astana IT University)
- **Group:** MCS-2601
- **Student:** Anuar Sakenov (Barcode: 260974)
- **Instructor:** Alexey Fedenko

## Project Structure

```text
src/
  Vehicle.java     # Abstract base class (protected brand, default year, private driver)
  Car.java         # Subclass with doors and fuelType
  Motorcycle.java  # Subclass with hasSidecar
  Truck.java       # Subclass with capacity (t) and numAxles
  Driver.java      # Driver entity shared across multiple vehicles
  Main.java        # Fleet demo using a single Vehicle[] array and null driver check
  TestRunner.java  # Standalone 11-check verification suite (no external libraries)
uml_class_diagram.svg
```

## Build and Run

Requires JDK 17+ (tested on Temurin OpenJDK 21.0.13.1). No external libraries are used.

```bash
# Compile
javac -Xlint:all -Werror -d out src/*.java

# Run main demo
java -cp out Main

# Run automated checks
java -cp out TestRunner
```

## Design Notes

- **Access modifiers on `Vehicle`:** `brand` is `protected` (readable in subclasses even across packages), `year` has default package-private access (readable within the same package), and `driver` is `private` (accessed via `getDriver()` / `setDriver()`).
- **Aggregation and sharing:** `Driver` objects are created independently and assigned via `setDriver(Driver)`. In `Main`, one `Driver` instance (`primaryDriver`) is shared by both `car` and `truck` (`car.getDriver() == truck.getDriver()` is `true`).
- **Null safety:** `Vehicle.displayAssignedDriver()` checks for `driver == null` before calling `displayDriverInfo()`, printing `Driver: none assigned` instead of throwing a `NullPointerException`.

## Class Diagram

![UML Class Diagram](uml_class_diagram.svg)

# Medic Vault Java-Only

Medic Vault is a Java-only patient record system built with the JDK and Swing. This folder is standalone and contains only the Java project.

## Features

- Patient registration with medical history notes
- Appointment scheduling
- Prescription creation
- Billing with unpaid/paid tracking
- Abstract base record model for inheritance and polymorphism
- Custom exception handling with local file serialization
- Generic recent activity log using collections
- Background report export using a Java thread and lambda
- Local persistence to `storage/medivault-desktop.dat`
- Two run modes:
  - Desktop UI
  - Console UI

## Syllabus Fit

This version is aligned to the Java syllabus in your PDF.

- OOP, inheritance, polymorphism
- Swing GUI programming
- Lambda expressions and threading
- Exception handling and assertions
- File I/O and object serialization
- Collections and generics

Detailed mapping: [SYLLABUS_MAPPING.md](/Users/priyanshukumar/Desktop/javacodes/Java%20Project/MedicVault-JavaOnly/SYLLABUS_MAPPING.md)

## Run

From this `MedicVault-JavaOnly` folder:

```bash
mvn package
java -jar target/medivault-desktop-1.0.0.jar
```

For console mode:

```bash
java -jar target/medivault-desktop-1.0.0.jar --cli
```

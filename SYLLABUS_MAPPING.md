# Medic Vault Java Syllabus Mapping

This project was aligned to the Java syllabus found on pages 11 and 12 of `/Users/priyanshukumar/Downloads/All_Merged_Syllabus.pdf`.

## Unit Mapping

- Unit I: Java basics
  - Entry points, variables, control flow, methods, and enums are used across `app/`, `model/`, and `service/`.
- Unit II: Arrays, strings, class and object
  - Patient registration and prescription parsing use strings and array-style splitting in [ConsoleMain.java](/Users/priyanshukumar/Desktop/javacodes/Java%20Project/MedicVault-JavaOnly/src/main/java/com/medivault/app/ConsoleMain.java:17).
  - Patient reports use `StringBuilder` in [MediVaultService.java](/Users/priyanshukumar/Desktop/javacodes/Java%20Project/MedicVault-JavaOnly/src/main/java/com/medivault/service/MediVaultService.java:127).
- Unit III: Inheritance and polymorphism
  - `Appointment`, `Prescription`, and `BillingRecord` extend the abstract base class `VaultRecord`.
  - Swing inheritance is shown by `MediVaultDesktopApp extends JFrame`.
- Unit IV: Functional interface, lambda expressions, threads, nested class
  - Swing action listeners use lambdas in `MediVaultDesktopApp`.
  - Patient report export runs on a background thread.
  - `MediVaultService.VaultStatistics` is a static nested class.
- Unit V: Exceptions, assertions, I/O, serialization
  - `MedicVaultException` is a custom exception.
  - Assertions protect report invariants in `MediVaultService`.
  - Object serialization is used in `storage/`.
  - Text report export demonstrates file output.
- Unit VI: Collections and generics
  - `HashMap`, `ArrayList`, `TreeSet`, and `Deque` are used in the service layer.
  - `RecentActivityLog<T>` demonstrates a custom generic class.
  - Wildcard generics are used in record formatting methods.

## Why Medic Vault Fits

- It is a real-world healthcare record project.
- It demonstrates both console and GUI programming.
- It uses OOP, file handling, exception handling, Swing, collections, and generics in one codebase.
- It is appropriate for practical lab demonstrations and viva explanations.

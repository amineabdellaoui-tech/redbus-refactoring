# RedBus Console: refactoring project

**Course:** Software Engineering, UM6P College of Computing
**Team:** Amine Abdellaoui, Housam El Gouina

This repository is a refactoring of the [Java RedBus Console Application](https://github.com/pratik-soneji/Java-RedBus-Console-Application) by Pratik Soneji, a console bus ticket booking system (admin and user roles, bus management, seat booking, UPI payment simulation, cancellation, ticket export).

The goal is to improve the design (SOLID, coupling/cohesion, design patterns) **without changing the behaviour** of the program. The original history is kept: commit `488253c` is the original code.

## Work split

| Part | Owner | Scope | Branch |
|---|---|---|---|
| A | Amine Abdellaoui | bus fleet, administration, user accounts, payment | `amine/admin` |
| B | Housam El Gouina | bus search, booking, cancellation, tickets | `housam/booking` |

Each finished step is merged into `refactoring` only when the characterization test prints `OK`.

## Documents

- [`docs/DIAGNOSTIC.md`](docs/DIAGNOSTIC.md): problems found in the original code, with line numbers
- [`docs/uml/`](docs/uml/): class diagrams (Mermaid sources and PNG)
- [`.github/workflows/ci.yml`](.github/workflows/ci.yml): CI, runs the tests and the regression test on every push and pull request

## Requirements

- JDK 17 or newer
- Maven (only to build the jar and run the JUnit tests)

## Build, run, test

```bash
mvn package                                   # compile and run the JUnit 5 tests
java -jar target/redbus-console-1.0-SNAPSHOT.jar
```

Without Maven (JDK only):

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out com.redbus.app.RedBusApp
```

Default accounts: admin `admin` / `admin`, user `a` / `a`.

## Safety net (characterization test)

```bash
sh scripts/check_baseline.sh        # Linux / macOS
scripts\check_baseline.bat          # Windows
```

It replays `scripts/baseline/scenario.txt` line by line and compares the output with `scripts/baseline/expected-output.txt`, recorded on the original code. It must print `OK: output identical to baseline` after every refactoring step. It only needs the JDK.

## Project structure

```
src/main/java/com/redbus/
  app/          RedBusApp (entry point, creates and connects the objects)
  model/        Bus and subclasses, BusType, BusBuilder, Seat, User, Ticket, ...
  pricing/      FarePolicy, PerKmFare
  repository/   BusRepository, UserRepository and in-memory versions
  service/      AuthService (+ registration checks), AdminService (+ proxy), BookingService, ...
  payment/      PaymentMethod, UpiPayment (adapter), UpiGatewaySimulator
  ui/           ConsoleMenu, AdminConsole and its screens, UserAuthConsole, BusPrinter, DateInput
  exception/    BusException, ValidationException, AccessDeniedException
src/test/java/  JUnit tests
scripts/        characterization test
docs/           diagnostic, UML
```

## Status

Part A is refactored, part B is in progress. CI runs on GitHub Actions.

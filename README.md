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

## How to use

When the program starts it shows the main menu:

```
1. Admin Login      2. User Menu      3. Exit
```

**Admin** (login `admin` / `admin`):

| Option | What it does |
|---|---|
| 1. Add New Bus Route | asks number, driver, type (A = AC, B = AC Sleeper, C = Express, D = Normal), route, date, time, seats, km |
| 2. View All Buses | lists every bus with its free seats |
| 3. View All Bookings | lists the tickets of each user |
| 4. Update Bus | changes the driver, route, date and time of a bus (booked seats are kept) |
| 5. delete Bus | removes a bus |
| 6. Logout | back to the main menu |

**User** (`2. User Menu`): log in with `a` / `a` or register a new account (email and 10-digit phone are checked). Then:

| Option | What it does |
|---|---|
| 1. Search & Book a Bus | source and destination (sample bus: `a` to `b`, today 10:30), date, number of tickets, seats, passengers, UPI payment; the ticket can be saved to `Ticket_RedBus.txt` |
| 2. View My Booking Details | shows your tickets |
| 3. Cancel Booking | cancels a ticket (only more than 4 hours before departure) |
| 4. Logout | back to the main menu |

A booking is only possible more than 2 hours before departure. The system keeps at most 2 buses and 2 users, like the original program.

## Design patterns used

| Pattern | Classes | Part |
|---|---|---|
| Strategy | `FarePolicy`, `PerKmFare` | A |
| Builder | `BusBuilder`, `TicketBuilder` | A, B |
| Factory Method | `BusType.create()` | A |
| Proxy | `SecuredAdminService` | A |
| Chain of Responsibility | `RegistrationCheck` and its checks | A |
| Adapter | `UpiPayment` over `UpiGatewaySimulator` | A |
| Command | `ConsoleMenu`, `MenuCommand`, admin screens | A, B |
| Template Method | `BusPrinter`, `BusChangeScreen` | A |
| State | `TicketState`, `PendingState`, `ConfirmedState`, `CancelledState` | B |
| Facade | `BookingFacade` | B |
| Observer | `BookingObserver` | B |

The full list of problems and fixes is in [`docs/DIAGNOSTIC.md`](docs/DIAGNOSTIC.md).

## Project structure

```
src/main/java/com/redbus/
  app/          RedBusApp (entry point, creates and connects the objects)
  model/        Bus and subclasses, BusType, BusBuilder, Seat, User, Passenger, Gender,
                Ticket, TicketBuilder, TicketState and its states, TicketPrinter, TicketExporter
  pricing/      FarePolicy, PerKmFare
  repository/   BusRepository, UserRepository and in-memory versions
  service/      AuthService (+ registration checks), AdminService (+ proxy),
                BookingFacade, BookingService, BusSearchService, SeatSelectionService,
                PassengerInputService, PaymentService, BookingTimeValidator, BookingObserver
  payment/      PaymentMethod, UpiPayment (adapter), UpiGatewaySimulator
  ui/           ConsoleMenu, AdminConsole and its screens, UserAuthConsole, BusPrinter, DateInput
  exception/    BusException, ValidationException, AccessDeniedException
src/test/java/  98 JUnit 5 tests
scripts/        characterization test
docs/           diagnostic, UML
```

## Status

Both parts are refactored and merged. 98 JUnit tests pass, the characterization test prints `OK`, and CI runs on GitHub Actions for every push and pull request. Some known limits (bugs of the original code kept on purpose, work left) are listed in `docs/DIAGNOSTIC.md`.

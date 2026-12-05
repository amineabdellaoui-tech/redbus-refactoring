# Diagnostic of the Original RedBus Code

**Project:** RedBus console application refactoring (Software Engineering course)

**Team:**
- **Housam El Gouina**: Part B
- **Amine Abdellaoui**: Part A

**Code analysed:** The original code on `main` (tag `legacy`). All line numbers below refer to the original code.

## How to read this document

Each problem is given with its file, its original line numbers, the course notion it relates to, the planned refactoring and the status of the fix (with the commit).

**Rule for every fix:** A refactoring must not change what the program prints (`scripts\check_baseline` must print OK). Problems whose fix would change the output are listed as *bugs kept on purpose* and are fixed at the end with TDD.

| Part | Owner | Scope |
|---|---|---|
| A | Amine Abdellaoui | Bus fleet, administration, user accounts, payment |
| B | Housam El Gouina | Bus search, booking, cancellation, tickets |

---

## Part A: Bus fleet, administration, user accounts, payment (Amine)

Line numbers refer to the original code (tag `legacy`, commit `488253c`).

### A.1 SOLID violations

| Principle | Evidence | File:lines |
|---|---|---|
| SRP | `Admin` reads the console, checks the credentials, applies the business rules and writes in the storage arrays | `Admin.java:6-300` |
| SRP | `BookingService` also contains user registration, login and the auth menu (nothing to do with booking) | `BookingService.java:40-177` |
| SRP | `Bus`, its 4 subclasses and `User` print to the console (`show`, `showDetails`, `adminViewAllBus`, `showUser`) | `Bus.java:72-94`, `AcBus.java:21-33`, `User.java:20-26` |
| SRP | `UpiPay` mixes the payment and the thread synchronisation | `Payment.java:11-65` |
| OCP | `switch` on the bus type letter: a new bus type means editing `Admin` | `Admin.java:146-167` |
| OCP | main menu and admin menu are `switch` statements, an option = edit the method | `Admin.java:38-68`, `RedBusApp.java:34-47` |
| LSP | `Admin extends BookingService` and `RedBusApp extends BookingService` only to reach static fields. `Admin.showMenu()` overrides the *user* menu with the *admin* menu, so an `Admin` cannot be used where a `BookingService` is expected | `Admin.java:6`, `Admin.java:22`, `RedBusApp.java:3` |
| ISP | `Payment` interface carries a useless constant `String s = "Pending"` | `Payment.java:5-9` |
| DIP | business code creates concrete classes everywhere: `new AcBus(...)` in `Admin`, `new UpiPay(...)` + two threads in `BookingService`, `new BookingService()` in `RedBusApp` | `Admin.java:149-165`, `BookingService.java:383-385`, `RedBusApp.java:77` |

### A.2 Coupling and cohesion

| Kind | Evidence | File:lines |
|---|---|---|
| Common coupling | `public static String userName, password, UserId, Email` and `public static long phoneNum` written by login/register | `BookingService.java:12-13` |
| Common coupling | `static Bus busArray[]`, `busCount`, `userArray[]`, `userCount` shared by `BookingService`, `Admin` and `RedBusApp` | `BookingService.java:24-29`, `Admin.java:169-170`, `RedBusApp.java:16,20` |
| Common coupling | mutable static prices `perKmPrice` with public static setters | `AcBus.java:4,34`, `AcSleeper.java:3,32`, `ExpressBus.java:4,34`, `NormalBus.java:4,35` |
| Content coupling | other classes read/write fields directly: `departureTimeHour` is public, `availableSeatsArray`, `departureDate`, `isBooked`, `seatNo`, `tickets` are package/protected and used from outside | `Bus.java:9-15`, `Seat.java:2-4`, `User.java:8`, `Admin.java:192` |
| Control coupling | the bus type letter (`'A'..'D'`) decides which class is created | `Admin.java:88,146` |
| Stamp coupling | the `Bus` constructor receives 12 values, `busType` is passed and then ignored (`this.busType=type`) | `Bus.java:20-21`, `AcBus.java:11` |
| Logical cohesion | `Admin` groups all admin actions + input parsing + date parsing in one class | `Admin.java` |
| Temporal cohesion | `RedBusApp` static initializer fills the static arrays of another class at class loading | `RedBusApp.java:5-21` |

### A.3 Code smells

| Smell | Evidence | File:lines |
|---|---|---|
| Duplicated code | `calculateFare` and `adminViewAllBus` are copied in the 4 subclasses | `AcBus.java:14-33`, `AcSleeper.java:12-31`, `ExpressBus.java:14-33`, `NormalBus.java:15-34` |
| Duplicated code | the date input loop is copied in add and update | `Admin.java:97-117`, `Admin.java:224-243` |
| Long method | `addNewBusRoute` 104 lines, `updateBus` 74 lines, `showMenu` 49 lines | `Admin.java:71-174`, `199-272`, `22-70` |
| Long parameter list | 12 parameter constructors in `Bus` and all subclasses | `Bus.java:20` |
| Primitive obsession | bus types and states are `String` / `char` | `AcBus.java:5`, `Admin.java:88` |
| Magic numbers | prices `3`, `4.5`, `2`, `1.5`, array sizes `2` | bus subclasses line 3-4, `BookingService.java:24,29` |
| Data class / dead code | `User` setters never used, `Seat.getSeatNumber()` package-private | `User.java:34-40` |
| Speculative generality | `BusException` declared and caught but never thrown | `Admin.java:51,58,199,273` |
| Threads started in constructors | `start()` in the constructor leaks `this` | `ProdConsumProb.java:6,25` |

### A.4 Bugs found and what happened to them

During the refactoring the behaviour had to stay the same, so these bugs were first kept and listed here. They were fixed at the end, three of them with TDD (a failing test first, then the fix).

| # | Bug | File:lines | Status |
|---|---|---|---|
| 1 | Registration: an extra `sc.nextLine()` eats the first line typed for the username | `BookingService.java:102` | fixed with TDD (commits "Red" / "Green") |
| 2 | Updating a bus puts the available seats back to the total, even if tickets were booked | `Admin.java:263` | fixed with TDD (commits "Red" / "Green") |
| 3 | Admin menu crashes with `InputMismatchException` if the input is not a number | `Admin.java:36` | fixed by `ConsoleMenu` (reads the choice safely) |
| 4 | Deleting a bus that is not the last one leaves a `null` slot, the last bus becomes invisible | `Admin.java:288-289` | gone with the repository (a list) |
| 5 | Payment threads run at the same time as the ticket printing, messages get mixed | `BookingService.java:383-385` | fixed by `UpiPayment` (waits for the threads) |
| 6 | Typos in messages: "Enter Hour (0-59)" for minutes, "Recieved", "Cannot add new busArray[i]" | `Admin.java:121`, bus subclasses | fixed, baseline recorded again |
| 7 | Cancelling the first of two tickets leaves an empty slot in `User.tickets`: "your bookings" says (1) but shows nothing, and the next booking overwrites the second ticket | `BookingService.java:661-662`, `User.java:46-52` | fixed with TDD (`User.removeTicket`, commits "Red" / "Green") |

---

## Part B: Bus search, booking, cancellation, tickets (Housam)

**Files analysed:** `BookingService.java` (712 lines), `Ticket.java` (170 lines), `Passenger.java` (34 lines), `BookingStatus.java` (3 lines).

**Line numbers refer to the original code on `main` (tag `legacy`).**

### 1. Summary

| File | Main problems | Notions |
|---|---|---|
| `BookingService` | God class, static state, `instanceof` chain, hard-coded payment, fixed arrays, I/O mixed with logic, non-testable time rules | SRP, OCP, LSP, DIP, common coupling, Facade |
| `Ticket` | Prints and writes files itself, duplicated code, status changed by display methods, 10-parameter constructor | SRP, DRY, State, DIP |
| `Passenger` | Weak encapsulation, no validation, inconsistent access modifiers | Encapsulation |
| `BookingStatus` | Plain enum, transitions scattered in other classes, `Cancelled` never used | State |

### 2. `BookingService.java`

| # | Lines | Problem | Notion | Planned commit | Status |
|---|---|---|---|---|---|
| B1 | 9-712 | **God class:** login and registration, search, seat selection, passenger input, fare, payment, ticket creation, cancellation, date rules, menus and validation in one class | SRP, high cohesion lost | Split `BookingService` behind `BookingFacade` | Done: `BookingFacade` (`276c1b8`), then services extracted (`608030d`, `cf32db4`, `4ad7391`, `f21b942`, `e4bad5f`) and injected (`71c00fa`) |
| B2 | 304-318 | **`instanceof` chain** with casts to call `calculateFare()`. Adding a bus type means editing this method | OCP, LSP | Use polymorphism for fare calculation | Done: `743d19d` |
| B3 | 12-14, 16, 27 | **Public static mutable state** (`userName`, `password`, `source`, `destination`, `phoneNum`, `searchBusCount`) and a static `Scanner`. Values live in globals instead of local variables | Common coupling, DIP | Remove static state from `BookingService` | Done: `4d9b92f` (only constants are static now) |
| B4 | 31, 35, 184, 213 | **Fixed arrays** `searchedBus[2]`: a search shows at most 2 buses, and extra results are silently dropped | Code smell | Replace fixed arrays with lists | Done: `f4b2657` |
| B5 | 374-394 | **Hard-coded payment:** `switch` on the option and `new UpiPay(...)` inside the booking method. Another payment method means editing this code | OCP, DIP | Use Amine's `PaymentMethod` | Done: `PaymentMethod` (Amine, `41f8e0c`) and `PaymentService` (`f21b942`) |
| B6 | 323-432 | **Long method** `selectSeats()` (about 110 lines): ticket count, seats, passengers, fare, date, confirmation, payment, ticket, download and seat update | SRP, long method | Part of the `BookingFacade` split | Partly: seats, passengers and payment moved out (`4ad7391`, `cf32db4`, `f21b942`), `selectSeats()` is still about 95 lines |
| B7 | 416-417 | **Hard-coded reactions to a confirmed booking:** display and download are called directly after creating the ticket | OCP | Notify listeners when a booking is confirmed (Observer) | Done: `d3448d5`, tested in `af9eeb0` |
| B8 | 20-21, 409, 472, 497, 486, 505 | **Time rules use `new Date()` directly** (2h booking rule, 4h cancellation rule), so they cannot be tested at a fixed instant | DIP, testability | Inject a `Clock` for the 2h / 4h rules | Done: `1265602`, tests in `3966a23` |
| B9 | 467-493, 495-512 | **Query methods that print:** `canBookTicket` and `ticketCancelable` return a boolean but also write to the console | SRP | Clock commit (same methods) | Partly: rules moved to `BookingTimeValidator` (`e4bad5f`), they still print because the output must stay the same |
| B10 | 688-709 (also 167-175) | **Menu as a `switch`:** a new option means editing the switch | OCP | Use `ConsoleMenu` for the user menu (Command) | Done: `45e096b` |
| B11 | 251, 360, 423-424, 655-656 | **Content coupling:** the service reads and writes `isBooked`, `seatNo`, `availableSeatsArray` and `availbleSeats` directly on other classes (depends on Amine's encapsulation of `Bus` and `Seat`) | Content coupling, Law of Demeter | Adapt to Amine's encapsulation of `Bus` and `Seat` | Done: getters and `reserveSeats` / `releaseSeats` (Amine, `4097fc1`) |
| B12 | 358-362 and 653-658 | **Duplicated code:** releasing seats written twice | DRY | Part of the facade split | Not done: seat release is still written twice (`selectSeats` and cancellation) |
| B13 | 536-557 | **Duplicated date parsing**, same loop as in `Admin` | DRY | Out of scope, mention only | Out of scope |
| B14 | 403 | **Magic numbers** (`90000`, `10000`) for a random ticket ID, which can collide | Code smell | Optional | Not done (optional) |
| B15 | 40-62, 235-295 | **Validation mixed with console output**, so it cannot be reused or tested | SRP | Part of the facade split | Done: `InputValidator` (`eacfda7`) and `PassengerInputService` (`cf32db4`) |

**Bugs to keep on purpose** (fixing them changes the output, so they are fixed at the end with TDD):

- **Lines 371-399:** if the user answers "n", the seats marked booked at line 251 are never released.
- **Lines 386-402:** an invalid UPI ID prints an error, but the ticket is still created.
- **Lines 383-385:** the payment threads are started but never joined, so the ticket is created before payment finishes.
- **Line 661:** cancellation removes the ticket from the array and never sets `Cancelled`.

### 3. `Ticket.java`

| # | Lines | Problem | Notion | Planned commit | Status |
|---|---|---|---|---|---|
| T1 | 51-93, 94-157 | **Two responsibilities in the domain class:** `showTicket()` prints to the console and `downloadTicket()` writes a file | SRP, DIP | Separate ticket printing and export | Done: `TicketPrinter` and `TicketExporter` (`6036c56`, `e3fc648`) |
| T2 | 51-93 vs 94-157 | **Duplicated code** (about 90%): passenger list, seat list and layout are written twice. The two outputs differ slightly (`%.2f` vs raw amount, `bus.getBusNo()` vs `busNo`) and the baseline depends on those differences | DRY | Same commit; keep both formats exactly | Done: shared `TicketFormat` (`5a537f9`), both outputs unchanged |
| T3 | 87, 101 | **Display methods change state:** `status = Confirmed` is set inside `showTicket()` and `downloadTicket()`, so a ticket is confirmed only because someone displays it | State, SRP | Add State pattern for ticket status (behavior kept) | Done: `0e37058` |
| T4 | 38-49 | **Long parameter list** (10 parameters), easy to mix up (`double ticketId`, two `Date` arguments) | Long parameter list | Optional Builder | Done: `TicketBuilder` (`3a74fdf`) |
| T5 | 58, 113 vs 62, 118 | **`passengers.length` is used before the `null` check**, which would cause a NullPointerException | Robustness | Part of the printing split | Done: printer split (`6036c56`) |
| T6 | 64, 120, 158-167 | **Pointless check:** `hasPassenger(p.getName())` loops over `passengers` to confirm a passenger from `passengers` is in `passengers` (always true) | Code smell, dead logic | Part of the printing split | Done: check removed (`6036c56`) |
| T7 | 10, 28, 41, 109 | **Redundant data:** `busNo` duplicates `bus.getBusNo()` | DRY | Keep output identical (line 109 uses `busNo`) | Kept: the output uses `busNo` |
| T8 | 11 | **Public mutable field** `travelDate` (a mutable `Date`), also read directly in `BookingService` line 646 | Encapsulation | Part of the encapsulation cleanup | Done: `8132f90` |
| T9 | 19-21 | **Getter returns the internal array**, so callers can modify the ticket's seats | Encapsulation | Replace arrays with lists | Done: getters return copies (`6036c56`) |
| T10 | 34-36 | **`getSummary()` is a getter that prints** and returns `void` | Naming, SRP | Printing split | Not done: `getSummary()` still prints (used by the admin booking list) |
| T11 | 96, 150-151 | **Hard-coded file name** `Ticket_RedBus.txt` (each download overwrites the previous one) and console messages inside the export | Code smell, SRP | Printing and export split | Partly: file name in one constant and export in `TicketExporter` (`e3fc648`), each download still overwrites the file |

### 4. `Passenger.java`

| # | Lines | Problem | Notion | Planned commit | Status |
|---|---|---|---|---|---|
| P1 | 2-3 | `protected` fields although `Passenger` has no subclass; two fields declared on one line | Encapsulation | Encapsulation cleanup | Done: `d156240` |
| P2 | 5, 15, 19 vs 23, 27, 31 | **Inconsistent access:** getters are package-private, setters are public | Encapsulation, consistency | Encapsulation cleanup | Done: `d156240` |
| P3 | 9-13 | **No validation** in the constructor: age can be negative, name can be empty, gender can be any string (validation is done in `BookingService` lines 288-294 instead) | Class invariants, cohesion | Encapsulation cleanup | Partly: null checks in the constructor (`d156240`), name and gender checked in `PassengerInputService` (`cf32db4`, tests in `048c762`) |
| P4 | 23-33 | **Unneeded setters:** nothing ever modifies a passenger after creation, so the class can be immutable | Immutability | Make `Passenger` immutable | Done: `d156240` |
| P5 | 3 | **Gender as a `String`**, where a fixed set of values (`M`, `F`, `O`) fits an enum | Code smell | Consider an enum for gender | Done: `903bffb`, `cdbe3d4` |

### 5. `BookingStatus.java`

| # | Lines | Problem | Notion | Planned commit | Status |
|---|---|---|---|---|---|
| S1 | 2 | **Plain enum without behavior:** the transitions (Pending to Confirmed to Cancelled) are implicit and spread over `Ticket` (lines 87, 101) and `BookingService` (lines 411, 420) | State | State pattern for ticket status | Done: `0e37058` |
| S2 | 2 | **`Cancelled` is never used** anywhere in the code | Dead code / incomplete model | State pattern for ticket status | Partly: `Ticket.cancel()` exists, but the cancellation still removes the ticket (bug kept on purpose) |
| S3 | 2 | Constants not in `UPPER_CASE` (the printed text must stay `Pending`, `Confirmed`, so any renaming must keep `toString()` output) | Naming conventions | Keep printed status text unchanged | Kept: the printed text must stay `Pending` / `Confirmed` |

### 6. Coupling and cohesion (metrics to confirm in the report)

- `BookingService` depends on at least 12 classes (`Bus`, `AcBus`, `AcSleeper`, `ExpressBus`, `NormalBus`, `User`, `Seat`, `Passenger`, `Ticket`, `BookingStatus`, `UpiPay`, `UserUpiPay`, `UserUpiPayResponse`): **high efferent coupling**.
- `BookingService` is also extended by `Admin` and `RedBusApp` (inheritance misuse, handled in Amine's step 5).
- **Cohesion:** `BookingService` is low (about 8 unrelated responsibilities); `Passenger` and `BookingStatus` are cohesive but too weak.
- Before and after numbers (lines per class, methods per class, dependencies) are given in the report.

### 7. Order we followed

1. State for ticket status (T3, S1), then printing and export split (T1, T2, T5, T6, T9).
2. `Passenger` immutable (P1, P2, P4).
3. Polymorphism for fares (B2), no static state (B3), lists for the search results (B4).
4. `BookingFacade` (B1).
5. Clock for the 2h / 4h rules (B8), Observer (B7), `ConsoleMenu` (B10).
6. `Gender` enum (P5), `TicketBuilder` (T4), travel date encapsulated (T8).
7. Services extracted from `BookingService` (B1, B6, B9, B15).
8. JUnit tests added along the way (time rules, observers, passenger, printer, exporter).

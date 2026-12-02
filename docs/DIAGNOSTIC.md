# Diagnostic of the Original RedBus Code

**Project:** RedBus console application refactoring (Software Engineering course)

**Team:**
- **Housam El Gouina** — Part B
- **Amine Abdellaoui** — Part A

**Code analysed:** The original code on `main` (tag `legacy`). All line numbers below refer to the original code.

## How to read this document

Each problem is given with its file, its original line numbers, the course notion it relates to, the planned refactoring, and the status of the fix.

**Rule for every fix:** A refactoring must not change what the program prints (`scripts\check_baseline` must print OK). Problems whose fix would change the output are listed as *bugs kept on purpose* and are fixed at the end with TDD.

| Part | Owner | Scope |
|---|---|---|
| A | Amine Abdellaoui | Bus fleet, administration, user accounts, payment |
| B | Housam El Gouina | Bus search, booking, cancellation, tickets |

---

## Part A: Bus fleet, administration, user accounts, payment (Amine)

> **To be completed by Amine.** Suggested table columns: `# | file and lines | problem | notion | planned commit | status`.

Files in scope: `Bus` and its 4 subclasses, `Seat`, `User`, `RedBusApp`, `Admin`, `Payment`, `ProdConsumProb`.

Points already visible in the original code:
- Duplicated `calculateFare` / `adminViewAllBus` in the 4 bus subclasses.
- Static per-km prices.
- `switch` on the bus type in `Admin.addNewBusRoute`.
- `Admin` and `RedBusApp` inheriting from `BookingService`.
- Fixed arrays `busArray[2]` / `userArray[2]`.
- Hard-coded admin credentials.
- `UpiPay` mixing payment and producer-consumer code.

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
| B1 | 9–712 | **God class:** login and registration, search, seat selection, passenger input, fare, payment, ticket creation, cancellation, date rules, menus and validation in one class | SRP, high cohesion lost | Split `BookingService` behind `BookingFacade` | BookingFacade introduced — `276c1b8` |
| B2 | 304–318 | **`instanceof` chain** with casts to call `calculateFare()`. Adding a bus type means editing this method | OCP, LSP | Use polymorphism for fare calculation | Implemented — `743d19d` |
| B3 | 12–14, 16, 27 | **Public static mutable state** (`userName`, `password`, `source`, `destination`, `phoneNum`, `searchBusCount`) and a static `Scanner`. Values live in globals instead of local variables | Common coupling, DIP | Remove static state from `BookingService` | Implemented — `4d9b92f` |
| B4 | 31, 35, 184, 213 | **Fixed arrays** `searchedBus[2]`: a search shows at most 2 buses, and extra results are silently dropped | Code smell | Replace fixed arrays with lists | Implemented — `f4b2657` |
| B5 | 374–394 | **Hard-coded payment:** `switch` on the option and `new UpiPay(...)` inside the booking method. Another payment method means editing this code | OCP, DIP | Use Amine's `PaymentMethod` | Implemented through Amine's payment changes — exact commit hash to verify |
| B6 | 323–432 | **Long method** `selectSeats()` (about 110 lines): ticket count, seats, passengers, fare, date, confirmation, payment, ticket, download and seat update | SRP, long method | Part of the `BookingFacade` split | BookingFacade introduced — `276c1b8`; further extraction not claimed |
| B7 | 416–417 | **Hard-coded reactions to a confirmed booking:** display and download are called directly after creating the ticket | OCP | Notify listeners when a booking is confirmed (Observer) | Planned — not yet implemented |
| B8 | 20–21, 409, 472, 497, 486, 505 | **Time rules use `new Date()` directly** (2h booking rule, 4h cancellation rule), so they cannot be tested at a fixed instant | DIP, testability | Inject a `Clock` for the 2h / 4h rules | Planned — not yet implemented |
| B9 | 467–493, 495–512 | **Query methods that print:** `canBookTicket` and `ticketCancelable` return a boolean but also write to the console | SRP | Clock commit (same methods) | Planned — not yet implemented |
| B10 | 688–709 (also 167–175) | **Menu as a `switch`:** a new option means editing the switch | OCP | Use `ConsoleMenu` for the user menu (Command) | Planned — not yet implemented |
| B11 | 251, 360, 423–424, 655–656 | **Content coupling:** the service reads and writes `isBooked`, `seatNo`, `availableSeatsArray` and `availbleSeats` directly on other classes (depends on Amine's encapsulation of `Bus` and `Seat`) | Content coupling, Law of Demeter | Adapt to Amine's encapsulation of `Bus` and `Seat` | Addressed through integration with Amine's changes — exact commit hash to verify |
| B12 | 358–362 and 653–658 | **Duplicated code:** releasing seats written twice | DRY | Part of the facade split | Not independently verified as fixed |
| B13 | 536–557 | **Duplicated date parsing**, same loop as in `Admin` | DRY | Out of scope, mention only | Out of scope |
| B14 | 403 | **Magic numbers** (`90000`, `10000`) for a random ticket ID, which can collide | Code smell | Optional | Optional |
| B15 | 40–62, 235–295 | **Validation mixed with console output**, so it cannot be reused or tested | SRP | Part of the facade split | Not independently verified as fixed |

**Bugs to keep on purpose** (fixing them changes the output, so they are fixed at the end with TDD):

- **Lines 371–399:** if the user answers "n", the seats marked booked at line 251 are never released.
- **Lines 386–402:** an invalid UPI ID prints an error, but the ticket is still created.
- **Lines 383–385:** the payment threads are started but never joined, so the ticket is created before payment finishes.
- **Line 661:** cancellation removes the ticket from the array and never sets `Cancelled`.

### 3. `Ticket.java`

| # | Lines | Problem | Notion | Planned commit | Status |
|---|---|---|---|---|---|
| T1 | 51–93, 94–157 | **Two responsibilities in the domain class:** `showTicket()` prints to the console and `downloadTicket()` writes a file | SRP, DIP | Separate ticket printing and export | Implemented — exact commit hash to verify |
| T2 | 51–93 vs 94–157 | **Duplicated code** (about 90%): passenger list, seat list and layout are written twice. The two outputs differ slightly (`%.2f` vs raw amount, `bus.getBusNo()` vs `busNo`) and the baseline depends on those differences | DRY | Same commit; keep both formats exactly | Implemented with the printing/export separation — exact commit hash to verify |
| T3 | 87, 101 | **Display methods change state:** `status = Confirmed` is set inside `showTicket()` and `downloadTicket()`, so a ticket is confirmed only because someone displays it | State, SRP | Add State pattern for ticket status (behavior kept) | Implemented — exact commit hash to verify |
| T4 | 38–49 | **Long parameter list** (10 parameters), easy to mix up (`double ticketId`, two `Date` arguments) | Long parameter list | Optional Builder | Optional |
| T5 | 58, 113 vs 62, 118 | **`passengers.length` is used before the `null` check**, which would cause a NullPointerException | Robustness | Part of the printing split | Addressed in printing/export work — exact commit hash to verify |
| T6 | 64, 120, 158–167 | **Pointless check:** `hasPassenger(p.getName())` loops over `passengers` to confirm a passenger from `passengers` is in `passengers` (always true) | Code smell, dead logic | Part of the printing split | Addressed in printing/export work — exact commit hash to verify |
| T7 | 10, 28, 41, 109 | **Redundant data:** `busNo` duplicates `bus.getBusNo()` | DRY | Keep output identical (line 109 uses `busNo`) | No separate fix recorded |
| T8 | 11 | **Public mutable field** `travelDate` (a mutable `Date`), also read directly in `BookingService` line 646 | Encapsulation | Part of the encapsulation cleanup | Not independently verified as fixed |
| T9 | 19–21 | **Getter returns the internal array**, so callers can modify the ticket's seats | Encapsulation | Replace arrays with lists | Not independently verified as fixed |
| T10 | 34–36 | **`getSummary()` is a getter that prints** and returns `void` | Naming, SRP | Printing split | Addressed in printing/export work — exact commit hash to verify |
| T11 | 96, 150–151 | **Hard-coded file name** `Ticket_RedBus.txt` (each download overwrites the previous one) and console messages inside the export | Code smell, SRP | Printing and export split | Addressed in printing/export work — exact commit hash to verify |

### 4. `Passenger.java`

| # | Lines | Problem | Notion | Planned commit | Status |
|---|---|---|---|---|---|
| P1 | 2–3 | `protected` fields although `Passenger` has no subclass; two fields declared on one line | Encapsulation | Encapsulation cleanup | Not independently verified as fixed |
| P2 | 5, 15, 19 vs 23, 27, 31 | **Inconsistent access:** getters are package-private, setters are public | Encapsulation, consistency | Encapsulation cleanup | Not independently verified as fixed |
| P3 | 9–13 | **No validation** in the constructor: age can be negative, name can be empty, gender can be any string (validation is done in `BookingService` lines 288–294 instead) | Class invariants, cohesion | Encapsulation cleanup | Not independently verified as fixed |
| P4 | 23–33 | **Unneeded setters:** nothing ever modifies a passenger after creation, so the class can be immutable | Immutability | Make `Passenger` immutable | Implemented by Amine — `d156240` |
| P5 | 3 | **Gender as a `String`**, where a fixed set of values (`M`, `F`, `O`) fits an enum | Code smell | Consider an enum for gender | Not implemented |

### 5. `BookingStatus.java`

| # | Lines | Problem | Notion | Planned commit | Status |
|---|---|---|---|---|---|
| S1 | 2 | **Plain enum without behavior:** the transitions (Pending to Confirmed to Cancelled) are implicit and spread over `Ticket` (lines 87, 101) and `BookingService` (lines 411, 420) | State | State pattern for ticket status | Implemented with T3 — exact commit hash to verify |
| S2 | 2 | **`Cancelled` is never used** anywhere in the code | Dead code / incomplete model | State pattern for ticket status | Implemented with T3 — exact commit hash to verify |
| S3 | 2 | Constants not in `UPPER_CASE` (the printed text must stay `Pending`, `Confirmed`, so any renaming must keep `toString()` output) | Naming conventions | Keep printed status text unchanged | No separate fix recorded |

### 6. Coupling and cohesion (metrics to confirm in the report)

- `BookingService` depends on at least 12 classes (`Bus`, `AcBus`, `AcSleeper`, `ExpressBus`, `NormalBus`, `User`, `Seat`, `Passenger`, `Ticket`, `BookingStatus`, `UpiPay`, `UserUpiPay`, `UserUpiPayResponse`): **high efferent coupling**.
- `BookingService` is also extended by `Admin` and `RedBusApp` (inheritance misuse, handled in Amine's step 5).
- **Cohesion:** `BookingService` is low (about 8 unrelated responsibilities); `Passenger` and `BookingStatus` are cohesive but too weak.
- Before and after numbers (lines per class, methods per class, dependencies) are to be added in `REPORT-housam.md` on Day 5.

### 7. Planned order

The following is the planned sequence of refactoring tasks. It is not a chronological list of the commits already made; the `Status` columns above identify the implementation progress.

1. Polymorphism for fares (B2).
2. Remove static state (B3).
3. Lists instead of arrays (B4, T9).
4. `BookingFacade` split (B1, B6, B12, B15).
5. State for ticket status (T3, S1).
6. Printing and export split (T1, T2, T5, T6, T10, T11).
7. Observer (B7).
8. Clock (B8, B9).
9. `ConsoleMenu` (B10).
10. JUnit tests for Part B.
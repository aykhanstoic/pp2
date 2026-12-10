# ShelfWise - Task Split (3 People)

This splits the work based on the skeleton currently in `src/shelfwise/`. Every class,
method and field already exists with the right name and signature - nobody needs to add
new classes, just fill in the bodies. Files marked "already complete" need no code, just
reading so you understand what the rest of the team is calling.

This version is rebalanced against the grading rubric (25 points total) - see the table
at the bottom. The first pass split cleanly by package, but that left one person with
roughly half the graded points and another with almost none, because the queue,
processing, persistence and console sections all happened to sit in the same layer.

## Member 1 - Data Model, Persistence & Console

Owns `src/shelfwise/model/`, `src/shelfwise/exception/`, `io/SaveLoadManager.java`,
`ui/ConsoleUI.java` and `Main.java`.

Already complete, no work needed:
- `Book.java`, `Genre.java`, `LogLevel.java`, `LogEntry.java`, `RequestType.java`
- `InsufficientCopiesException.java`, `InsufficientBudgetException.java`

To fill in - the request model:
- `LibraryRequest.java`
  - `toString()`: one readable line with id, member name, type and creation time - used
    by "View Pending Requests" and the activity log.
- `BorrowRequest.java`
  - `getRequiredCopies()`: a map with the single `book` mapped to `1`.
  - `getFee()`: a fixed borrow service fee (pick a constant, e.g. $2.00).
- `ReturnRequest.java`
  - `getRequiredCopies()`: an empty map (a return never needs existing stock to
    succeed).
  - `getFee()`: `daysLate * $0.50` per the brief (0 when not late).
- `ReservationRequest.java`
  - `getRequiredCopies()`: a map with `book` mapped to `1`.
  - `getFee()`: a fixed reservation fee (pick a constant, e.g. $1.50).
- `CourseReadingPackRequest.java`
  - `getRequiredCopies()`: one entry per distinct book in `books`, with the right count
    if the same book appears twice.
  - `getFee()`: sum of a small per-book fee, or one flat pack fee - your choice, just
    write down which one in the report's Key Design Decisions section.

To fill in - persistence, using the pipe/semicolon text format suggested in the brief
(`BUDGET;...`, `BOOK;...;copies`, `REQUEST;TYPE;...`):
- `SaveLoadManager.java`
  - `saveState(file, library)`: write the budget, one line per book's stock (from
    `library.getInventoryManager().getInventorySnapshot()`), and one line per pending
    request (from `library.listPendingRequests()`, in order) with enough fields to
    rebuild it.
  - `loadState(file, library)`: parse the file back, restore inventory/budget via
    `setCopies`/`setBudget`, rebuild each request, then
    `library.replacePendingRequests(...)`. A missing or broken file must be reported
    without changing the current state.

To fill in - the console, menu loop only, no business logic here:
- `ConsoleUI.java`
  - `start()`: start the generator thread, then loop: `printHeader()`, `printMenu()`,
    `readMenuChoice()`, dispatch to the matching `handleXxx()` until Exit (which stops
    the generator and ends the loop).
  - `readMenuChoice()`: never crash on bad input - a non-numeric or out-of-range entry
    should fall through to a friendly message, not an exception.
  - Each `handleXxx()`: read whatever extra input it needs, call into `library` or
    `saveLoadManager`, print the result.
- `Main.java`: build the default catalog (at least 6 books), the `InventoryManager`,
  the list of desks, the `EventLog`, the `Library`, the `RequestGenerator`, the
  `SaveLoadManager` and the `ConsoleUI`; if a file path is given as an argument, load
  it before starting the UI.

Rubric covered: C1 (inheritance), part of A2 (resource differences between request
types), D1 + D2 (persistence), E1 + E2 (console & robustness), part of F2.

Depends on: `Library`'s and `InventoryManager`'s public methods - already fixed in the
skeleton, so this can start immediately without waiting on Member 2 or 3.

## Member 2 - Desks & Inventory

Owns `src/shelfwise/desk/`, `InventoryManager.java` and `EventLog.java` in
`src/shelfwise/service/`.

Already complete, no work needed:
- `IDesk.java` (interface - nothing to implement)

To fill in:
- `InventoryManager.java` - the only class allowed to touch the `copies` map and
  `budget` field directly.
  - `hasCopies(needed)`: true only if every entry in `needed` has at least that many
    copies in `copies`.
  - `removeCopies(needed)`: decrement `copies` for every entry (caller must have
    checked `hasCopies` first).
  - `addCopies(book, quantity)`: increment `copies` for that book.
  - `orderCopies(book, quantity)`: cost = `book.price() * quantity`; if `budget` is too
    low, throw `InsufficientBudgetException`; otherwise subtract the cost and call
    `addCopies`.
  - `addIncome(amount)`: add to `budget`.
  - `getBudget()`: return `budget`.
  - `getInventorySnapshot()`: return a read-only copy of `copies`, never the live map.
  - `getCopiesOf(book)`: current count, or 0 if absent.
  - `setCopies(book, quantity)` / `setBudget(budget)`: plain setters, used only by
    Load State.
- `CirculationDesk.java`
  - `canHandle()`: true only for `BorrowRequest` and `ReturnRequest`.
  - `handle()`: for a borrow, check stock, remove a copy and add the fee to the
    budget, or throw `InsufficientCopiesException`. For a return, add a copy back and
    add the fee (possibly 0) to the budget.
- `ReservationDesk.java`
  - `canHandle()`: true only for `ReservationRequest`.
  - `handle()`: same pattern as a borrow - check stock, remove a copy, add the fee.
- `AcademicServicesDesk.java`
  - `canHandle()`: true only for `CourseReadingPackRequest`.
  - `handle()`: check every book in the pack at once; if any single one is short, the
    whole request fails (throw `InsufficientCopiesException`) - nothing is removed.
- `EventLog.java`
  - `add(item)`: append to `entries`.
  - `last(n)`: the most recent `n` entries, chronological order.
  - `all()`: a copy of `entries`, not the live list.

Rubric covered: B2 (HashMap + encapsulation), C2 (polymorphism/interfaces, no
`instanceof` chains), part of A2, part of F1 (exceptions are thrown here), part of F2
(the generic `EventLog<T>`).

Depends on: Member's own files only - the `LibraryRequest` subclasses' signatures are
already fixed in the skeleton, so this can start immediately.

## Member 3 - Simulation Engine

Owns `RequestGenerator.java` and `Library.java` in `src/shelfwise/service/`.

The smallest file count, but the most concurrency- and stream-heavy logic - this is the
piece everyone else's code calls into.

- `Library.java`
  - `addRequest(request)`: synchronized - add to the pending queue, log "New Request:
    ..." at INFO.
  - `listPendingRequests()`: synchronized - a copy of the queue, front first.
  - `pendingCount()`: synchronized - queue size.
  - `replacePendingRequests(requests)`: synchronized - clear the queue and add all
    (used only by Load State).
  - `processNextRequest()`: poll one request (false if the queue is empty); find a
    desk via `findDeskFor`; if none handles it, log ERROR, record it as failed, return
    false; otherwise call the desk's `handle()` - on success log INFO, record it as
    processed, return true; on `InsufficientCopiesException` /
    `InsufficientBudgetException`, log ERROR, record it as failed, return false (no
    state change on failure).
  - `findDeskFor(request)`: loop over the desk list, return the first whose
    `canHandle()` is true, or null.
  - `orderCopies(book, quantity)`: delegate straight to `inventoryManager`.
  - `getProcessedCount()` / `getFailedCount()`: sizes of the processed/failed history.
  - `buildStatisticsReport()`: with streams - total processed/failed, total income
    (sum of `getFee()` over the processed history), count per `RequestType`, the most
    requested book, and books with fewer than 2 copies left (sorted by title, from
    `inventoryManager.getInventorySnapshot()`).
- `RequestGenerator.java`
  - `run()`: while `running`, sleep a random 3-5 seconds, then
    `library.addRequest(generateRandomRequest())`.
  - `stop()`: set `running` to false.
  - `generateRandomRequest()`: random type, random member name from `memberNames`,
    random book(s) from `catalog`, a generated request id, wrapped in the matching
    `LibraryRequest` subclass.

Rubric covered: A1 (background thread), A3 (processing rules), B1 (queue usage), B3
(system consistency), part of F2 (the Stream API statistics).

Depends on: Member 2's `InventoryManager` and desks - signatures already fixed in the
skeleton, so this can start immediately and be tested against the current stub bodies.

## Suggested order

1. Every signature is already frozen in the skeleton, so all three people start on day
   one - nobody waits on anyone else to begin.
2. Integration pass once all three are done: wire everything together in `Main`, run
   it end to end, fix whatever breaks at the boundaries.

## Rubric balance (25 points total)

| Rubric item | Points | Member 1 | Member 2 | Member 3 |
|---|---|---|---|---|
| A1 Background thread | 2 | | | 2 |
| A2 Request variety | 3 | 1.5 | 1.5 | |
| A3 Processing rules | 2 | | | 2 |
| B1 Queue usage | 2 | | | 2 |
| B2 Inventory management | 3 | | 3 | |
| B3 System consistency | 1 | | | 1 |
| C1 Inheritance | 2 | 2 | | |
| C2 Polymorphism & interfaces | 3 | | 3 | |
| D1 + D2 Persistence | 3 | 3 | | |
| E1 + E2 Console & robustness | 2 | 2 | | |
| F1 + F2 Modern Java features | 2 | ~0.2 | ~1 | ~0.8 |
| **Total** | **25** | **~8.7** | **~8.5** | **~7.8** |

## For the report

Use these three sections for the Work Allocation table's "what was done" column -
keeping the wording close to this means it will match what is actually in version
control when it gets cross-checked during the individual defense.

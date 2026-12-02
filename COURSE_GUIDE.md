# Explaining MatchBack using the course concepts

This guide follows the topic list in the CS F213 Object Oriented Programming
Semester I 2026-27 handout, especially the course plan on pages 2-4. The handout
lists course topics; it does not provide a detailed mini-project rubric.

## What the application does

MatchBack stores lost and found item reports. A user selects a lost item and sees
found reports ranked by a similarity score. After checking the item and confirming
its return, the user can pair the two reports and close both cases. The paired
report IDs and closed statuses are saved so they survive restarting the app.

## Course concepts in the code

| Course topic | Where it appears | How to explain it |
| --- | --- | --- |
| Classes, objects, constructors, methods (week 1) | LostItem, FoundItem | A class describes a kind of object. A constructor creates one report with its initial values. |
| Private fields, accessors, mutators, final fields (weeks 2 and 4) | ItemReport | Fields are private. Getters read data; markReturned and closeWithMatch change case state. final prevents reassignment of fields such as the report ID. |
| Packages and strings (week 3) | model, matching, repository, ui; CsvSupport | Packages group related classes. String methods and a character loop process report text and CSV fields. |
| StringTokenizer (week 3) | RuleBasedMatcher.words | Split cleaned text into words; ignore common words and keep each useful word once. |
| ArrayList and loops (week 4) | CsvReportRepository, RuleBasedMatcher | Store reports and keywords in lists. Search them with for/while loops. |
| Inheritance and abstract classes (week 5) | LostItem and FoundItem extend ItemReport | Both subclasses reuse common report fields. ItemReport is abstract because each concrete report must supply its type. |
| Overriding and polymorphism (weeks 5-6) | getType; ReportRepository; MatchingStrategy | An ItemReport reference can hold either subclass. Calling getType chooses the implementation of the actual object. Interface references allow different implementations. |
| Comparable (week 6) | MatchResult.compareTo | Collections.sort calls compareTo to put higher scores first. Equal scores are ordered by found report ID. |
| Anonymous classes (week 6) | ReportsPanel, RegistrationPanel, MatchingPanel | new ActionListener creates an object whose actionPerformed method handles a button click. Listeners, renderers, and Runnable use explicit methods rather than lambdas. |
| Exceptions (week 7) | Model validation, UiSupport.runSafely, CSV loading/saving | Invalid input throws an exception. The UI catches it and displays a message. IOException represents a file operation failure. finally removes temporary save files. |
| Object references and copying (week 8) | findAll; pairedCopy | findAll returns a new list containing the same report references: a shallow copy. pairedCopy constructs separate report objects before closing a pair so a failed save can restore the originals. |
| Swing events and components (week 9) | MatchBackApp and its three panel classes | The button is the event source. The registered listener receives an event and calls a method. Panels, tabs, lists, and text fields build the window. |
| Strategy pattern and layouts (week 10) | MatchingStrategy, RuleBasedMatcher; BorderLayout, GridLayout | The UI asks an interface for a match; RuleBasedMatcher supplies the scoring algorithm. Layout managers position components. |
| File handling and class responsibilities (week 11) | CsvReportRepository, CsvSupport | Files preserve data. The repository stores reports; CsvSupport handles CSV syntax. |
| UML and clarity (weeks 12-13) | Relationships below; methods grouped by responsibility | Explain which class inherits, implements, or uses another. UI, domain objects, matching, and file storage have separate jobs. |
| Preconditions and postconditions (week 14) | closeMatchedPair; TestMatchBack | Before pairing: both reports exist, have the correct types, and are active. After success: both are closed with reciprocal partner IDs. A failed save leaves both original reports active. |

The guide identifies concepts actually used. Method overloading, JDBC, custom
thread synchronization, and every listed design pattern are not added just to
tick boxes. The unused User class has been removed; a login system is not implemented.

## Follow execution from main

1. MatchBackApp.main passes a Runnable to SwingUtilities.invokeLater.
2. Swing runs its run method on the event-dispatch thread, the thread used for UI work.
3. CsvReportRepository loads reports.csv into an ArrayList.
4. MatchBackApp creates ReportsPanel, RegistrationPanel, and MatchingPanel as its three tabs.
5. Swing waits for user actions. Each button's ActionListener calls a method.
6. Saving or changing a case writes data to CSV; refreshing updates the visible lists.

The Swing Timer used for the score animation schedules small UI updates. It does
not implement a custom background worker or demonstrate synchronized threads.

## Explain the matching score

RuleBasedMatcher.match uses ordinary conditions and arithmetic:

| Comparison | Points |
| --- | --- |
| Same category, ignoring case and outer spaces | 30 |
| Same colour, ignoring case and outer spaces | 20 |
| Same location | 20 |
| Otherwise, location has a shared useful word | 10 |
| Dates within two days, in either direction | 15 |
| Otherwise, dates within seven days | 8 |
| Description word overlap | Up to 15 |

For description overlap, count useful words that occur in both descriptions and
divide by the total number of different useful words across both descriptions.
Multiply by 15 and round. Repeated words do not add extra points.

Example: "black leather wallet" and "black leather purse" share two words out of
four different words. Description points are round(15 * 2 / 4) = 8. If category,
colour, location, and dates receive full points, the total is 30+20+20+15+8 = 93.
Each awarded criterion adds a reason to the result, which is displayed in the UI.

The downloadable demo uses a less exact example: a black zip wallet reported at
Main Library and a small black leather wallet found at Library entrance three
days later. Its score is 30 (category) + 20 (colour) + 10 (partial location) + 8
(dates within seven days) + 9 (description overlap) = 77/100. Another brown wallet
scores 61, while an unrelated backpack scores 8. These fictional examples show
why ranking and manual confirmation matter; the algorithm is unchanged.

Item name and private identifying details are not scoring inputs. A score is a
similarity measure, not proof of ownership. New reports scoring at least 70 can
trigger a notification; the matches list displays all active found candidates.

## Explain pairing and closing

1. Select a missing report. calculateMatches compares it with active found reports.
2. Select a candidate to view both reports side by side, with scoring reasons underneath.
3. Click Pair & close both cases and confirm that the item was returned.
4. closeMatchedPair locates both reports with a list loop and checks its preconditions.
5. pairedCopy creates replacement objects. closeWithMatch sets each partner ID and returned flag.
6. Both replacement objects are saved in one report-file write. If that fails, the original list entries are restored.
7. refreshAll removes closed cases from match choices and displays them under Completed.

Existing ten-column CSV rows load with no partner ID. New saves have an eleventh
column for pairedReportId. A closed report with a partner displays Case closed
and the partner ID in its details.

Possible Matches handles ownership and return confirmation before pairing and
closing both reports. My Reports also allows a missing report to be closed
individually after return, without selecting a found report.

Manual closure calls closeLostReport, which creates a separate closed copy and
saves it through update. If saving fails, the original active object is restored.
Searching recognizes visible status terms such as Active, Completed, and Case closed,
as well as the stored OPEN and RETURNED values.

## Panel responsibilities and category choices

- MatchBackApp creates the window and coordinates refreshes through a Runnable callback.
- ReportsPanel displays, searches, and manually closes missing reports.
- RegistrationPanel handles the report form and potential-match notification.
- MatchingPanel ranks found reports, shows the comparison, and pairs/closes both cases.
- ReportDisplay formats public details consistently; UiSupport handles error dialogs.

Each panel extends JPanel, a direct example of inheritance. Each receives the
repository through its constructor. After a successful save, it calls onChanged.run();
the application then refreshes the reports and matching panels. This callback is an
anonymous Runnable object, not a new thread.

Category is a fixed dropdown. ItemCategory uses simple string comparisons to normalize
known legacy variations such as bag/Bags and accessory/Accessories. Unknown older
categories remain intact. Existing private notes stay in the CSV for compatibility,
but the unused input has been removed and new reports store a blank value there.

## Class relationships for a viva

```text
ItemReport (abstract)
  ^-- LostItem
  ^-- FoundItem

MatchingStrategy (interface) <|.. RuleBasedMatcher
ReportRepository (interface) <|.. CsvReportRepository
Comparable<MatchResult>      <|.. MatchResult

MatchBackApp contains ReportsPanel, RegistrationPanel, MatchingPanel
Each panel extends JPanel and uses ReportRepository
RegistrationPanel and MatchingPanel use MatchingStrategy
CsvReportRepository contains an ArrayList of ItemReport objects
```

The arrows from LostItem and FoundItem mean inheritance. The dotted relationship
means implements. A uses relationship means one object calls another's methods.

## Standard-library helpers to understand

These exact APIs are implementation choices, not APIs specifically named in the
handout. They support its dates, objects, event handling, and file handling concepts.

- LocalDate represents a date; ChronoUnit.DAYS.between counts the gap between dates.
- UUID generates an identifier, of which the app uses an eight-character suffix.
- List<T> means a list whose entries have type T; ArrayList<T> is its implementation.
- JList<? extends ItemReport> is a Swing-required generic method parameter that accepts lists of ItemReport or its subclasses.
- StringBuilder assembles text; StringTokenizer reads individual words.
- Path and Files read/write UTF-8 text. A temporary file is written before replacing
  the real file. ATOMIC_MOVE asks the filesystem to replace it as a single operation;
  the code falls back to a normal replacement if that operation is unsupported.
- UiSupport.Operation is a small interface with run() throws IOException. Anonymous
  implementations let runSafely handle repeated UI errors in one place.
- Inside an anonymous listener, this refers to the listener object.
  RegistrationPanel.this (or another panel name) refers to the surrounding panel,
  which is the parent component passed to message dialogs.

## Running and checking the project

### Simple lost/found posters

In My Reports, select an active lost or found report and click Create poster for
selected report. PosterDialog opens a plain-text preview with the item's public
details and report ID. You may edit the wording or add contact/return instructions
before printing. These edits apply only to that preview; they do not change the
stored report. Private notes are not included. Completed reports cannot create
an active lost/found poster.

Click Print to open the system print dialog. Select a printer, or a PDF printer
if your computer provides one. Cancelling does not print anything. Longer text
may use more than one page; Swing handles wrapping and pagination automatically.

The implementation uses course concepts: PosterDialog extends JDialog (inheritance),
an ItemReport reference accepts LostItem or FoundItem (polymorphism), getters read
the public data (encapsulation), string concatenation builds the poster, anonymous
ActionListener classes handle buttons, and try/catch handles PrinterException.
JTextArea.print() is a standard-library helper, not an API specifically named in
the handout. It avoids a custom printing algorithm or any external library.
For the team presentation, the person covering the dashboard can explain PosterDialog.

### Compile and run

Use a JDK version 11 or newer. From the project folder in PowerShell:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out matchback.ui.MatchBackApp
java -ea -cp out matchback.TestMatchBack
```

TestMatchBack uses temporary files. Its check method throws AssertionError when
a required behavior fails. It checks scoring, category normalization, status search, CSV reload, manual closure,
pair links, invalid pairing, and rollback after a simulated storage failure.
The app is a demonstration without authentication or encrypted storage.

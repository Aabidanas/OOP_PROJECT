# MatchBack - Lost and Found

A Java Swing desktop application for CS F213 Object Oriented Programming,
BITS Pilani Dubai, Semester I 2026-27.

Report lost/found items, compare ranked matches with explained scores, pair
reports and close both cases after return, and print lost/found posters.
Reports and case links are saved locally in CSV files.

## Requirements

- **JDK 11 or newer** (JDK 17 recommended).
- Windows, macOS, or Linux with a **desktop display**.
- No Maven, Gradle, database server, or external Java libraries.

If needed, install a JDK such as [Eclipse Temurin](https://adoptium.net/), enable
its PATH/JAVA_HOME options, and reopen your terminal. Verify both commands:

```text
java -version
javac -version
```

Both must report version 11 or newer. A runtime alone cannot compile the source.
If JAVA_HOME is set, the scripts use its bin folder first.

## Download and run

Choose **Code > Download ZIP** on GitHub, then **extract** the ZIP. Or clone:

```text
git clone https://github.com/Aabidanas/OOP_PROJECT.git
cd OOP_PROJECT
```

**Windows:** double-click **run.bat**, or run this in PowerShell:

```powershell
.\run.bat
```

**macOS / Linux:** open a terminal in the project folder:

```bash
bash run.sh
```

The scripts compile the source, build `dist/MatchBack.jar`, and open the app.
They use their own project folder even when launched from another directory.
This is a desktop program; the GitHub page itself cannot run it.
After installing Java and downloading the project, internet access is not needed.

## Build and test

Windows (PowerShell):

```powershell
.\build.bat
.\test.bat
```

macOS / Linux:

```bash
bash build.sh
bash test.sh
```

Tests use temporary files and run without a display. They check scoring,
category normalization, status search, persistence, closure rollback, pairing,
and poster content/private-detail exclusion.

After building, you can also run the JAR from the **project folder**:

```text
java -jar dist/MatchBack.jar
```

Build outputs are generated locally, not committed to GitHub.

## First run and demo data

The app starts empty. Use **Report an Item** to add reports. It creates
`data/reports.csv` on the first save. Keep this file to preserve your work.
Actual local data is excluded from Git.

For fictional demo reports, **before entering your own reports**, create a `data`
folder and copy `examples/reports-demo.csv` into it as `reports.csv`. Do not replace
an existing reports file you want to keep. Restart the app after copying.

Demo: choose missing report `DEMO-L1` in Possible Matches. A black wallet was lost
at the Main Library; a finder describes a small leather wallet at the library
entrance three days later. They use different descriptions and locations:

| Candidate | Score | Explanation |
| --- | --- | --- |
| Small black leather wallet | 77/100 | Same category and colour, partial location, three-day gap, partial description |
| Brown wallet with cards | 61/100 | Same category and exact location, different colour, limited description overlap |
| Blue backpack | 8/100 | Only the date proximity contributes |

These are fictional demonstration reports scored by the unchanged matching rules.
Confirm a return to close both reports, then restart to demonstrate persistence.

## Features

- Lost/found registration and a fixed category dropdown.
- Active/completed lists and search by public details or status.
- Ranked scores using category, colour, location, dates, and description.
- Side-by-side comparison and scoring reasons.
- Potential-match animation for newly saved reports scoring at least 70.
- Pair reports and close both cases, preserving reciprocal report IDs.
- Close a missing report individually after return.
- Editable lost/found posters with system printing.
- Validation, exception messages, and save-failure rollback.

Posters: select an **active** report in My Reports, choose **Create poster for
selected report**, edit if needed, then Print. You can save a PDF if your computer
has a PDF printer. Preview edits do not change stored reports.

Scores indicate similarity, not proof of ownership. The demonstration has no
authentication or encrypted storage. Historical private notes remain compatible
with older files but are excluded from search and posters.

## Screenshots

Captured from the running app with fictional demo data:

![Reports dashboard](docs/screenshots/01-reports.png)
![Report form](docs/screenshots/02-report-form.png)
![Possible matches and score explanations](docs/screenshots/03-matches.png)
![Lost-item poster preview](docs/screenshots/04-poster.png)

## Code and five-person explanation split

| Person | Files | Main topic |
| --- | --- | --- |
| 1 | ItemReport, LostItem, FoundItem, ItemCategory | Models, encapsulation, inheritance |
| 2 | RegistrationPanel, ReportsPanel, UiSupport, PosterDialog | Forms, search, events, posters, errors |
| 3 | MatchingStrategy, RuleBasedMatcher, MatchResult | Strategy, scoring, keyword overlap, Comparable |
| 4 | MatchBackApp, MatchingPanel, ReportDisplay | Startup, coordination, comparison, closure |
| 5 | ReportRepository, CsvReportRepository, CsvSupport, TestMatchBack | CSV persistence, copying/rollback, tests |

Source is under `src/matchback`. See [COURSE_GUIDE.md](COURSE_GUIDE.md) for code
explanations and [integration decisions](docs/INTEGRATION_DECISIONS.md).

## Troubleshooting

- **Java/javac missing:** install a JDK, check PATH/JAVA_HOME, reopen the terminal.
- **JDK too old:** install JDK 11 or newer; compilation targets Java 11.
- **No window:** run in a desktop session, not GitHub or a headless server.
- **CSV startup error:** back up your data file before inspecting or moving it
  aside to start empty. Do not remove reports you need.
- **Printing unavailable:** install/configure a printer or PDF printer.

The formal project report and printed report/demo are separate submission
requirements; this repository does not claim they are completed.

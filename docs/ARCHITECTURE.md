# Architecture

MatchBack uses four packages under `src/matchback`.

## Models

`ItemReport` contains the fields shared by lost and found reports: ID, name,
category, colour, location, date, description, returned status, and paired ID.
`LostItem` and `FoundItem` extend it and provide their report type.
`ItemCategory` supplies the dropdown choices and normalizes common spelling variants.

## Matching

`MatchingStrategy` defines the comparison interface. `RuleBasedMatcher` produces
a `MatchResult` containing a score and the reasons for it. `MatchResult` implements
`Comparable` to sort higher scores first.

| Criterion | Points |
| --- | --- |
| Same category | 30 |
| Same colour | 20 |
| Same location / overlapping location words | 20 / 10 |
| Dates within two days / seven days | 15 / 8 |
| Description keyword overlap | Up to 15 |

Descriptions are split into unique useful words. The overlap is the number of
shared words divided by the number of different words across both descriptions.
Common words are ignored. The result is multiplied by 15 and rounded.

Scores measure similarity. Pairing requires confirmation that the item was returned.

## Storage

`ReportRepository` defines storage operations. `CsvReportRepository` stores reports
in an ArrayList and reads/writes `data/reports.csv`. `CsvSupport` handles quoted
fields, commas, and embedded newlines.

CSV columns are type, ID, name, category, colour, location, date, description,
legacy private note, returned flag, and paired report ID. Older rows without the
last column remain readable. Private notes are excluded from public listings,
search, and posters.

Closure saves replacement objects. If writing fails, the original list entries
are restored. Pairing saves both reports in the same file update. Writes first
create a temporary file, then replace the report file.

## Interface

`MatchBackApp` creates the window and three panels:

- `ReportsPanel`: active/completed lists, searching, and manual closure.
- `RegistrationPanel`: report entry and potential-match notifications.
- `MatchingPanel`: ranked candidates, comparison, and paired closure.

After a successful change, a Runnable callback refreshes the panels. Swing events
run on the event-dispatch thread. The notification animation uses a Swing Timer.

`ReportDisplay` formats public details; `UiSupport` handles error dialogs.
`PosterDialog` builds editable public poster text and uses `JTextArea.print()`
to open the system print dialog. Preview edits do not modify stored reports.

## Tests

`TestMatchBack` checks scoring, demo rankings, category normalization, status
search, CSV reload, case closure, pairing links, poster content, and failed-write
rollback. Tests use temporary copies of data. Run `test.bat` on Windows or
`bash test.sh` on macOS/Linux.

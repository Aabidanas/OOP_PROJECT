# MatchBack - Integrated implementation decisions

This replaces the initial planning-only checklist with decisions reflected in the
current code. It does not claim a team vote or completion of report/demo requirements.

- **Runtime:** JDK 11+, desktop Swing, no external libraries.
- **Build:** Windows batch and Bash scripts compile UTF-8 source and generate
  dist/MatchBack.jar with matchback.ui.MatchBackApp as the entry point.
- **Packages:** model, matching, repository, ui. Five presentation responsibilities
  are described in README.md without creating artificial packages.
- **Models:** abstract ItemReport, LostItem, FoundItem; normalized category labels.
- **Matching:** MatchingStrategy implemented by RuleBasedMatcher. Category 30,
  colour 20, location up to 20, dates up to 15, description up to 15. MatchResult
  implements Comparable. Scores are similarities, not ownership probabilities.
- **Storage:** UTF-8 data/reports.csv. Older ten-column rows remain readable;
  the eleventh column holds the paired report ID. Actual local reports are
  ignored by Git; examples contain fictional demo data.
- **Closure:** lost/found pairing saves closed copies together. A failed write
  restores original list entries. Manual closure also saves a copy.
- **Claims:** removed at the user's request; paired closure is in Possible Matches.
- **GUI:** separate ReportsPanel, RegistrationPanel, MatchingPanel. A Runnable
  callback coordinates refreshes without starting a new thread.
- **Posters:** PosterDialog uses JTextArea and built-in printing. Private notes
  are excluded; editing a preview does not change a stored report.
- **Validation:** TestMatchBack exercises persistence, matching, categories,
  status search, posters, pairing, and simulated storage failures using temporary files.

Course constraints and standard-library helpers are explained in COURSE_GUIDE.md.
The formal report, UML, team attendance, and demo rehearsal remain separate work.

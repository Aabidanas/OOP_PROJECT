# Project learning requirements

MatchBack is a student Java project for CS F213 Object Oriented Programming,
Semester I 2026-27, BITS Pilani Dubai. The user requires code they can explain
using the concepts in their course handout. Apply this to future changes too.

- Prefer classes, constructors, private fields, accessors, methods, if/else,
  loops, arrays, ArrayList, string handling, and StringTokenizer.
- Use inheritance, abstract classes, interfaces, overriding, Comparable,
  inner/anonymous classes, Swing events, exception handling, and file handling
  where they serve a clear purpose. These are in the course plan.
- Use explicit ActionListener and ListSelectionListener implementations.
  Avoid lambdas, streams, collectors, map/set algorithms, reflection, frameworks,
  and unnecessary dependencies in project code.
- Keep the existing MatchingStrategy interface and RuleBasedMatcher as the
  simple Strategy pattern example taught in week 10. Do not add patterns merely
  to demonstrate every pattern in the handout.
- Keep scores deterministic and explainable. Preserve the displayed reasons,
  report pairing, closure of both matched cases, and CSV persistence.
- Explain standard-library helpers (dates, identifiers, Swing timers, file
  replacement) in COURSE_GUIDE.md instead of presenting them as topics explicitly
  named in the handout. Do not invent course or assignment requirements.
- Keep storage, matching, and UI responsibilities separate. Use short
  comments for non-obvious decisions and update COURSE_GUIDE.md when behavior changes.
- Validate behavior with the plain-Java TestMatchBack runner. Use temporary data;
  do not change the user's data/reports.csv while testing.

The handout is a syllabus, not a complete project rubric. Do not claim every
course topic has been implemented or is compulsory for this project.

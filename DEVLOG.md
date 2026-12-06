# Development Log

## 2026-12-06 — Add development log and documentation updates

- **What I asked for (my words):** Create a file called DEVLOG.md in the repo root. From now on, every time you finish a change, add a new entry at the top with date, short title, what I asked for, what you changed, files touched, how to test it, and anything unfinished or risky. Then commit with a clear message. Also add a rule file in the rules folder saying to always update DEVLOG.md after every change, always commit with a descriptive message, and never change more than one feature per commit. Update the README and changelog.
- **What changed:** Added this development log, added a repository rule that requires the log to be updated after each change, linked the log from the README, and recorded the change in the changelog.
- **Files touched:** `DEVLOG.md`, `.kilo/rules/devlog.md`, `README.md`, `CHANGELOG.md`.
- **How to test:** Open `DEVLOG.md` and confirm this entry is at the top. Open `.kilo/rules/devlog.md` and confirm the three rules are present. Open `README.md` and confirm the development log link is present. Open `CHANGELOG.md` and confirm the new entry is under Unreleased.
- **Unfinished or risky:** The rule is documentation for Kilo and is not enforced by the build. Future changes must remember to update this file.
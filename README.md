# ics202

This repo is for the ICS 202 "Escape the Castle" project.

Made by Mansour and Maher.

## Build and run

```sh
mvn compile exec:java -Dexec.mainClass=Main
```

Enter `castle.txt` as the castle file, then enter the player name.

The terminal UI uses the bundled `lib/jline-terminal-3.27.1.jar`; Maven already
adds it to the classpath.

## Tests

```sh
mvn compile exec:java -Dexec.mainClass=Test
```

## Report

The report is available as `report/report.pdf` (source: `report/report.md`).

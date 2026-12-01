# Project setup checklist

## Requirements

- Java Development Kit 21
- Visual Studio Code and Extension Pack for Java
- Internet access on first run so `mvnw.cmd` can download Maven and Maven can resolve dependencies

## Start

Open this folder in VS Code, open Terminal → New Terminal, then run:

```bat
mvnw.cmd spring-boot:run
```

Browse to http://localhost:8080. Sign in as `student` / `BijliUser21!`, or `admin` / `BijliAdmin21!` for the admin page. To run the startup test, execute `mvnw.cmd test`.

The application creates `data/bijli-hisaab.mv.db` when first started. Stop with Ctrl+C; restart using the same command. The database file is local and ignored by Git.

## Feature smoke-check

Register an account, sign in, add an activity and device, record Power OFF and Power ON, view the sample schedule, then sign in as admin and publish a schedule. The sample entry is explicitly demo data. Outage entries remain separate observations in this release; the app does not calculate outage intervals yet.

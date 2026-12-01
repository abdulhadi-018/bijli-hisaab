# Bijli Hisaab — Load Shedding Planner

Semester project MVP for Software Engineering, 3rd semester, Salim Habib University.

**Course:** Software Engineering · **Instructor:** Sir Umer Mehmood  
**Team:** Saqib Khan Niazi (F25CSC111), Abdul Hadi (F25CSC094), Noshad Ahmad Sarfaraz (F25CSC050)

This project was created from the detailed specification supplied in chat. The referenced original proposal PDF was not attached, so this build could not be cross-checked against that document.

## What works

- Spring Security login, logout, registration and BCrypt password hashing.
- Persistent local H2 database for accounts, schedules, plans, devices and outage observations.
- Dashboard, demo schedule listing, activity planner, device list and personal outage ledger.
- Admin-only schedule publishing and registered account listing.
- Responsive custom interface with clear labeling that sample schedules are not official or live utility information.
- Maven project targeting Java 21.

## Simplified for this MVP

The app records each Power OFF / Power ON as a personal timestamp. Pairing events into outage intervals, calculating extra outage duration against a schedule, verification workflow, area and feeder catalogs, notifications/reminders, charging-window recommendations, conflict detection, and analytics are future improvements. Schedule records display as demo/unverified. The app does not control appliances or connect to K-Electric or another utility. No external service or API key is used.

## Run on Windows

1. Install a Java 21 JDK and Visual Studio Code.
2. Extract/open this project folder in VS Code. Install the **Extension Pack for Java**.
3. In the VS Code terminal, run `mvnw.cmd spring-boot:run`. On first run, the included wrapper bootstraps Apache Maven 3.9.9 into your user `.m2` folder; an internet connection is required for Maven and dependencies.
4. Open [http://localhost:8080](http://localhost:8080).
5. Demo user: `student` / `BijliUser21!`. Admin: `admin` / `BijliAdmin21!`.
6. Use Activities to add a plan, Devices to add a device, Outage Ledger to record power events, and Schedules to view sample entries. Admin users can publish schedules at `/admin`.
7. Stop the app with Ctrl+C. Restart using the same command. H2 data is stored under `data/` beside the project and is excluded from Git.

Alternative if Maven is installed: `mvn spring-boot:run`.

### One-click start

After extracting the ZIP, double-click `Start_Bijli_Hisaab.bat` in the project root. It checks that Java and Maven are on PATH, starts the app, and prints the local URL. Keep the terminal window open while using the app; press Ctrl+C in that window to stop it.

## Database

H2 file database URL: `jdbc:h2:file:./data/bijli-hisaab`. Hibernate creates/updates the MVP schema automatically. Never commit the local `data/` directory.

## Tests

Run `mvnw.cmd test` on Windows (or `mvn test` with installed Maven). The included Spring Boot test verifies that the application context starts. The environment used to generate this project had Java 21 but no installed Maven; the build and test suite were therefore not executed here.

## GitHub

Create an empty repository on GitHub, then from this folder:

```text
git init
git add .
git commit -m "Initial Bijli Hisaab project"
git branch -M main
git remote add origin YOUR_GITHUB_REPOSITORY_URL
git push -u origin main
```

Do not add the `data/` folder or real personal data. Change demo credentials before any shared deployment. This is an educational local MVP, not a production service.

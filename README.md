# Bijli Hisaab — Load Shedding Planner

Bijli Hisaab is a Software Engineering semester project at Salim Habib University. It gives users a local planner to organize activities around power availability, record outage observations, and view sample schedules. It addresses the difficulty of keeping personal plans, device information, and power outage notes together when electricity availability is unpredictable. Schedule entries are demonstration data only and are not official utility schedules.

## Features

- Register, log in, and log out; passwords are stored using BCrypt.
- Activity planner to add and delete activities.
- Device list to add devices.
- Outage ledger to record separate Power OFF and Power ON timestamps.
- Dashboard shows the next upcoming sample outage and counts only activities and devices in personal plans.
- Schedules view lists schedules that have not ended; schedule information remains demo or admin-entered data.
- Admin tools to publish and delete schedules, and view the registered user list.

## Technology stack

| Area | Technology |
| --- | --- |
| Language and runtime | Java 21 |
| Application framework | Spring Boot 3.4.5, Spring MVC, Spring Security |
| Views | Thymeleaf, Thymeleaf Spring Security extras, HTML, CSS, JavaScript |
| Persistence | Spring Data JPA, Hibernate, H2 file database |
| Build | Maven, included Windows Maven bootstrap wrapper |

## Project structure

```text
bijli-hisaab/
├── src/main/java/pk/edu/shu/bijli/     Application, domain entities, repositories, security, seed data, and web controller
├── src/main/resources/
│   ├── templates/                      Thymeleaf pages
│   ├── static/css/                     Stylesheets
│   ├── static/js/                      Browser-side JavaScript
│   └── application.properties          Spring and H2 configuration
├── src/test/java/                      Application context and MockMvc tests
├── data/.gitkeep                       Placeholder for the local H2 database directory
├── mvnw.cmd                            Windows Maven bootstrap wrapper
├── mvnw                                Unix launcher (uses installed Maven)
├── Start_Bijli_Hisaab.bat              Windows one-click launcher
└── pom.xml                             Maven project and dependency configuration
```

## Run on Windows

Install a Java 21 JDK and ensure `java` is available on `PATH`. From the project folder, run this single command:

```bat
mvnw.cmd spring-boot:run
```

On first use, the included Windows wrapper downloads Apache Maven 3.9.9; Maven then resolves the project dependencies. An internet connection is needed for these downloads. Alternatively, double-click `Start_Bijli_Hisaab.bat`, which checks for Java 21 and runs the same wrapper command. When the server starts, open [http://localhost:8080](http://localhost:8080). Stop it with Ctrl+C in the terminal.

Demo accounts:

| Role | Username | Password |
| --- | --- | --- |
| Student | `student` | `BijliUser21!` |
| Admin | `admin` | `BijliAdmin21!` |

## Database

The H2 file database is stored at `data/bijli-hisaab.mv.db`. Hibernate manages two tables:

- `app_users` — user accounts, password hashes, and roles.
- `planner_item` — planner records. Its `type` column distinguishes `Activity`, `Device`, `Schedule`, and `Outage` records.

The local `data/` database is ignored by Git; `data/.gitkeep` preserves the empty directory in the project.

## Tests

Run the test suite on Windows with:

```bat
mvnw.cmd test
```

The 11 MockMvc tests cover application startup and CSRF rendering, unauthenticated dashboard redirects, role-based admin access and navigation, upcoming schedule selection and Activity/Device dashboard counts, rejection of Schedule creation through the user items endpoint, Activity-only planner results, duplicate registration feedback, schedule-only admin deletion, and filtering ended schedules. Tests use an in-memory H2 database with unique test records, so they do not depend on or alter the local `data/` database.

## Limitations and future work

Power OFF and Power ON events are stored as separate observations; outage interval pairing and duration calculations are not implemented. Future work could add notifications, analytics, record editing, and real utility data integration. Published and seeded schedules are demo data, not official utility information.

## Team and course

**Course:** Software Engineering, Salim Habib University  
**Instructor:** Sir Umer Mehmood

- Saqib Khan Niazi (F25CSC111)
- Abdul Hadi (F25CSC094)
- Noshad Ahmad Sarfaraz (F25CSC050)

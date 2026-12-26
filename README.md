# IRCTC Ticket Booking System

A console-based train ticket booking system written in Java and built with Gradle. It is inspired by IRCTC, stores its data in JSON files and needs no database. It has two apps in one project: a **user app** for booking tickets and an **admin app** for managing trains and users. It is a learning project and is not affiliated with IRCTC.

## Goals

- Practise object-oriented design with separate entity, service and utility layers.
- Read and write JSON data with Jackson.
- Store passwords safely using BCrypt hashing.
- Build and run a Java project with Gradle.
- Grow into a two-sided system where admins manage trains and users.

## Features

### User app

- Sign up, with duplicate usernames rejected (case-insensitive)
- Login with BCrypt password verification
- Search trains by source and destination, respecting station order
- View the seat matrix and book a free seat for a date after today
- View your booked tickets
- Cancel a ticket, which frees its seat
- Data is kept between runs

### Admin app

- One-time creation of the admin account on first run
- Admin login with BCrypt password verification
- Add, view and edit trains (train number and station times)
- Remove trains that have no booked seats
- View users and their bookings
- Block and unblock users (blocked users cannot log in or book)

### Planned

- [ ] Booking limits

## Tech stack

| Tool | Used for |
|---|---|
| Java 25 | Language (set by the Gradle toolchain) |
| Gradle 9.9.4 (wrapper) | Build and run |
| Jackson Databind 2.21.10 | JSON reading and writing |
| jBCrypt 0.4 | Password hashing |
| JUnit 4.13.2 | Testing |
| Guava 33.7.2 | Declared dependency, not used by the current code |

## How it works

```mermaid
flowchart LR
    App["App (user)"] --> UBS[UserBookingService]
    App --> Util[UserServiceUtil]
    AdminApp["AdminApp (admin)"] --> AS[AdminService]
    AdminApp --> TS[TrainService]
    AdminApp --> UBS
    UBS --> Util
    AS --> Util
    UBS --> TS[TrainService]
    UBS --> Users[(users.json)]
    TS --> Trains[(trains.json)]
    AS --> Admins[(admins.json)]
```

Java field names such as `trainId` are saved in JSON as `train_id`, using Jackson's `SNAKE_CASE` naming strategy.

## Project structure

```text
IRCTC-Ticket-Booking-System/
├── app/
│   ├── build.gradle
│   └── src/
│       ├── main/java/ticket/booking/
│       │   ├── App.java                    # User app
│       │   ├── AdminApp.java               # Admin app
│       │   ├── entities/
│       │   │   ├── User.java
│       │   │   ├── Admin.java
│       │   │   ├── Train.java
│       │   │   └── Ticket.java
│       │   ├── services/
│       │   │   ├── UserBookingService.java # Signup, login, booking, cancellation
│       │   │   ├── TrainService.java       # Train search, seats and management
│       │   │   └── AdminService.java       # Admin setup and login
│       │   ├── util/
│       │   │   └── UserServiceUtil.java    # Password hashing
│       │   └── localDb/
│       │       ├── users.json              # Users and their tickets
│       │       ├── admins.json             # Admin account
│       │       └── trains.json             # Trains, stations and seats
│       └── test/java/org/example/
│           └── AppTest.java
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── gradle.properties
├── gradlew
├── gradlew.bat
├── README.md
└── settings.gradle
```

## Getting started

### Prerequisites

- Git
- JDK 17 or newer to start Gradle. The project compiles with Java 25, which Gradle can download if it is missing.
- An internet connection for the first build

### Clone

```bash
git clone https://github.com/csedivyaraj-web/IRCTC-Ticket-Booking-System.git
cd IRCTC-Ticket-Booking-System
```

### Build and test

```bash
# Linux / macOS
./gradlew build
./gradlew test
```

```powershell
# Windows
.\gradlew.bat build
.\gradlew.bat test
```

### Run the user app

```bash
# Linux / macOS
./gradlew run -q --console=plain
```

```powershell
# Windows
.\gradlew.bat run -q --console=plain
```

### Run the admin app

```bash
# Linux / macOS
./gradlew runAdmin -q --console=plain
```

```powershell
# Windows
.\gradlew.bat runAdmin -q --console=plain
```

In IntelliJ IDEA, open the project root, wait for the Gradle sync, then run `main()` in `App.java` or `AdminApp.java`.

## Usage

### User app

| Option | Action | Login needed |
|---|---|---|
| 1 | Sign up | No |
| 2 | Login | No |
| 3 | Fetch bookings | Yes |
| 4 | Search trains and select one | Yes |
| 5 | Book a seat on the selected train | Yes |
| 6 | Cancel a booking by Ticket ID | Yes |
| 7 | Exit | No |

Usernames, passwords and station names must each be a single word. Row and column numbers start at 0. Dates use the `yyyy-mm-dd` format.

### Admin app

On the first run, create the admin username and password, then log in with them. Later runs ask only for the login. Then choose from the menu:

| Option | Action |
|---|---|
| 1 | Add a train |
| 2 | View trains |
| 3 | Edit a train |
| 4 | Remove a train |
| 5 | View users and their bookings |
| 6 | Block a user |
| 7 | Unblock a user |
| 0 | Exit |

### Sample routes

| Source | Destination | Train ID |
|---|---|---|
| mumbai | delhi | rajdhani01 |
| ahmedabad | mumbai | shatabdi02 |
| kolkata | delhi | duronto03 |
| pune | bhopal | garib04 |
| chennai | hyderabad | express05 |

See `trains.json` for all 10 trains.

## Data files

- `users.json` and `admins.json` start as empty lists: `[]`.
- Each train has 4 rows of 6 seats, where `0` is free and `1` is booked.
- Running the apps changes these files. Before committing, set `users.json` and `admins.json` back to `[]` and reset booked seats in `trains.json`. Also undo any test trains you added, edited or removed.

## Known limitations

- A booked seat is blocked for all travel dates.
- Data is stored in local files, so it is not safe for several users at the same time.
- Passwords are visible while you type them.
- Nothing is printed when you have no bookings.
- Anyone who can edit or empty `admins.json` can take over the admin account.
- The test only checks the startup greeting.

## Acknowledgements

The functionality and flow were guided by [singhdevhub-lovepreet/ticketBooking](https://github.com/singhdevhub-lovepreet/ticketBooking).
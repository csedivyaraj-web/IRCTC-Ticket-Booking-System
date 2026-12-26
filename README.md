# IRCTC Ticket Booking System

A console-based train ticket booking application written in Java and built with Gradle. It is inspired by IRCTC, stores its data in JSON files and needs no database. It is a learning project and is not affiliated with IRCTC.

## Goals

- Practise object-oriented design with separate entity, service and utility layers.
- Read and write JSON data with Jackson.
- Store passwords safely using BCrypt hashing.
- Build and run a Java project with Gradle.

## Features

- Sign up, with duplicate usernames rejected (case-insensitive)
- Login with BCrypt password verification
- Search trains by source and destination, respecting station order
- View the seat matrix and book a free seat for today or a future date
- View your booked tickets
- Cancel a ticket, which frees its seat
- Data is kept between runs

## Tech stack

| Tool | Used for |
|---|---|
| Java 25 | Language (set by the Gradle toolchain) |
| Gradle 9.9.4 (wrapper) | Build and run |
| Jackson Databind 2.21.10 | JSON reading and writing |
| jBCrypt 0.4 | Password hashing |
| JUnit 4.13.2 | Testing |
| Guava 33.7.2 | Declared dependency, not used by the current code |

## Project structure

```text
IRCTC-Ticket-Booking-System/
├── app/
│   ├── build.gradle
│   └── src/
│       ├── main/java/ticket/booking/
│       │   ├── App.java                    # Entry point and menu
│       │   ├── entities/
│       │   │   ├── User.java
│       │   │   ├── Train.java
│       │   │   └── Ticket.java
│       │   ├── services/
│       │   │   ├── UserBookingService.java # Signup, login, booking, cancellation
│       │   │   └── TrainService.java       # Train search and seats
│       │   ├── util/
│       │   │   └── UserServiceUtil.java    # Password hashing
│       │   └── localDb/
│       │       ├── users.json              # Users and their tickets
│       │       └── trains.json             # Trains, stations and seats
│       └── test/java/org/example/
│           └── AppTest.java
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle
```

## How it works

```mermaid
flowchart LR
    App["App (menu)"] --> UBS[UserBookingService]
    App --> Util[UserServiceUtil]
    UBS --> Util
    UBS --> TS[TrainService]
    UBS --> Users[(users.json)]
    TS --> Trains[(trains.json)]
```

Java field names such as `trainId` are saved in JSON as `train_id`, using Jackson's `SNAKE_CASE` naming strategy.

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

### Run

```bash
# Linux / macOS
./gradlew run -q --console=plain
```

```powershell
# Windows
.\gradlew.bat run -q --console=plain
```

In IntelliJ IDEA, open the project root, wait for the Gradle sync, then run `main()` in `App.java`.

## Usage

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

- `../../Downloads/users.json` starts as an empty list: `[]`.
- Each train has 4 rows of 6 seats, where `0` is free and `1` is booked.
- Running the app changes both files. Reset them before committing, so test accounts and bookings are not pushed.

## Known limitations

- A booked seat is blocked for all travel dates.
- Data is stored in local files, so it is not safe for several users at the same time.
- The password is visible while you type it.
- Nothing is printed when you have no bookings.
- The test only checks the startup greeting.

## Acknowledgements

The functionality and flow were guided by [singhdevhub-lovepreet/ticketBooking](https://github.com/singhdevhub-lovepreet/ticketBooking).

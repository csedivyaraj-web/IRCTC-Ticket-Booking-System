package ticket.booking;

import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.services.UserBookingService;
import ticket.booking.util.UserServiceUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class App {

    private static boolean isloggedin = false;
    private static boolean isTrainselected = false;

    public String getGreeting() {
        return "Running Train Booking System";
    }

    public static void main(String[] args) {

        System.out.println(new App().getGreeting());

        Scanner scanner = new Scanner(System.in);
        int option = 0;

        UserBookingService userBookingService;

        try {
            userBookingService = new UserBookingService();
        } catch (IOException ex) {
            System.out.println("Something went wrong!");
            return;
        }

        Train trainSelectedForBooking = new Train();
        String travelSource = "";
        String travelDestination = "";

        while (option != 7) {

            System.out.println("\nChoose option");
            System.out.println("1. Sign up");
            System.out.println("2. Login");
            System.out.println("3. Fetch Bookings");
            System.out.println("4. Search Trains");
            System.out.println("5. Book a Seat");
            System.out.println("6. Cancel my Booking");
            System.out.println("7. Exit the App");

            if (!scanner.hasNext()) {
                break;
            }

            if (!scanner.hasNextInt()) {
                System.out.println("Please enter a valid number!");
                scanner.next();
                continue;
            }

            option = scanner.nextInt();

            try {
                switch (option) {

                    case 1:
                        System.out.println("Enter the username to signup");
                        String nameToSignUp = scanner.next();

                        System.out.println("Enter the password to signup");
                        String passwordToSignUp = scanner.next();

                        // Only the hash is stored, never the plain password
                        User userToSignup = new User(
                                nameToSignUp,
                                null,
                                UserServiceUtil.hashPassword(passwordToSignUp),
                                new ArrayList<>(),
                                UUID.randomUUID().toString()
                        );

                        if (Boolean.TRUE.equals(userBookingService.signUp(userToSignup))) {
                            System.out.println("Sign up successful! Please login.");
                        } else {
                            System.out.println("Sign up failed!");
                        }
                        break;

                    case 2:
                        System.out.println("Enter the username to Login");
                        String nameToLogin = scanner.next();

                        System.out.println("Enter the password to login");
                        String passwordToLogin = scanner.next();

                        // loginUser() needs only the name and the plain password
                        User userToLogin = new User(
                                nameToLogin,
                                passwordToLogin,
                                null,
                                new ArrayList<>(),
                                null
                        );

                        isloggedin = false;
                        isTrainselected = false;
                        trainSelectedForBooking = new Train();

                        try {
                            UserBookingService loginService =
                                    new UserBookingService(userToLogin);

                            if (!Boolean.TRUE.equals(loginService.loginUser())) {
                                System.out.println("Invalid username or password!");
                            } else if (loginService.isCurrentUserBlocked()) {
                                System.out.println("Your account is blocked. Contact the admin.");
                            } else {
                                userBookingService = loginService;
                                isloggedin = true;
                                System.out.println("Login successful!");
                            }
                        } catch (IOException ex) {
                            System.out.println("Login failed!");
                        }
                        break;

                    case 3:
                    case 4:
                    case 5:
                    case 6:

                        if (!isloggedin) {
                            System.out.println("PLEASE LOGIN FIRST!");
                            break;
                        }

                        switch (option) {

                            case 3:
                                System.out.println("Fetching your bookings...");
                                userBookingService.fetchBooking();
                                break;

                            case 4:
                                System.out.println("Type your source station");
                                String source = scanner.next();

                                System.out.println("Type your destination station");
                                String dest = scanner.next();

                                isTrainselected = false;
                                trainSelectedForBooking = new Train();
                                travelSource = source.toLowerCase();
                                travelDestination = dest.toLowerCase();

                                List<Train> trainList =
                                        userBookingService.getTrains(source, dest);

                                if (trainList == null || trainList.isEmpty()) {
                                    System.out.println("No trains found!");
                                    break;
                                }

                                int index = 1;

                                for (Train t : trainList) {
                                    t.printTrains(index);
                                    index++;
                                }

                                System.out.println("Select by typing 1,2,3...");
                                System.out.println("-1 to exit");

                                if (!scanner.hasNextInt()) {
                                    System.out.println("Invalid train selection!");
                                    scanner.next();
                                    break;
                                }

                                int ind = scanner.nextInt();

                                if (ind == -1) {
                                    System.out.println(
                                            "NO TRAIN SELECTED. SAFELY GETTING OUT!"
                                    );
                                    break;
                                }

                                if (ind < 1 || ind > trainList.size()) {
                                    System.out.println("Invalid train selection!");
                                    break;
                                }

                                trainSelectedForBooking = trainList.get(ind - 1);
                                isTrainselected = true;

                                System.out.println("Train selected successfully!");
                                break;

                            case 5:

                                if (!isTrainselected) {
                                    System.out.println(
                                            "Please search and select a train first!"
                                    );
                                    break;
                                }

                                System.out.println("Select a seat out of these seats");

                                List<List<Integer>> seats =
                                        userBookingService.fetchSeats(
                                                trainSelectedForBooking
                                        );

                                if (seats == null || seats.isEmpty()) {
                                    System.out.println("No seats available!");
                                    break;
                                }

                                for (List<Integer> seatRow : seats) {
                                    for (Integer val : seatRow) {
                                        System.out.print(val + " ");
                                    }
                                    System.out.println();
                                }

                                System.out.println(
                                        "Select the seat by typing the row and column (0-based)"
                                );

                                System.out.println("Enter the row");

                                if (!scanner.hasNextInt()) {
                                    System.out.println("Invalid row!");
                                    scanner.next();
                                    break;
                                }

                                int row = scanner.nextInt();

                                System.out.println("Enter the column");

                                if (!scanner.hasNextInt()) {
                                    System.out.println("Invalid column!");
                                    scanner.next();
                                    break;
                                }

                                int col = scanner.nextInt();

                                if (row < 0 || row >= seats.size()
                                        || seats.get(row) == null
                                        || col < 0 || col >= seats.get(row).size()) {
                                    System.out.println("Invalid seat position!");
                                    break;
                                }

                                System.out.println("Enter the travel date (yyyy-mm-dd)");
                                String date = scanner.next();

                                try {
                                    if (!java.time.LocalDate.parse(date).isAfter(java.time.LocalDate.now())) {
                                        System.out.println("Travel date must be after today!");
                                        break;
                                    }
                                } catch (java.time.format.DateTimeParseException ex) {
                                    System.out.println("Invalid date!");
                                    break;
                                }

                                Boolean booked = userBookingService.bookTrainSeat(
                                        trainSelectedForBooking, row, col,
                                        travelSource, travelDestination, date);

                                if (Boolean.TRUE.equals(booked)) {
                                    System.out.println("Booked! Enjoy your journey");
                                } else {
                                    System.out.println("Can't book this seat");
                                }
                                break;

                            case 6:
                                System.out.println("Enter your Ticket ID to cancel");

                                String ticketId = scanner.next();

                                boolean cancelled =
                                        userBookingService.cancelBooking(ticketId);

                                if (cancelled) {
                                    System.out.println("Booking cancelled successfully!");
                                } else {
                                    System.out.println("Unable to cancel booking!");
                                }
                                break;
                        }

                        break;

                    case 7:
                        System.out.println("Exiting the App...");
                        break;

                    default:
                        System.out.println("Invalid option!");
                        break;
                }
            } catch (RuntimeException ex) {
                System.out.println("Operation failed: " + ex.getMessage());
            }
        }

        scanner.close();
    }
}
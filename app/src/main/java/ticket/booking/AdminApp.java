package ticket.booking;

import ticket.booking.services.AdminService;

import java.io.IOException;
import java.util.Scanner;

import ticket.booking.entities.Train;
import ticket.booking.services.TrainService;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {
            AdminService adminService = new AdminService();

            if (!adminService.hasAdmin()) {
                System.out.println("First run: create the admin account");
                System.out.println("Enter admin username");
                String name = scanner.next();
                System.out.println("Enter admin password");
                adminService.createFirstAdmin(name, scanner.next());
                System.out.println("Admin created!");
            }

            System.out.println("Admin Login");
            System.out.println("Username");
            String name = scanner.next();
            System.out.println("Password");

            if (!adminService.login(name, scanner.next())) {
                System.out.println("Invalid username or password!");
                return;
            }

            System.out.println("Welcome, " + name);

            String option = "";
            while (!option.equals("0")) {
                System.out.println("\n1. Add train");
                System.out.println("0. Exit");
                option = scanner.next();

                if (option.equals("1")) {
                    addTrain(scanner);
                } else if (!option.equals("0")) {
                    System.out.println("Invalid option!");
                }
            }
        } catch (IOException ex) {
            System.out.println("Could not read or save admins.json");
        }
    }

    private static void addTrain(Scanner scanner) {
        try {
            System.out.println("Train ID (e.g. vande11)");
            String trainId = scanner.next();

            System.out.println("Train number");
            String trainNo = scanner.next();

            System.out.println("Number of stations");
            int count = Integer.parseInt(scanner.next());
            if (count < 2) {
                System.out.println("A train needs at least 2 stations!");
                return;
            }

            List<String> stations = new ArrayList<>();
            Map<String, String> stationTimes = new LinkedHashMap<>();   // keeps route order

            for (int i = 1; i <= count; i++) {
                System.out.println("Station " + i + " name");
                String station = scanner.next().toLowerCase();

                System.out.println("Time at " + station + " (HH:mm)");
                LocalTime time = LocalTime.parse(scanner.next());

                if (stations.contains(station)) {
                    System.out.println("Station repeated!");
                    return;
                }
                stations.add(station);
                stationTimes.put(station, time.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            }

            System.out.println("Seat rows");
            int rows = Integer.parseInt(scanner.next());
            System.out.println("Seats per row");
            int columns = Integer.parseInt(scanner.next());
            if (rows < 1 || columns < 1) {
                System.out.println("Rows and seats must be at least 1!");
                return;
            }

            List<List<Integer>> seats = new ArrayList<>();
            for (int i = 0; i < rows; i++) {
                seats.add(new ArrayList<>(Collections.nCopies(columns, 0)));
            }

            Train train = new Train(trainId, trainNo, seats, stationTimes, stations);

            if (new TrainService().addTrain(train)) {
                System.out.println("Train added!");
            } else {
                System.out.println("A train with this ID already exists!");
            }
        } catch (NumberFormatException | DateTimeParseException ex) {
            System.out.println("Invalid number or time. Train not added.");
        } catch (IOException ex) {
            System.out.println("Could not save the train.");
        }
    }
}
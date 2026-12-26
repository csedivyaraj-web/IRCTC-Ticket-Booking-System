package ticket.booking;

import ticket.booking.services.AdminService;

import java.io.IOException;
import java.util.Scanner;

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
                System.out.println("\n0. Exit");    // step 2 options go here
                option = scanner.next();
            }
        } catch (IOException ex) {
            System.out.println("Could not read or save admins.json");
        }
    }
}
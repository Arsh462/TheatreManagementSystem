package miniproject;

import java.util.function.Predicate;

public class AdminMenu {

    static void adminMenu(String username) {
        int choice;
        do {
            System.out.println("\n========== ADMIN DASHBOARD ==========");
            System.out.println("Logged in as: " + username);
            System.out.println("1. Theatre Approvals");
            System.out.println("2. View All Data");
            System.out.println("3. Logout");
            choice = Input.number("Enter your choice: ");
            switch (choice) {
                case 1:
                    approvalMenu();
                    break;
                case 2:
                    dataMenu();
                    break;
                case 3:
                    System.out.println("Logging out...");
                    break;
                default:
                    System.out.println("Enter a valid choice!");
            }
        } while (choice != 3);
    }

    static void approvalMenu() {
        int choice;
        do {
            System.out.println("\n---------- THEATRE APPROVALS ----------");
            System.out.println("1. Pending Requests");
            System.out.println("2. Rejected Theatres");
            System.out.println("3. Approve Theatre");
            System.out.println("4. Reject Theatre");
            System.out.println("5. Back");
            choice = Input.number("Enter your choice: ");
            switch (choice) {
                case 1:
                    printTheatres("PENDING");
                    break;
                case 2:
                    printTheatres("REJECTED");
                    break;
                case 3:
                    printTheatres("PENDING");
                    printTheatres("REJECTED");
                    TheatreDataHandling.approveTheatre(Input.text("\nEnter Theatre ID to approve: "));
                    break;
                case 4:
                    printTheatres("PENDING");
                    TheatreDataHandling.rejectTheatre(Input.text("\nEnter Theatre ID to reject: "));
                    break;
                case 5:
                    System.out.println("Returning to Admin Dashboard...");
                    break;
                default:
                    System.out.println("Enter a valid choice!");
            }
        } while (choice != 5);
    }

    static void printTheatres(String status) {
        boolean found = false;
        System.out.println("\n---------- " + status + " THEATRES ----------");
        for (String[] r : FileUtil.read("theatre_data.csv")) {
            if (!r[4].equals(status)) {
                continue;
            }
            found = true;
            System.out.println("\nTheatre ID: " + r[0]);
            System.out.println("Theatre Name: " + r[3]);
            System.out.println("Mobile: " + r[1]);
            if (status.equals("PENDING") && r[6].equals("YES")) {
                System.out.println("Request Type: APPEAL (previously rejected on " + (r[5].isEmpty() ? "unknown date" : r[5]) + ")");
            } else if (status.equals("PENDING")) {
                System.out.println("Request Type: NEW REGISTRATION");
            }
            if (status.equals("REJECTED")) {
                System.out.println("Rejected On: " + (r[5].isEmpty() ? "unknown date" : r[5]));
                System.out.println("Appeal Allowed From: " + TheatreDataHandling.appealDateText(r));
            }
        }
        if (!found) {
            System.out.println("No " + status.toLowerCase() + " theatres found!");
        }
    }

    static void dataMenu() {
        int choice;
        do {
            System.out.println("\n---------- VIEW ALL DATA ----------");
            System.out.println("1. Users");
            System.out.println("2. Theatres");
            System.out.println("3. Movies");
            System.out.println("4. Screens");
            System.out.println("5. Shows");
            System.out.println("6. Bookings");
            System.out.println("7. Counter Staff");
            System.out.println("8. Back");
            choice = Input.number("Enter your choice: ");
            switch (choice) {
                case 1:
                    printTable("user_data.csv", "USERS", r -> true);
                    break;
                case 2:
                    printTable("theatre_data.csv", "THEATRES", r -> true);
                    break;
                case 3:
                    printTable("movies.csv", "MOVIES", r -> true);
                    break;
                case 4:
                    printTable("screens.csv", "SCREENS", r -> true);
                    break;
                case 5:
                    printTable("shows.csv", "SHOWS", r -> true);
                    break;
                case 6:
                    printTable("bookings.csv", "BOOKINGS", r -> true);
                    break;
                case 7:
                    printTable("counter_staff.csv", "COUNTER STAFF", r -> true);
                    break;
                case 8:
                    System.out.println("Returning to Admin Dashboard...");
                    break;
                default:
                    System.out.println("Enter a valid choice!");
            }
        } while (choice != 8);
    }

    static void printTable(String file, String title, Predicate<String[]> filter) {
        String[] headers = FileUtil.header(file).split(",");
        int count = 0;
        System.out.println("\n---------- " + title + " ----------");
        for (String[] r : FileUtil.read(file)) {
            if (!filter.test(r)) {
                continue;
            }
            count++;
            System.out.println("\n#" + count);
            for (int i = 0; i < headers.length; i++) {
                String value = headers[i].toLowerCase().contains("password") ? "****" : r[i];
                System.out.println(headers[i] + ": " + (value.isEmpty() ? "-" : value));
            }
        }
        if (count == 0) {
            System.out.println("No records found!");
        } else {
            System.out.println("\nTotal records: " + count);
        }
    }
}

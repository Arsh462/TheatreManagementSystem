package miniproject;

import java.util.*;

public class StaffMenu {

    static void staffMenu(String[] staff) {
        String theatreId = staff[1];
        String username = staff[2];
        int choice;
        do {
            System.out.println("\n========== COUNTER DASHBOARD ==========");
            System.out.println("Theatre: " + TheatreDataHandling.getTheatreName(theatreId));
            System.out.println("Staff: " + username);
            System.out.println("1. View Shows");
            System.out.println("2. Book Ticket");
            System.out.println("3. My Bookings");
            System.out.println("4. Logout");
            choice = Input.number("Enter your choice: ");
            switch (choice) {
                case 1:
                    viewShows(theatreId);
                    break;
                case 2:
                    bookTicket(theatreId, username);
                    break;
                case 3:
                    myBookings(theatreId, username);
                    break;
                case 4:
                    System.out.println("Logging out...");
                    break;
                default:
                    System.out.println("Enter a valid choice!");
            }
        } while (choice != 4);
    }

    static List<String[]> upcomingShows(String theatreId) {
        List<String[]> list = new ArrayList<>();
        for (String[] s : FileUtil.read("shows.csv")) {
            if (s[1].equals(theatreId) && BookingUtil.isBookable(s)
                    && TheatreDataHandling.checkActiveMovie(theatreId, s[2])) {
                list.add(s);
            }
        }
        return list;
    }

    static void printShows(String theatreId, List<String[]> list) {
        for (int i = 0; i < list.size(); i++) {
            String[] s = list.get(i);
            String[] screen = TheatreDataHandling.getScreen(theatreId, s[4]);
            int capacity = FileUtil.toInt(screen[3], 0) * FileUtil.toInt(screen[4], 0);
            System.out.println("\n" + (i + 1) + ". Show ID: " + s[0]);
            System.out.println("Movie: " + TheatreDataHandling.getMovieName(s[2]));
            System.out.println("Show Time: " + FileUtil.format(s[3]));
            System.out.println("Screen Number: " + s[4] + " (" + screen[2] + ")");
            System.out.println("Ticket Price: Rs. " + TheatreDataHandling.getShowPrice(s));
            System.out.println("Available Seats: " + Math.max(0, capacity - BookingUtil.bookedCount(s[0])) + " / " + capacity);
        }
    }

    static void viewShows(String theatreId) {
        List<String[]> list = upcomingShows(theatreId);
        System.out.println("\n---------- UPCOMING SHOWS ----------");
        if (list.isEmpty()) {
            System.out.println("No upcoming shows available!");
            return;
        }
        printShows(theatreId, list);
    }

    static String askCustomer() {
        while (true) {
            String number = Input.line("\nEnter customer mobile number (press Enter to skip for walk-in): ");
            if (number.isEmpty() || number.matches("[0-9]{10}")) {
                return number;
            }
            System.out.println("Enter a Valid Number!");
        }
    }

    static void bookTicket(String theatreId, String username) {
        List<String[]> list = upcomingShows(theatreId);
        System.out.println("\n---------- BOOK TICKET ----------");
        if (list.isEmpty()) {
            System.out.println("No upcoming shows available for booking!");
            return;
        }
        printShows(theatreId, list);
        System.out.println((list.size() + 1) + ". Back");

        int choice = Input.number("\nSelect a show: ");
        if (choice == list.size() + 1) {
            return;
        }
        if (choice < 1 || choice > list.size()) {
            System.out.println("Invalid show selection!");
            return;
        }
        String showId = list.get(choice - 1)[0];
        String customer = askCustomer();

        BookingUtil.bookSeats(showId, customer, "COUNTER", username);
    }

    static void myBookings(String theatreId, String username) {
        List<String> showIds = new ArrayList<>();
        for (String[] s : FileUtil.read("shows.csv")) {
            if (s[1].equals(theatreId)) {
                showIds.add(s[0]);
            }
        }
        boolean found = false;
        System.out.println("\n---------- MY BOOKINGS ----------");
        for (String[] b : FileUtil.read("bookings.csv")) {
            if (showIds.contains(b[2]) && b[7].equals("COUNTER") && b[8].equalsIgnoreCase(username)) {
                found = true;
                TheatreDataHandling.displayBooking(b);
            }
        }
        if (!found) {
            System.out.println("No bookings made by you yet!");
        }
    }
}

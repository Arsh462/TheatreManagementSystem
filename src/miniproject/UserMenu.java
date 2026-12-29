package miniproject;

import java.time.LocalDateTime;
import java.util.*;

public class UserMenu {

    static void searchMovies(String userNumber) {
        String term = Input.text("\nEnter movie name or part of it (for example: ama): ");
        movies(userNumber, term);
    }

    static void movies(String userNumber, String filter) {
        List<String[]> shows = FileUtil.read("shows.csv");
        List<String> names = new ArrayList<>();
        List<String> languages = new ArrayList<>();
        List<List<String>> idGroups = new ArrayList<>();

        for (String[] m : FileUtil.read("movies.csv")) {
            if (!m[4].equals("ACTIVE") || !TheatreDataHandling.isApproved(m[1])) {
                continue;
            }
            if (!filter.isEmpty() && !m[2].toLowerCase().contains(filter.toLowerCase())) {
                continue;
            }
            boolean hasShow = false;
            for (String[] s : shows) {
                if (s[2].equals(m[0]) && s[1].equals(m[1]) && BookingUtil.isBookable(s)) {
                    hasShow = true;
                    break;
                }
            }
            if (!hasShow) {
                continue;
            }
            int index = -1;
            for (int i = 0; i < names.size(); i++) {
                if (names.get(i).equalsIgnoreCase(m[2]) && languages.get(i).equalsIgnoreCase(m[3])) {
                    index = i;
                    break;
                }
            }
            if (index == -1) {
                names.add(m[2]);
                languages.add(m[3]);
                List<String> ids = new ArrayList<>();
                ids.add(m[0]);
                idGroups.add(ids);
            } else {
                idGroups.get(index).add(m[0]);
            }
        }

        if (filter.isEmpty()) {
            System.out.println("\n---------- AVAILABLE MOVIES ----------");
        } else {
            System.out.println("\n---------- SEARCH RESULTS FOR '" + filter + "' ----------");
        }
        if (names.isEmpty()) {
            System.out.println(filter.isEmpty() ? "No movies available!" : "No available movies match '" + filter + "'.");
            return;
        }
        for (int i = 0; i < names.size(); i++) {
            System.out.println((i + 1) + ". " + names.get(i) + " (" + languages.get(i) + ")");
        }
        System.out.println((names.size() + 1) + ". Back");

        int choice = Input.number("\nSelect a movie by its number: ");
        if (choice == names.size() + 1) {
            return;
        }
        if (choice < 1 || choice > names.size()) {
            System.out.println("Invalid movie selection!");
            return;
        }
        theatres(idGroups.get(choice - 1), userNumber);
    }

    static void theatres(List<String> movieIds, String userNumber) {
        List<String> theatreIds = new ArrayList<>();
        for (String[] s : FileUtil.read("shows.csv")) {
            if (movieIds.contains(s[2]) && BookingUtil.isBookable(s) && !theatreIds.contains(s[1])) {
                theatreIds.add(s[1]);
            }
        }
        if (theatreIds.isEmpty()) {
            System.out.println("No theatres available!");
            return;
        }

        System.out.println("\n---------- AVAILABLE THEATRES ----------");
        for (int i = 0; i < theatreIds.size(); i++) {
            System.out.println((i + 1) + ". " + TheatreDataHandling.getTheatreName(theatreIds.get(i)));
        }
        System.out.println((theatreIds.size() + 1) + ". Back");

        int choice = Input.number("\nSelect a theatre: ");
        if (choice == theatreIds.size() + 1) {
            return;
        }
        if (choice < 1 || choice > theatreIds.size()) {
            System.out.println("Invalid theatre selection!");
            return;
        }
        shows(movieIds, theatreIds.get(choice - 1), userNumber);
    }

    static void shows(List<String> movieIds, String theatreId, String userNumber) {
        List<String[]> list = new ArrayList<>();
        for (String[] s : FileUtil.read("shows.csv")) {
            if (s[1].equals(theatreId) && movieIds.contains(s[2]) && BookingUtil.isBookable(s)) {
                list.add(s);
            }
        }

        System.out.println("\n---------- AVAILABLE SHOWS ----------");
        if (list.isEmpty()) {
            System.out.println("No upcoming shows available!");
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            String[] s = list.get(i);
            String[] screen = TheatreDataHandling.getScreen(theatreId, s[4]);
            int capacity = FileUtil.toInt(screen[3], 0) * FileUtil.toInt(screen[4], 0);
            System.out.println("\n" + (i + 1) + ". Show ID: " + s[0]);
            System.out.println("Show Time: " + FileUtil.format(s[3]));
            System.out.println("Screen Number: " + s[4] + " (" + screen[2] + ")");
            System.out.println("Ticket Price: Rs. " + TheatreDataHandling.getShowPrice(s));
            System.out.println("Available Seats: " + Math.max(0, capacity - BookingUtil.bookedCount(s[0])) + " / " + capacity);
        }
        System.out.println((list.size() + 1) + ". Back");

        int choice = Input.number("\nSelect a show: ");
        if (choice == list.size() + 1) {
            return;
        }
        if (choice < 1 || choice > list.size()) {
            System.out.println("Invalid show selection!");
            return;
        }
        seats(list.get(choice - 1)[0], userNumber);
    }

    static void seats(String showId, String userNumber) {
        String userName = DataHandling.getUserName(userNumber);
        if (userName.isEmpty()) {
            userName = userNumber;
        }
        BookingUtil.bookSeats(showId, userNumber, "ONLINE", userName);
    }

    static void cancelTicket(String userNumber) {
        List<String[]> all = FileUtil.read("bookings.csv");
        List<String[]> mine = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (String[] b : all) {
            LocalDateTime showTime = FileUtil.parse(b[5]);
            if (b[1].equals(userNumber) && b[7].equals("ONLINE") && !BookingUtil.isCancelled(b)
                    && showTime != null && showTime.isAfter(now)) {
                mine.add(b);
            }
        }
        System.out.println("\n---------- CANCEL TICKET ----------");
        if (mine.isEmpty()) {
            System.out.println("No upcoming tickets to cancel!");
            return;
        }
        for (int i = 0; i < mine.size(); i++) {
            String[] b = mine.get(i);
            System.out.println("\n" + (i + 1) + ". Booking ID: " + b[0]);
            System.out.println("Movie: " + b[3]);
            System.out.println("Theatre: " + b[4]);
            System.out.println("Show Time: " + FileUtil.format(b[5]));
            System.out.println("Seat: " + b[6]);
            System.out.println("Cancellation: " + BookingUtil.cancelStatus(b));
        }
        System.out.println((mine.size() + 1) + ". Back");

        int choice = Input.number("\nSelect a ticket to cancel: ");
        if (choice == mine.size() + 1) {
            return;
        }
        if (choice < 1 || choice > mine.size()) {
            System.out.println("Invalid ticket selection!");
            return;
        }
        String[] ticket = mine.get(choice - 1);
        if (!BookingUtil.canCancel(ticket)) {
            System.out.println("\nThis ticket cannot be cancelled: " + BookingUtil.cancelStatus(ticket) + ".");
            return;
        }
        int refund = BookingUtil.refundAmount(ticket);
        int fee = FileUtil.toInt(ticket[10], 0);
        System.out.println("\nRefund: Rs. " + refund);
        if (fee > 0) {
            System.out.println("Booking fee of Rs. " + fee + " is not refundable.");
        }
        if (!Input.confirm("Cancel booking " + ticket[0] + " (seat " + ticket[6] + ")? (yes/no): ")) {
            System.out.println("Cancellation aborted.");
            return;
        }
        ticket[11] = "CANCELLED";
        FileUtil.rewrite("bookings.csv", all);
        System.out.println("\n---------- TICKET CANCELLED ----------");
        System.out.println("Booking ID: " + ticket[0]);
        System.out.println("Seat " + ticket[6] + " has been released.");
        System.out.println("Refund: Rs. " + refund);
    }

    static void printTickets(String userNumber, boolean active) {
        boolean found = false;
        LocalDateTime now = LocalDateTime.now();
        for (String[] b : FileUtil.read("bookings.csv")) {
            if (!b[1].equals(userNumber)) {
                continue;
            }
            LocalDateTime showTime = FileUtil.parse(b[5]);
            if (showTime == null) {
                continue;
            }
            boolean cancelled = BookingUtil.isCancelled(b);
            boolean isActive = !cancelled && now.isBefore(showTime.plusMinutes(30));
            if (isActive == active) {
                System.out.println("Booking ID: " + b[0]);
                System.out.println("Movie: " + b[3]);
                System.out.println("Theatre: " + b[4]);
                System.out.println("Show Time: " + FileUtil.format(b[5]));
                System.out.println("Seat: " + b[6]);
                int paid = FileUtil.toInt(b[9], 0) + FileUtil.toInt(b[10], 0);
                System.out.println("Amount paid: " + (b[9].isEmpty() ? "-" : "Rs. " + paid));
                if (cancelled) {
                    System.out.println("Status: CANCELLED");
                }
                System.out.println("--------------------------------");
                found = true;
            }
        }
        if (!found) {
            System.out.println(active ? "No active tickets found!" : "No past tickets found!");
        }
    }

    static void tickets(String userNumber) {
        System.out.println("\n---------- ACTIVE TICKETS ----------");
        printTickets(userNumber, true);
    }

    static void past_tickets(String userNumber) {
        System.out.println("\n---------- PAST TICKETS ----------");
        printTickets(userNumber, false);
    }

    static void mainMenu(String number) {
        int value;
        do {
            System.out.println("\n<-----------------Welcome to Main Menu----------------->");
            System.out.println("Press 1 for Available Movies");
            System.out.println("Press 2 to Search Movies");
            System.out.println("Press 3 to See Active Tickets");
            System.out.println("Press 4 for Past Tickets");
            System.out.println("Press 5 to Cancel a Ticket");
            System.out.println("Press 6 for Exit");
            value = Input.number("Enter your choice: ");
            try {
                switch (value) {
                    case 1:
                        movies(number, "");
                        break;
                    case 2:
                        searchMovies(number);
                        break;
                    case 3:
                        tickets(number);
                        break;
                    case 4:
                        past_tickets(number);
                        break;
                    case 5:
                        cancelTicket(number);
                        break;
                    case 6:
                        System.out.println("Thank you for visiting!");
                        break;
                    default:
                        System.out.println("Enter number between 1-6");
                }
            } catch (GoBackException e) {
                System.out.println("\nGoing back to the previous menu...");
            }
        } while (value != 6);
    }
}

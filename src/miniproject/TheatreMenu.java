package miniproject;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class TheatreMenu {

    static final int MAX_PRICE = 10000;

    static void pendingMenu(String number) {
        int choice;
        do {
            System.out.println("\n---------- REGISTRATION PENDING ----------");
            String[] current = TheatreDataHandling.findTheatreByNumber(number);
            if (current != null && current[6].equals("YES")) {
                System.out.println("Your appeal is awaiting admin review.");
            } else {
                System.out.println("Your theatre registration is awaiting admin approval.");
            }
            System.out.println("1. Check Approval Status");
            System.out.println("2. Logout");
            choice = Input.number("Enter your choice: ");
            try {
            switch (choice) {
                case 1:
                    String status = TheatreDataHandling.getTheatreStatus(number);
                    if (status.equals("APPROVED")) {
                        System.out.println("\nYour registration has been approved!");
                        theatreMenu(TheatreDataHandling.getTheatreId(number));
                        return;
                    } else if (status.equals("REJECTED")) {
                        System.out.println("\nYour registration has been rejected.");
                        rejectedMenu(number);
                        return;
                    } else {
                        System.out.println("\nYour request is still pending.");
                        System.out.println("Please check again later.");
                    }
                    break;
                case 2:
                    System.out.println("Logging out...");
                    break;
                default:
                    System.out.println("Enter a valid choice!");
            }
            } catch (GoBackException e) {
                System.out.println("\nGoing back to the previous menu...");
            }
        } while (choice != 2);
    }

    static void rejectedMenu(String number) {
        int choice;
        do {
            String[] theatre = TheatreDataHandling.findTheatreByNumber(number);
            if (theatre == null || !theatre[4].equals("REJECTED")) {
                return;
            }
            System.out.println("\n---------- REGISTRATION REJECTED ----------");
            System.out.println("Your registration request has been rejected.");
            if (!theatre[5].isEmpty()) {
                System.out.println("Rejected On: " + theatre[5]);
            }
            if (TheatreDataHandling.canAppeal(theatre)) {
                System.out.println("You can appeal now.");
            } else {
                System.out.println("You can appeal on or after: " + TheatreDataHandling.appealDateText(theatre));
            }
            System.out.println("1. Appeal for Approval");
            System.out.println("2. Logout");
            choice = Input.number("Enter your choice: ");
            try {
            switch (choice) {
                case 1:
                    if (TheatreDataHandling.appealTheatre(number)) {
                        return;
                    }
                    break;
                case 2:
                    System.out.println("Logging out...");
                    break;
                default:
                    System.out.println("Enter a valid choice!");
            }
            } catch (GoBackException e) {
                System.out.println("\nGoing back to the previous menu...");
            }
        } while (choice != 2);
    }

    static void theatreMenu(String theatreId) {
        int choice;
        do {
            System.out.println("\n========== THEATRE DASHBOARD ==========");
            System.out.println("1. Manage Movies");
            System.out.println("2. Manage Screens");
            System.out.println("3. Manage Shows");
            System.out.println("4. Booking Details");
            System.out.println("5. History");
            System.out.println("6. Staff Management");
            System.out.println("7. Cancellation Policy");
            System.out.println("8. Logout");
            choice = Input.number("\nEnter your choice: ");
            try {
            switch (choice) {
                case 1:
                    movieMenu(theatreId);
                    break;
                case 2:
                    screenMenu(theatreId);
                    break;
                case 3:
                    showMenu(theatreId);
                    break;
                case 4:
                    bookingDetails(theatreId);
                    break;
                case 5:
                    historyMenu(theatreId);
                    break;
                case 6:
                    staffMenu(theatreId);
                    break;
                case 7:
                    cancellationPolicy(theatreId);
                    break;
                case 8:
                    System.out.println("\nLogging out...");
                    break;
                default:
                    System.out.println("Enter a valid choice!");
            }
            } catch (GoBackException e) {
                System.out.println("\nGoing back to the previous menu...");
            }
        } while (choice != 8);
    }

    static void cancellationPolicy(String theatreId) {
        System.out.println("\n---------- CANCELLATION POLICY ----------");
        System.out.println("Current policy: " + TheatreDataHandling.cancelPolicyText(TheatreDataHandling.getCancelHours(theatreId)));
        if (!Input.confirm("\nDo you want to change it? (yes/no): ")) {
            return;
        }
        int hours = Input.number("Hours before show start until which users can cancel (0 = no cancellation, max 72): ");
        while (hours < 0 || hours > 72) {
            System.out.println("Value must be between 0 and 72!");
            hours = Input.number("Hours before show start until which users can cancel (0 = no cancellation, max 72): ");
        }
        TheatreDataHandling.setCancelHours(theatreId, hours);
    }

    static void movieMenu(String theatreId) {
        int choice;
        do {
            System.out.println("\n---------- MOVIE MANAGEMENT ----------");
            System.out.println("1. Add Movie");
            System.out.println("2. View Movies");
            System.out.println("3. Update Movie Name / Language");
            System.out.println("4. Deactivate Movie");
            System.out.println("5. Activate Movie");
            System.out.println("6. Back");
            choice = Input.number("Enter your choice: ");
            try {
            switch (choice) {
                case 1:
                    addMovie(theatreId);
                    break;
                case 2:
                    TheatreDataHandling.viewMovies(theatreId);
                    break;
                case 3:
                    TheatreDataHandling.viewMovies(theatreId);
                    String updateId = Input.text("\nEnter Movie ID: ");
                    String newName = Input.text("Enter new movie name: ");
                    String newLanguage = Input.text("Enter new language: ");
                    TheatreDataHandling.updateMovie(theatreId, updateId, newName, newLanguage);
                    break;
                case 4:
                    TheatreDataHandling.viewMovies(theatreId);
                    TheatreDataHandling.deactivateMovie(theatreId, Input.text("\nEnter Movie ID to deactivate: "));
                    break;
                case 5:
                    TheatreDataHandling.viewMovies(theatreId);
                    TheatreDataHandling.activateMovie(theatreId, Input.text("\nEnter Movie ID to activate: "));
                    break;
                case 6:
                    System.out.println("Returning to Theatre Dashboard...");
                    break;
                default:
                    System.out.println("Enter a valid choice!");
            }
            } catch (GoBackException e) {
                System.out.println("\nGoing back to the previous menu...");
            }
        } while (choice != 6);
    }

    static void addMovie(String theatreId) {
        String movieName = Input.text("\nEnter movie name: ");
        String language = Input.text("Enter language: ");
        if (TheatreDataHandling.movieExists(theatreId, movieName, language)) {
            System.out.println("This movie already exists in your theatre!");
            return;
        }
        TheatreDataHandling.addMovie(TheatreDataHandling.generateMovieId(), theatreId, movieName, language);
    }

    static void screenMenu(String theatreId) {
        int choice;
        do {
            System.out.println("\n---------- SCREEN MANAGEMENT ----------");
            System.out.println("1. Add Screen");
            System.out.println("2. View Screens");
            System.out.println("3. Update Screen");
            System.out.println("4. Deactivate Screen");
            System.out.println("5. Back");
            choice = Input.number("Enter your choice: ");
            try {
            switch (choice) {
                case 1:
                    addScreen(theatreId);
                    break;
                case 2:
                    TheatreDataHandling.viewScreens(theatreId);
                    break;
                case 3:
                    updateScreen(theatreId);
                    break;
                case 4:
                    TheatreDataHandling.viewScreens(theatreId);
                    TheatreDataHandling.deactivateScreen(theatreId, String.valueOf(Input.number("\nEnter screen number: ")));
                    break;
                case 5:
                    System.out.println("Returning to Theatre Dashboard...");
                    break;
                default:
                    System.out.println("Enter a valid choice!");
            }
            } catch (GoBackException e) {
                System.out.println("\nGoing back to the previous menu...");
            }
        } while (choice != 5);
    }

    static int readDimension(String prompt, int max) {
        int value = Input.number(prompt);
        while (value < 1 || value > max) {
            System.out.println("Value must be between 1 and " + max + "!");
            value = Input.number(prompt);
        }
        return value;
    }

    static void addScreen(String theatreId) {
        String screenName = Input.text("\nEnter screen name: ");
        int rows = readDimension("Enter number of rows (1-26): ", 26);
        int columns = readDimension("Enter number of columns (1-30): ", 30);
        TheatreDataHandling.addScreen(theatreId, screenName, rows, columns);
    }

    static void updateScreen(String theatreId) {
        TheatreDataHandling.viewScreens(theatreId);
        String screenNo = String.valueOf(Input.number("\nEnter screen number to update: "));
        if (!TheatreDataHandling.checkScreenNo(theatreId, screenNo)) {
            System.out.println("Screen not found!");
            return;
        }
        String screenName = Input.text("Enter new screen name: ");
        int rows = readDimension("Enter new number of rows (1-26): ", 26);
        int columns = readDimension("Enter new number of columns (1-30): ", 30);
        TheatreDataHandling.updateScreen(theatreId, screenNo, screenName, rows, columns);
    }

    static void showMenu(String theatreId) {
        int choice;
        do {
            System.out.println("\n---------- SHOW MANAGEMENT ----------");
            System.out.println("1. Add Show");
            System.out.println("2. View Shows");
            System.out.println("3. Update Show");
            System.out.println("4. Update Ticket Price");
            System.out.println("5. Back");
            choice = Input.number("Enter your choice: ");
            try {
            switch (choice) {
                case 1:
                    addShow(theatreId);
                    break;
                case 2:
                    TheatreDataHandling.viewShows(theatreId);
                    break;
                case 3:
                    updateShow(theatreId);
                    break;
                case 4:
                    updatePrice(theatreId);
                    break;
                case 5:
                    System.out.println("Returning to Theatre Dashboard...");
                    break;
                default:
                    System.out.println("Enter a valid choice!");
            }
            } catch (GoBackException e) {
                System.out.println("\nGoing back to the previous menu...");
            }
        } while (choice != 5);
    }

    static void updatePrice(String theatreId) {
        TheatreDataHandling.viewShows(theatreId);
        String showId = Input.text("\nEnter Show ID to change the ticket price: ").toUpperCase();
        if (!TheatreDataHandling.checkShowBelongsToTheatre(theatreId, showId)) {
            System.out.println("Show not found!");
            return;
        }
        String[] show = TheatreDataHandling.findShow(showId);
        if (!FileUtil.isFuture(show[3])) {
            System.out.println("Started or past shows cannot be updated!");
            return;
        }
        int price = readDimension("Enter new ticket price in Rs. (1-" + MAX_PRICE + "): ", MAX_PRICE);
        TheatreDataHandling.updatePrice(theatreId, show[0], price);
    }

    static LocalDateTime readFutureDateTime(String label) {
        String date = Input.line("Enter " + label + "date (yyyy-MM-dd): ");
        String time = Input.line("Enter " + label + "time (HH:mm): ");
        LocalDateTime when;
        try {
            when = LocalDateTime.parse(date + "T" + time);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date or time format!");
            return null;
        }
        if (!when.isAfter(LocalDateTime.now())) {
            System.out.println("Show date and time must be in the future!");
            return null;
        }
        return when;
    }

    static void addShow(String theatreId) {
        TheatreDataHandling.viewActiveMovies(theatreId);
        String movieId = Input.text("\nEnter Movie ID: ").toUpperCase();
        if (!TheatreDataHandling.checkActiveMovie(theatreId, movieId)) {
            System.out.println("Invalid or inactive movie!");
            return;
        }
        TheatreDataHandling.viewActiveScreens(theatreId);
        String screenNo = String.valueOf(Input.number("\nEnter Screen No: "));
        int totalSeats = TheatreDataHandling.getScreenCapacity(theatreId, screenNo);
        if (totalSeats == -1) {
            System.out.println("Invalid or inactive screen!");
            return;
        }
        LocalDateTime when = readFutureDateTime("show ");
        if (when == null) {
            return;
        }
        if (!TheatreDataHandling.checkShowAvailability(theatreId, screenNo, when, "")) {
            System.out.println("Another show is already scheduled on this screen within "
                    + TheatreDataHandling.SHOW_GAP_MINUTES + " minutes of this time!");
            return;
        }
        int price = readDimension("Enter ticket price in Rs. (1-" + MAX_PRICE + "): ", MAX_PRICE);
        TheatreDataHandling.addShow(TheatreDataHandling.generateShowId(), theatreId, movieId, when, screenNo, totalSeats, price);
    }

    static void updateShow(String theatreId) {
        TheatreDataHandling.viewShows(theatreId);
        String showId = Input.text("\nEnter Show ID to update: ").toUpperCase();
        if (!TheatreDataHandling.checkShowBelongsToTheatre(theatreId, showId)) {
            System.out.println("Show not found!");
            return;
        }
        String[] show = TheatreDataHandling.findShow(showId);
        if (!FileUtil.isFuture(show[3])) {
            System.out.println("Started or past shows cannot be updated!");
            return;
        }
        if (TheatreDataHandling.hasBookings(show[0])) {
            System.out.println("Shows that already have bookings cannot be updated!");
            return;
        }
        TheatreDataHandling.viewActiveScreens(theatreId);
        String screenNo = String.valueOf(Input.number("\nEnter new Screen No: "));
        int totalSeats = TheatreDataHandling.getScreenCapacity(theatreId, screenNo);
        if (totalSeats == -1) {
            System.out.println("Invalid or inactive screen!");
            return;
        }
        LocalDateTime when = readFutureDateTime("new show ");
        if (when == null) {
            return;
        }
        if (!TheatreDataHandling.checkShowAvailability(theatreId, screenNo, when, show[0])) {
            System.out.println("Another show is already scheduled on this screen within "
                    + TheatreDataHandling.SHOW_GAP_MINUTES + " minutes of this time!");
            return;
        }
        TheatreDataHandling.updateShow(theatreId, show[0], when, screenNo, totalSeats);
    }

    static void bookingDetails(String theatreId) {
        int choice;
        do {
            System.out.println("\n---------- BOOKING DETAILS ----------");
            System.out.println("1. View All Bookings");
            System.out.println("2. View Bookings by Show");
            System.out.println("3. Back");
            choice = Input.number("Enter your choice: ");
            try {
            switch (choice) {
                case 1:
                    TheatreDataHandling.viewAllBookings(theatreId);
                    break;
                case 2:
                    TheatreDataHandling.viewShows(theatreId);
                    TheatreDataHandling.viewBookingsByShow(theatreId, Input.text("\nEnter Show ID: "));
                    break;
                case 3:
                    System.out.println("Returning to Theatre Dashboard...");
                    break;
                default:
                    System.out.println("Enter a valid choice!");
            }
            } catch (GoBackException e) {
                System.out.println("\nGoing back to the previous menu...");
            }
        } while (choice != 3);
    }

    static void historyMenu(String theatreId) {
        int choice;
        do {
            System.out.println("\n---------- HISTORY ----------");
            System.out.println("1. Past Movies");
            System.out.println("2. Past Shows");
            System.out.println("3. Inactive Screens");
            System.out.println("4. Back");
            choice = Input.number("Enter your choice: ");
            try {
            switch (choice) {
                case 1:
                    TheatreDataHandling.pastMovies(theatreId);
                    break;
                case 2:
                    TheatreDataHandling.pastShows(theatreId);
                    break;
                case 3:
                    TheatreDataHandling.inactiveScreens(theatreId);
                    break;
                case 4:
                    System.out.println("Returning to Theatre Dashboard...");
                    break;
                default:
                    System.out.println("Enter a valid choice!");
            }
            } catch (GoBackException e) {
                System.out.println("\nGoing back to the previous menu...");
            }
        } while (choice != 4);
    }

    static void staffMenu(String theatreId) {
        int choice;
        do {
            System.out.println("\n---------- STAFF MANAGEMENT ----------");
            System.out.println("1. Register Counter Staff");
            System.out.println("2. View Staff");
            System.out.println("3. Deactivate Staff");
            System.out.println("4. Back");
            choice = Input.number("Enter your choice: ");
            try {
            switch (choice) {
                case 1:
                    registerStaff(theatreId);
                    break;
                case 2:
                    TheatreDataHandling.viewStaff(theatreId);
                    break;
                case 3:
                    TheatreDataHandling.viewStaff(theatreId);
                    TheatreDataHandling.deactivateStaff(theatreId, Input.text("\nEnter Staff ID to deactivate: "));
                    break;
                case 4:
                    System.out.println("Returning to Theatre Dashboard...");
                    break;
                default:
                    System.out.println("Enter a valid choice!");
            }
            } catch (GoBackException e) {
                System.out.println("\nGoing back to the previous menu...");
            }
        } while (choice != 4);
    }

    static void registerStaff(String theatreId) {
        String username = Input.text("\nEnter username: ");
        if (TheatreDataHandling.checkStaffUsername(username)) {
            System.out.println("Username already exists!");
            return;
        }
        String password = Input.secret("Create password: ");
        String confirm = Input.secret("Confirm password: ");
        if (!password.equals(confirm)) {
            System.out.println("Passwords do not match!");
            return;
        }
        TheatreDataHandling.addStaff(TheatreDataHandling.generateStaffId(), theatreId, username, password);
    }
}

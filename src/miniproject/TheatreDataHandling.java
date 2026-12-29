package miniproject;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class TheatreDataHandling {

    static final String THEATRES = "theatre_data.csv";
    static final String MOVIES = "movies.csv";
    static final String SCREENS = "screens.csv";
    static final String SHOWS = "shows.csv";
    static final String BOOKINGS = "bookings.csv";
    static final String STAFF = "counter_staff.csv";
    static final int SHOW_GAP_MINUTES = 180;
    static final int APPEAL_DAYS = 30;
    static final int DEFAULT_TICKET_PRICE = 150;
    static final int DEFAULT_CANCEL_HOURS = 2;

    static boolean checkUser(String number) {
        for (String[] r : FileUtil.read(THEATRES)) {
            if (r[1].equals(number)) {
                return true;
            }
        }
        return false;
    }

    static boolean checkPassword(String number, String password) {
        for (String[] r : FileUtil.read(THEATRES)) {
            if (r[1].equals(number) && r[2].equals(password)) {
                return true;
            }
        }
        return false;
    }

    static String generateTheatreId() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        String theatreId;
        do {
            StringBuilder id = new StringBuilder("TN");
            for (int i = 0; i < 6; i++) {
                id.append(characters.charAt(random.nextInt(characters.length())));
            }
            theatreId = id.toString();
        } while (checkTheatreId(theatreId));
        return theatreId;
    }

    static boolean checkTheatreId(String theatreId) {
        for (String[] r : FileUtil.read(THEATRES)) {
            if (r[0].equals(theatreId)) {
                return true;
            }
        }
        return false;
    }

    static void addTheatre(String theatreId, String number, String password, String theatreName) {
        FileUtil.append(THEATRES, theatreId, number, password, theatreName, "PENDING", "", "", "");
        System.out.println("\nTheatre registered successfully!");
        System.out.println("Your Theatre ID: " + theatreId);
    }

    static String getTheatreStatus(String number) {
        for (String[] r : FileUtil.read(THEATRES)) {
            if (r[1].equals(number)) {
                return r[4];
            }
        }
        return "";
    }

    static String getTheatreId(String number) {
        for (String[] r : FileUtil.read(THEATRES)) {
            if (r[1].equals(number)) {
                return r[0];
            }
        }
        return "";
    }

    static String getTheatreName(String theatreId) {
        for (String[] r : FileUtil.read(THEATRES)) {
            if (r[0].equals(theatreId)) {
                return r[3];
            }
        }
        return "Unknown Theatre";
    }

    static boolean isApproved(String theatreId) {
        for (String[] r : FileUtil.read(THEATRES)) {
            if (r[0].equals(theatreId)) {
                return r[4].equals("APPROVED");
            }
        }
        return false;
    }

    static String generateMovieId() {
        return FileUtil.nextId(MOVIES, "M", 3);
    }

    static boolean movieExists(String theatreId, String movieName, String language) {
        for (String[] r : FileUtil.read(MOVIES)) {
            if (r[1].equals(theatreId) && r[2].equalsIgnoreCase(movieName) && r[3].equalsIgnoreCase(language)) {
                return true;
            }
        }
        return false;
    }

    static void addMovie(String movieId, String theatreId, String movieName, String language) {
        FileUtil.append(MOVIES, movieId, theatreId, movieName, language, "ACTIVE");
        System.out.println("\nMovie added successfully!");
        System.out.println("Movie ID: " + movieId);
    }

    static void viewMovies(String theatreId) {
        boolean found = false;
        System.out.println("\n---------- YOUR MOVIES ----------");
        for (String[] r : FileUtil.read(MOVIES)) {
            if (r[1].equals(theatreId)) {
                System.out.println("\nMovie ID: " + r[0]);
                System.out.println("Movie Name: " + r[2]);
                System.out.println("Language: " + r[3]);
                System.out.println("Status: " + r[4]);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No movies found!");
        }
    }

    static void updateMovie(String theatreId, String movieId, String movieName, String language) {
        List<String[]> movies = FileUtil.read(MOVIES);
        boolean found = false;
        for (String[] r : movies) {
            if (r[0].equalsIgnoreCase(movieId) && r[1].equals(theatreId)) {
                r[2] = movieName;
                r[3] = language;
                movieId = r[0];
                found = true;
                break;
            }
        }
        if (!found) {
            System.out.println("\nMovie ID not found!");
            return;
        }
        FileUtil.rewrite(MOVIES, movies);

        List<String> showIds = new ArrayList<>();
        for (String[] s : FileUtil.read(SHOWS)) {
            if (s[2].equals(movieId)) {
                showIds.add(s[0]);
            }
        }
        List<String[]> bookings = FileUtil.read(BOOKINGS);
        for (String[] b : bookings) {
            if (showIds.contains(b[2])) {
                b[3] = movieName;
            }
        }
        FileUtil.rewrite(BOOKINGS, bookings);
        System.out.println("\nMovie updated successfully!");
    }

    static void deactivateMovie(String theatreId, String movieId) {
        List<String[]> movies = FileUtil.read(MOVIES);
        boolean found = false;
        for (String[] r : movies) {
            if (r[0].equalsIgnoreCase(movieId) && r[1].equals(theatreId) && r[4].equals("ACTIVE")) {
                r[4] = "INACTIVE";
                found = true;
                break;
            }
        }
        if (found) {
            FileUtil.rewrite(MOVIES, movies);
            System.out.println("\nMovie deactivated successfully!");
        } else {
            System.out.println("\nMovie not found or already inactive!");
        }
    }

    static void activateMovie(String theatreId, String movieId) {
        List<String[]> movies = FileUtil.read(MOVIES);
        boolean found = false;
        for (String[] r : movies) {
            if (r[0].equalsIgnoreCase(movieId) && r[1].equals(theatreId) && r[4].equals("INACTIVE")) {
                r[4] = "ACTIVE";
                found = true;
                break;
            }
        }
        if (found) {
            FileUtil.rewrite(MOVIES, movies);
            System.out.println("\nMovie activated successfully!");
        } else {
            System.out.println("\nMovie not found or already active!");
        }
    }

    static boolean checkActiveMovie(String theatreId, String movieId) {
        for (String[] r : FileUtil.read(MOVIES)) {
            if (r[0].equalsIgnoreCase(movieId) && r[1].equals(theatreId) && r[4].equals("ACTIVE")) {
                return true;
            }
        }
        return false;
    }

    static void viewActiveMovies(String theatreId) {
        boolean found = false;
        System.out.println("\n---------- AVAILABLE MOVIES ----------");
        for (String[] r : FileUtil.read(MOVIES)) {
            if (r[1].equals(theatreId) && r[4].equals("ACTIVE")) {
                found = true;
                System.out.println("\nMovie ID: " + r[0]);
                System.out.println("Movie Name: " + r[2]);
                System.out.println("Language: " + r[3]);
            }
        }
        if (!found) {
            System.out.println("No active movies available!");
        }
    }

    static String getMovieName(String movieId) {
        for (String[] r : FileUtil.read(MOVIES)) {
            if (r[0].equals(movieId)) {
                return r[2];
            }
        }
        return "Unknown Movie";
    }

    static int screenIndex(List<String[]> all, String theatreId, String screenNo) {
        int wanted = FileUtil.toInt(screenNo, 0);
        int count = 0;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i)[1].equals(theatreId)) {
                count++;
                if (count == wanted) {
                    return i;
                }
            }
        }
        return -1;
    }

    static String[] getScreen(String theatreId, String screenNo) {
        List<String[]> all = FileUtil.read(SCREENS);
        int index = screenIndex(all, theatreId, screenNo);
        return index == -1 ? null : all.get(index);
    }

    static boolean isActiveScreen(String theatreId, String screenNo) {
        String[] screen = getScreen(theatreId, screenNo);
        return screen != null && screen[5].equals("ACTIVE");
    }

    static boolean checkScreenNo(String theatreId, String screenNo) {
        return getScreen(theatreId, screenNo) != null;
    }

    static void addScreen(String theatreId, String screenName, int rows, int columns) {
        int number = 1;
        for (String[] r : FileUtil.read(SCREENS)) {
            if (r[1].equals(theatreId)) {
                number++;
            }
        }
        String screenId = FileUtil.nextId(SCREENS, "SCR", 3);
        FileUtil.append(SCREENS, screenId, theatreId, screenName, String.valueOf(rows), String.valueOf(columns), "ACTIVE");
        System.out.println("\nScreen added successfully!");
        System.out.println("Screen No: " + number);
        System.out.println("Total seats: " + (rows * columns));
    }

    static void printScreen(String[] r, int number, boolean showRowsColumns) {
        int totalSeats = FileUtil.toInt(r[3], 0) * FileUtil.toInt(r[4], 0);
        System.out.println("\nScreen No: " + number);
        System.out.println("Screen Name: " + r[2]);
        if (showRowsColumns) {
            System.out.println("Rows: " + r[3]);
            System.out.println("Columns: " + r[4]);
        }
        System.out.println("Total Seats: " + totalSeats);
        System.out.println("Status: " + r[5]);
    }

    static void viewScreens(String theatreId) {
        boolean found = false;
        int number = 0;
        System.out.println("\n---------- SCREEN DETAILS ----------");
        for (String[] r : FileUtil.read(SCREENS)) {
            if (r[1].equals(theatreId)) {
                number++;
                found = true;
                printScreen(r, number, true);
            }
        }
        if (!found) {
            System.out.println("No screens found!");
        }
    }

    static void viewActiveScreens(String theatreId) {
        boolean found = false;
        int number = 0;
        System.out.println("\n---------- AVAILABLE SCREENS ----------");
        for (String[] r : FileUtil.read(SCREENS)) {
            if (r[1].equals(theatreId)) {
                number++;
                if (r[5].equals("ACTIVE")) {
                    found = true;
                    printScreen(r, number, false);
                }
            }
        }
        if (!found) {
            System.out.println("No active screens available!");
        }
    }

    static void inactiveScreens(String theatreId) {
        boolean found = false;
        int number = 0;
        System.out.println("\n---------- INACTIVE SCREENS ----------");
        for (String[] r : FileUtil.read(SCREENS)) {
            if (r[1].equals(theatreId)) {
                number++;
                if (r[5].equals("INACTIVE")) {
                    found = true;
                    printScreen(r, number, false);
                }
            }
        }
        if (!found) {
            System.out.println("No inactive screens found!");
        }
    }

    static int getScreenCapacity(String theatreId, String screenNo) {
        String[] screen = getScreen(theatreId, screenNo);
        if (screen == null || !screen[5].equals("ACTIVE")) {
            return -1;
        }
        return FileUtil.toInt(screen[3], 0) * FileUtil.toInt(screen[4], 0);
    }

    static boolean sameScreen(String[] show, String theatreId, String screenNo) {
        return show[1].equals(theatreId) && FileUtil.toInt(show[4], -1) == FileUtil.toInt(screenNo, -2);
    }

    static boolean hasBookings(String showId) {
        for (String[] b : FileUtil.read(BOOKINGS)) {
            if (b[2].equals(showId) && !BookingUtil.isCancelled(b)) {
                return true;
            }
        }
        return false;
    }

    static boolean hasUpcomingShows(String theatreId, String screenNo) {
        for (String[] s : FileUtil.read(SHOWS)) {
            if (sameScreen(s, theatreId, screenNo) && FileUtil.isFuture(s[3])) {
                return true;
            }
        }
        return false;
    }

    static boolean hasUpcomingBookings(String theatreId, String screenNo) {
        for (String[] s : FileUtil.read(SHOWS)) {
            if (sameScreen(s, theatreId, screenNo) && FileUtil.isFuture(s[3]) && hasBookings(s[0])) {
                return true;
            }
        }
        return false;
    }

    static void updateScreen(String theatreId, String screenNo, String screenName, int rows, int columns) {
        List<String[]> all = FileUtil.read(SCREENS);
        int index = screenIndex(all, theatreId, screenNo);
        if (index == -1 || !all.get(index)[5].equals("ACTIVE")) {
            System.out.println("\nActive screen not found!");
            return;
        }
        if (hasUpcomingBookings(theatreId, screenNo)) {
            System.out.println("\nCannot update: upcoming shows on this screen already have bookings!");
            return;
        }
        String[] screen = all.get(index);
        screen[2] = screenName;
        screen[3] = String.valueOf(rows);
        screen[4] = String.valueOf(columns);
        FileUtil.rewrite(SCREENS, all);

        List<String[]> shows = FileUtil.read(SHOWS);
        for (String[] s : shows) {
            if (sameScreen(s, theatreId, screenNo) && FileUtil.isFuture(s[3])) {
                s[5] = String.valueOf(rows * columns);
            }
        }
        FileUtil.rewrite(SHOWS, shows);
        System.out.println("\nScreen updated successfully!");
    }

    static void deactivateScreen(String theatreId, String screenNo) {
        List<String[]> all = FileUtil.read(SCREENS);
        int index = screenIndex(all, theatreId, screenNo);
        if (index == -1 || !all.get(index)[5].equals("ACTIVE")) {
            System.out.println("\nActive screen not found!");
            return;
        }
        if (hasUpcomingShows(theatreId, screenNo)) {
            System.out.println("\nCannot deactivate: this screen has upcoming shows. Move them to another screen first!");
            return;
        }
        all.get(index)[5] = "INACTIVE";
        FileUtil.rewrite(SCREENS, all);
        System.out.println("\nScreen deactivated successfully!");
    }

    static String generateShowId() {
        return FileUtil.nextId(SHOWS, "SH", 3);
    }

    static String[] findShow(String showId) {
        for (String[] s : FileUtil.read(SHOWS)) {
            if (s[0].equalsIgnoreCase(showId)) {
                return s;
            }
        }
        return null;
    }

    static boolean checkShowAvailability(String theatreId, String screenNo, LocalDateTime when, String excludeShowId) {
        for (String[] s : FileUtil.read(SHOWS)) {
            if (sameScreen(s, theatreId, screenNo) && !s[0].equalsIgnoreCase(excludeShowId)) {
                LocalDateTime other = FileUtil.parse(s[3]);
                if (other != null && Math.abs(Duration.between(other, when).toMinutes()) < SHOW_GAP_MINUTES) {
                    return false;
                }
            }
        }
        return true;
    }

    static int getShowPrice(String[] show) {
        int price = FileUtil.toInt(show[6], 0);
        return price > 0 ? price : DEFAULT_TICKET_PRICE;
    }

    static String priceText(String[] show) {
        String text = "Rs. " + getShowPrice(show);
        return FileUtil.toInt(show[6], 0) > 0 ? text : text + " (default, not set)";
    }

    static void addShow(String showId, String theatreId, String movieId, LocalDateTime when, String screenNo, int totalSeats, int price) {
        FileUtil.append(SHOWS, showId, theatreId, movieId, FileUtil.FMT.format(when), screenNo,
                String.valueOf(totalSeats), String.valueOf(price));
        System.out.println("\nShow scheduled successfully!");
        System.out.println("Show ID: " + showId);
        System.out.println("Total Seats: " + totalSeats);
        System.out.println("Ticket Price: Rs. " + price);
    }

    static void updatePrice(String theatreId, String showId, int price) {
        List<String[]> shows = FileUtil.read(SHOWS);
        for (String[] s : shows) {
            if (s[0].equalsIgnoreCase(showId) && s[1].equals(theatreId)) {
                s[6] = String.valueOf(price);
                FileUtil.rewrite(SHOWS, shows);
                System.out.println("\nTicket price updated to Rs. " + price + ".");
                System.out.println("Existing bookings keep the price they were booked at.");
                return;
            }
        }
        System.out.println("\nShow not found!");
    }

    static void viewShows(String theatreId) {
        boolean found = false;
        System.out.println("\n---------- SHOW DETAILS ----------");
        for (String[] s : FileUtil.read(SHOWS)) {
            if (s[1].equals(theatreId)) {
                found = true;
                System.out.println("\nShow ID: " + s[0]);
                System.out.println("Movie: " + s[2] + " - " + getMovieName(s[2]));
                System.out.println("Show Date & Time: " + FileUtil.format(s[3]));
                System.out.println("Screen No: " + s[4]);
                System.out.println("Total Seats: " + s[5]);
                System.out.println("Ticket Price: " + priceText(s));
                System.out.println("Status: " + (FileUtil.isFuture(s[3]) ? "UPCOMING" : "STARTED / PAST"));
            }
        }
        if (!found) {
            System.out.println("No shows found!");
        }
    }

    static void updateShow(String theatreId, String showId, LocalDateTime when, String screenNo, int totalSeats) {
        List<String[]> shows = FileUtil.read(SHOWS);
        String[] target = null;
        for (String[] s : shows) {
            if (s[0].equalsIgnoreCase(showId) && s[1].equals(theatreId)) {
                target = s;
                break;
            }
        }
        if (target == null) {
            System.out.println("\nShow not found!");
            return;
        }
        target[3] = FileUtil.FMT.format(when);
        target[4] = screenNo;
        target[5] = String.valueOf(totalSeats);
        FileUtil.rewrite(SHOWS, shows);
        System.out.println("\nShow updated successfully!");
    }

    static boolean checkShowBelongsToTheatre(String theatreId, String showId) {
        for (String[] s : FileUtil.read(SHOWS)) {
            if (s[0].equalsIgnoreCase(showId) && s[1].equals(theatreId)) {
                return true;
            }
        }
        return false;
    }

    static void displayBooking(String[] data) {
        System.out.println("\n--------------------------------");
        System.out.println("Booking ID: " + data[0]);
        if (data[1].isEmpty()) {
            System.out.println("Customer: Walk-in Customer");
        } else {
            System.out.println("Customer Mobile: " + data[1]);
        }
        System.out.println("Show ID: " + data[2]);
        System.out.println("Movie: " + data[3]);
        System.out.println("Theatre: " + data[4]);
        System.out.println("Show Date & Time: " + FileUtil.format(data[5]));
        System.out.println("Seat Number: " + data[6]);
        System.out.println("Booking Source: " + data[7]);
        System.out.println("Booked By: " + data[8]);
        System.out.println("Price: " + (data[9].isEmpty() ? "-" : "Rs. " + data[9]));
        if (FileUtil.toInt(data[10], 0) > 0) {
            System.out.println("Booking Fee: Rs. " + data[10]);
        }
        System.out.println("Status: " + (data[11].isEmpty() ? "BOOKED" : data[11]));
    }

    static void viewAllBookings(String theatreId) {
        List<String> showIds = new ArrayList<>();
        for (String[] s : FileUtil.read(SHOWS)) {
            if (s[1].equals(theatreId)) {
                showIds.add(s[0]);
            }
        }
        boolean found = false;
        System.out.println("\n---------- ALL BOOKING DETAILS ----------");
        for (String[] b : FileUtil.read(BOOKINGS)) {
            if (showIds.contains(b[2])) {
                found = true;
                displayBooking(b);
            }
        }
        if (!found) {
            System.out.println("No bookings found for this theatre!");
        }
    }

    static void viewBookingsByShow(String theatreId, String showId) {
        if (!checkShowBelongsToTheatre(theatreId, showId)) {
            System.out.println("Invalid Show ID!");
            return;
        }
        boolean found = false;
        System.out.println("\n---------- BOOKINGS FOR SHOW " + showId.toUpperCase() + " ----------");
        for (String[] b : FileUtil.read(BOOKINGS)) {
            if (b[2].equalsIgnoreCase(showId)) {
                found = true;
                displayBooking(b);
            }
        }
        if (!found) {
            System.out.println("No bookings found for this show!");
        }
    }

    static void pastMovies(String theatreId) {
        boolean found = false;
        List<String> movieIds = new ArrayList<>();
        System.out.println("\n---------- PAST MOVIES ----------");
        for (String[] s : FileUtil.read(SHOWS)) {
            if (s[1].equals(theatreId)) {
                LocalDateTime t = FileUtil.parse(s[3]);
                if (t != null && t.isBefore(LocalDateTime.now()) && !movieIds.contains(s[2])) {
                    movieIds.add(s[2]);
                    found = true;
                    System.out.println("\nMovie ID: " + s[2]);
                    System.out.println("Movie Name: " + getMovieName(s[2]));
                }
            }
        }
        if (!found) {
            System.out.println("No past movies found!");
        }
    }

    static void pastShows(String theatreId) {
        boolean found = false;
        System.out.println("\n---------- PAST SHOWS ----------");
        for (String[] s : FileUtil.read(SHOWS)) {
            if (s[1].equals(theatreId)) {
                LocalDateTime t = FileUtil.parse(s[3]);
                if (t != null && t.isBefore(LocalDateTime.now())) {
                    found = true;
                    System.out.println("\nShow ID: " + s[0]);
                    System.out.println("Movie: " + getMovieName(s[2]));
                    System.out.println("Show Date & Time: " + FileUtil.format(s[3]));
                    System.out.println("Screen No: " + s[4]);
                    System.out.println("Total Seats: " + s[5]);
                }
            }
        }
        if (!found) {
            System.out.println("No past shows found!");
        }
    }

    static String generateStaffId() {
        return FileUtil.nextId(STAFF, "STF", 3);
    }

    static boolean checkStaffUsername(String username) {
        for (String[] r : FileUtil.read(STAFF)) {
            if (r[2].equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    static void addStaff(String staffId, String theatreId, String username, String password) {
        FileUtil.append(STAFF, staffId, theatreId, username, password, "ACTIVE");
        System.out.println("\nStaff registered successfully!");
        System.out.println("Staff ID: " + staffId);
    }

    static void viewStaff(String theatreId) {
        boolean found = false;
        System.out.println("\n---------- COUNTER STAFF ----------");
        for (String[] r : FileUtil.read(STAFF)) {
            if (r[1].equals(theatreId)) {
                found = true;
                System.out.println("\nStaff ID: " + r[0]);
                System.out.println("Username: " + r[2]);
                System.out.println("Status: " + r[4]);
            }
        }
        if (!found) {
            System.out.println("No staff registered!");
        }
    }

    static void deactivateStaff(String theatreId, String staffId) {
        List<String[]> staff = FileUtil.read(STAFF);
        boolean updated = false;
        for (String[] r : staff) {
            if (r[0].equalsIgnoreCase(staffId) && r[1].equals(theatreId) && r[4].equals("ACTIVE")) {
                r[4] = "INACTIVE";
                updated = true;
                break;
            }
        }
        if (updated) {
            FileUtil.rewrite(STAFF, staff);
            System.out.println("\nStaff deactivated successfully!");
        } else {
            System.out.println("\nActive staff member not found!");
        }
    }

    static String[] findTheatreByNumber(String number) {
        for (String[] r : FileUtil.read(THEATRES)) {
            if (r[1].equals(number)) {
                return r;
            }
        }
        return null;
    }

    static String[] findStaff(String username) {
        for (String[] r : FileUtil.read(STAFF)) {
            if (r[2].equalsIgnoreCase(username)) {
                return r;
            }
        }
        return null;
    }

    static boolean canAppeal(String[] theatre) {
        LocalDateTime rejectedOn = FileUtil.parse(theatre[5]);
        if (rejectedOn == null) {
            return true;
        }
        return !LocalDateTime.now().isBefore(rejectedOn.plusDays(APPEAL_DAYS));
    }

    static String appealDateText(String[] theatre) {
        LocalDateTime rejectedOn = FileUtil.parse(theatre[5]);
        if (rejectedOn == null) {
            return "now";
        }
        return FileUtil.FMT.format(rejectedOn.plusDays(APPEAL_DAYS));
    }

    static void approveTheatre(String theatreId) {
        List<String[]> all = FileUtil.read(THEATRES);
        for (String[] r : all) {
            if (r[0].equalsIgnoreCase(theatreId)) {
                if (r[4].equals("APPROVED")) {
                    System.out.println("\nTheatre is already approved!");
                    return;
                }
                boolean override = r[4].equals("REJECTED") && !canAppeal(r);
                r[4] = "APPROVED";
                r[5] = "";
                r[6] = "";
                FileUtil.rewrite(THEATRES, all);
                System.out.println("\nTheatre " + r[0] + " (" + r[3] + ") approved successfully!");
                if (override) {
                    System.out.println("Approved immediately, overriding the " + APPEAL_DAYS + "-day waiting period.");
                }
                return;
            }
        }
        System.out.println("\nTheatre ID not found!");
    }

    static void rejectTheatre(String theatreId) {
        List<String[]> all = FileUtil.read(THEATRES);
        for (String[] r : all) {
            if (r[0].equalsIgnoreCase(theatreId)) {
                if (!r[4].equals("PENDING")) {
                    System.out.println("\nOnly pending requests can be rejected! Current status: " + r[4]);
                    return;
                }
                r[4] = "REJECTED";
                r[5] = FileUtil.FMT.format(LocalDateTime.now());
                r[6] = "";
                FileUtil.rewrite(THEATRES, all);
                System.out.println("\nTheatre " + r[0] + " (" + r[3] + ") rejected.");
                System.out.println("The theatre can appeal after " + APPEAL_DAYS + " days (" + appealDateText(r) + ").");
                return;
            }
        }
        System.out.println("\nTheatre ID not found!");
    }

    static boolean appealTheatre(String number) {
        List<String[]> all = FileUtil.read(THEATRES);
        for (String[] r : all) {
            if (r[1].equals(number)) {
                if (!r[4].equals("REJECTED")) {
                    System.out.println("\nOnly rejected registrations can be appealed!");
                    return false;
                }
                if (!canAppeal(r)) {
                    System.out.println("\nYou can appeal only after " + appealDateText(r) + ".");
                    return false;
                }
                r[4] = "PENDING";
                r[6] = "YES";
                FileUtil.rewrite(THEATRES, all);
                System.out.println("\nAppeal submitted successfully! Please wait for admin review.");
                return true;
            }
        }
        return false;
    }

    static int getCancelHours(String theatreId) {
        for (String[] r : FileUtil.read(THEATRES)) {
            if (r[0].equals(theatreId)) {
                return r[7].isEmpty() ? DEFAULT_CANCEL_HOURS : Math.max(0, FileUtil.toInt(r[7], DEFAULT_CANCEL_HOURS));
            }
        }
        return DEFAULT_CANCEL_HOURS;
    }

    static void setCancelHours(String theatreId, int hours) {
        List<String[]> all = FileUtil.read(THEATRES);
        for (String[] r : all) {
            if (r[0].equals(theatreId)) {
                r[7] = String.valueOf(hours);
                FileUtil.rewrite(THEATRES, all);
                System.out.println("\nCancellation policy updated: " + cancelPolicyText(hours));
                return;
            }
        }
        System.out.println("\nTheatre not found!");
    }

    static String cancelPolicyText(int hours) {
        if (hours <= 0) {
            return "No cancellation";
        }
        return "Cancel up to " + hours + (hours == 1 ? " hour" : " hours")
                + " before the show (ticket price refunded, booking fee is not)";
    }
}

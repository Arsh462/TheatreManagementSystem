package miniproject;

import java.time.LocalDateTime;
import java.util.*;

public class BookingUtil {

    static final int MAX_TICKETS = 10;
    static final int BOOKING_FEE = 35;

    static boolean isBookable(String[] show) {
        return FileUtil.isFuture(show[3])
                && TheatreDataHandling.isApproved(show[1])
                && TheatreDataHandling.isActiveScreen(show[1], show[4]);
    }

    static int bookingFee(String source) {
        return source.equals("ONLINE") ? BOOKING_FEE : 0;
    }

    static boolean isCancelled(String[] b) {
        return b[11].equals("CANCELLED");
    }

    static int bookedCount(String showId) {
        return bookedSeats(showId).size();
    }

    static List<String> bookedSeats(String showId) {
        List<String> booked = new ArrayList<>();
        for (String[] b : FileUtil.read("bookings.csv")) {
            String seat = b[6].toUpperCase();
            if (b[2].equals(showId) && !isCancelled(b) && !booked.contains(seat)) {
                booked.add(seat);
            }
        }
        return booked;
    }

    static List<String> drawSeats(String showId) {
        String[] show = TheatreDataHandling.findShow(showId);
        if (show == null) {
            System.out.println("Show not found!");
            return null;
        }
        String[] screen = TheatreDataHandling.getScreen(show[1], show[4]);
        if (screen == null || !screen[5].equals("ACTIVE")) {
            System.out.println("Screen details not found!");
            return null;
        }
        int rows = FileUtil.toInt(screen[3], 0);
        int columns = FileUtil.toInt(screen[4], 0);
        if (rows <= 0 || columns <= 0 || rows > 26) {
            System.out.println("Screen details not found!");
            return null;
        }

        List<String> booked = bookedSeats(showId);
        System.out.println("\n---------- SEAT SELECTION ----------");
        System.out.println("             SCREEN");
        System.out.println("--------------------------------");
        List<String> available = new ArrayList<>();
        for (int i = 0; i < rows; i++) {
            for (int j = 1; j <= columns; j++) {
                String seat = (char) ('A' + i) + String.valueOf(j);
                if (booked.contains(seat)) {
                    System.out.print(String.format("[%-3s] ", "X"));
                } else {
                    System.out.print(String.format("[%-3s] ", seat));
                    available.add(seat);
                }
            }
            System.out.println();
        }
        System.out.println("--------------------------------");
        System.out.println("X - Booked");
        return available;
    }

    static List<String> parseSeats(String input, List<String> available) {
        List<String> seats = new ArrayList<>();
        for (String token : input.toUpperCase().split("[\\s,]+")) {
            if (token.isEmpty()) {
                continue;
            }
            if (!available.contains(token)) {
                System.out.println("Seat " + token + " is invalid or already booked!");
                return null;
            }
            if (!seats.contains(token)) {
                seats.add(token);
            }
        }
        if (seats.isEmpty()) {
            System.out.println("Please enter at least one seat number!");
            return null;
        }
        if (seats.size() > MAX_TICKETS) {
            System.out.println("You can book a maximum of " + MAX_TICKETS + " tickets at a time!");
            return null;
        }
        return seats;
    }

    static String[] book(String showId, String seatNumber, String customerNumber, String source, String bookedBy, int price) {
        String[] show = TheatreDataHandling.findShow(showId);
        if (show == null || bookedSeats(showId).contains(seatNumber.toUpperCase())) {
            return null;
        }
        String bookingId = FileUtil.nextId("bookings.csv", "BK", 3);
        String[] row = {bookingId, customerNumber, showId, TheatreDataHandling.getMovieName(show[2]),
                TheatreDataHandling.getTheatreName(show[1]), FileUtil.format(show[3]), seatNumber, source, bookedBy,
                String.valueOf(price), String.valueOf(bookingFee(source)), "BOOKED",
                String.valueOf(TheatreDataHandling.getCancelHours(show[1]))};
        FileUtil.append("bookings.csv", row);
        return row;
    }

    static void bookSeats(String showId, String customerNumber, String source, String bookedBy) {
        String[] show = TheatreDataHandling.findShow(showId);
        if (show == null) {
            System.out.println("Show not found!");
            return;
        }
        int price = TheatreDataHandling.getShowPrice(show);
        int fee = bookingFee(source);
        String movieName = TheatreDataHandling.getMovieName(show[2]);
        String theatreName = TheatreDataHandling.getTheatreName(show[1]);
        String showTime = FileUtil.format(show[3]);
        String policy = TheatreDataHandling.cancelPolicyText(TheatreDataHandling.getCancelHours(show[1]));
        String payWord = source.equals("COUNTER") ? "collect" : "pay";

        List<String> available = drawSeats(showId);
        if (available == null) {
            return;
        }
        if (available.isEmpty()) {
            System.out.println("Sorry! All seats are booked.");
            return;
        }

        while (true) {
            System.out.println("\nTicket Price: Rs. " + price + " per seat");
            if (fee > 0) {
                System.out.println("Booking fee: Rs. " + fee + " per ticket");
            }
            String input = Input.line("Enter seats separated by spaces, e.g. A1 A2 (max " + MAX_TICKETS + ", type BACK to go back): ");
            if (input.equalsIgnoreCase("BACK")) {
                return;
            }
            List<String> seats = parseSeats(input, available);
            if (seats == null) {
                continue;
            }

            int count = seats.size();
            int total = (price + fee) * count;
            System.out.println("\n---------- BOOKING SUMMARY ----------");
            System.out.println("Movie: " + movieName);
            System.out.println("Theatre: " + theatreName);
            System.out.println("Show Time: " + showTime);
            System.out.println("Seats: " + String.join(", ", seats));
            System.out.println("Tickets: " + count);
            System.out.println("Ticket price: Rs. " + price + " x " + count + " = Rs. " + (price * count));
            if (fee > 0) {
                System.out.println("Booking fee: Rs. " + fee + " x " + count + " = Rs. " + (fee * count));
            }
            System.out.println("Total Amount: Rs. " + total);
            System.out.println("Cancellation: " + policy);

            if (!Input.confirm("\nConfirm booking and " + payWord + " Rs. " + total + "? (yes/no): ")) {
                System.out.println("Booking cancelled.");
                return;
            }

            List<String> booked = bookedSeats(showId);
            String taken = null;
            for (String seat : seats) {
                if (booked.contains(seat)) {
                    taken = seat;
                    break;
                }
            }
            if (taken != null) {
                System.out.println("Sorry! Seat " + taken + " has just been booked by someone else. Please choose again.");
                available = drawSeats(showId);
                if (available == null || available.isEmpty()) {
                    return;
                }
                continue;
            }

            List<String[]> rows = new ArrayList<>();
            for (String seat : seats) {
                rows.add(book(showId, seat, customerNumber, source, bookedBy, price));
            }
            printReceipt(rows, total, policy);
            return;
        }
    }

    static void printReceipt(List<String[]> rows, int total, String policy) {
        String[] first = rows.get(0);
        int priceSum = 0;
        int feeSum = 0;
        System.out.println("\n---------- BOOKING SUCCESSFUL ----------");
        System.out.println("Movie: " + first[3]);
        System.out.println("Theatre: " + first[4]);
        System.out.println("Show Time: " + first[5]);
        System.out.println();
        for (String[] row : rows) {
            System.out.println("Booking ID: " + row[0] + "   Seat: " + row[6] + "   Price: Rs. " + row[9]);
            priceSum += FileUtil.toInt(row[9], 0);
            feeSum += FileUtil.toInt(row[10], 0);
        }
        System.out.println("\nTickets: " + rows.size());
        System.out.println("Ticket price: Rs. " + priceSum);
        if (feeSum > 0) {
            System.out.println("Booking fee: Rs. " + feeSum);
        }
        System.out.println("Total Paid: Rs. " + total);
        System.out.println("Cancellation: " + policy);
    }

    static int cancelHours(String[] b) {
        if (!b[12].isEmpty()) {
            return FileUtil.toInt(b[12], 0);
        }
        String[] show = TheatreDataHandling.findShow(b[2]);
        return show == null ? 0 : TheatreDataHandling.getCancelHours(show[1]);
    }

    static LocalDateTime cancelDeadline(String[] b) {
        LocalDateTime showTime = FileUtil.parse(b[5]);
        int hours = cancelHours(b);
        if (showTime == null || hours <= 0) {
            return null;
        }
        return showTime.minusHours(hours);
    }

    static boolean canCancel(String[] b) {
        LocalDateTime deadline = cancelDeadline(b);
        return !isCancelled(b) && b[7].equals("ONLINE") && deadline != null && !LocalDateTime.now().isAfter(deadline);
    }

    static String cancelStatus(String[] b) {
        if (cancelHours(b) <= 0) {
            return "No cancellation (theatre policy)";
        }
        LocalDateTime deadline = cancelDeadline(b);
        if (deadline == null || LocalDateTime.now().isAfter(deadline)) {
            return "Cancellation window closed";
        }
        return "Can cancel until " + FileUtil.FMT.format(deadline);
    }

    static int refundAmount(String[] b) {
        int price = FileUtil.toInt(b[9], 0);
        if (price <= 0) {
            String[] show = TheatreDataHandling.findShow(b[2]);
            price = show == null ? 0 : TheatreDataHandling.getShowPrice(show);
        }
        return price;
    }
}

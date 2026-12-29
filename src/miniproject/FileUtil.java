package miniproject;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class FileUtil {

    static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    static final String[][] FILES = {
        {"user_data.csv", "Number,Password,Name", "3"},
        {"theatre_data.csv", "theatreId,mobileNumber,password,theatreName,status,rejectedOn,appeal,cancelHours", "5"},
        {"movies.csv", "movieId,theatreId,movieName,language,status", "5"},
        {"screens.csv", "screenId,theatreId,screenName,rows,columns,status", "6"},
        {"shows.csv", "showId,theatreId,movieId,showDateTime,screenNo,totalSeats,ticketPrice", "6"},
        {"bookings.csv", "bookingId,userNumber,showId,movieName,theatreName,showDateTime,seatNumber,bookingSource,bookedBy,price,fee,status,cancelHours", "9"},
        {"counter_staff.csv", "staffId,theatreId,username,password,status", "5"},
        {"admin_data.csv", "adminId,username,password", "3"}
    };

    static {
        init();
    }

    static String header(String file) {
        for (String[] f : FILES) {
            if (f[0].equals(file)) {
                return f[1];
            }
        }
        throw new IllegalArgumentException("Unknown file: " + file);
    }

    static int required(String file) {
        for (String[] f : FILES) {
            if (f[0].equals(file)) {
                return Integer.parseInt(f[2]);
            }
        }
        throw new IllegalArgumentException("Unknown file: " + file);
    }

    static void init() {
        for (String[] spec : FILES) {
            File f = new File(spec[0]);
            if (!f.exists() || f.length() == 0) {
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {
                    bw.write(spec[1]);
                    bw.newLine();
                    if (spec[0].equals("admin_data.csv")) {
                        bw.write("ADM001,admin,admin123");
                        bw.newLine();
                    }
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            } else {
                migrate(spec[0], spec[1]);
            }
        }
    }

    static void migrate(String file, String header) {
        String first;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            first = br.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        if (first == null) {
            return;
        }
        first = first.trim();
        String firstColumn = header.split(",")[0].toLowerCase() + ",";
        if (!first.equals(header) && first.toLowerCase().startsWith(firstColumn)) {
            rewrite(file, read(file));
        }
    }

    static List<String[]> read(String file) {
        List<String[]> rows = new ArrayList<>();
        int width = header(file).split(",").length;
        int required = required(file);
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] data = line.split(",", -1);
                for (int i = 0; i < data.length; i++) {
                    data[i] = data[i].trim();
                }
                if (data.length < required) {
                    continue;
                }
                if (data.length < width) {
                    String[] padded = new String[width];
                    Arrays.fill(padded, "");
                    System.arraycopy(data, 0, padded, 0, data.length);
                    data = padded;
                }
                rows.add(data);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return rows;
    }

    static void append(String file, String... fields) {
        File f = new File(file);
        try {
            boolean needNewline = false;
            if (f.exists() && f.length() > 0) {
                try (RandomAccessFile raf = new RandomAccessFile(f, "r")) {
                    raf.seek(f.length() - 1);
                    needNewline = raf.read() != '\n';
                }
            }
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, true))) {
                if (needNewline) {
                    bw.newLine();
                }
                bw.write(String.join(",", fields));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static void rewrite(String file, List<String[]> rows) {
        File temp = new File(file + ".tmp");
        try {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(temp))) {
                bw.write(header(file));
                bw.newLine();
                for (String[] row : rows) {
                    bw.write(String.join(",", row));
                    bw.newLine();
                }
            }
            Files.move(temp.toPath(), Paths.get(file), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static String nextId(String file, String prefix, int width) {
        int max = 0;
        for (String[] row : read(file)) {
            if (row[0].startsWith(prefix)) {
                try {
                    max = Math.max(max, Integer.parseInt(row[0].substring(prefix.length())));
                } catch (NumberFormatException e) {
                    continue;
                }
            }
        }
        return prefix + String.format("%0" + width + "d", max + 1);
    }

    static int toInt(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    static LocalDateTime parse(String value) {
        try {
            return LocalDateTime.parse(value.trim().replace(' ', 'T'));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    static boolean isFuture(String value) {
        LocalDateTime t = parse(value);
        return t != null && t.isAfter(LocalDateTime.now());
    }

    static String format(String value) {
        LocalDateTime t = parse(value);
        return t == null ? value : FMT.format(t);
    }
}

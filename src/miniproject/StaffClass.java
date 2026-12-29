package miniproject;

public class StaffClass {

    static void login() {
        System.out.println("\n---------- COUNTER STAFF LOGIN ----------");
        for (int attempt = 1; attempt <= 3; attempt++) {
            String username = Input.line("Enter username: ");
            String password = Input.line("Enter password: ");
            String[] staff = TheatreDataHandling.findStaff(username);
            if (staff == null || !staff[3].equals(password)) {
                System.out.println("Invalid username or password! Attempts left: " + (3 - attempt));
                continue;
            }
            if (!staff[4].equals("ACTIVE")) {
                System.out.println("Your account is deactivated. Please contact your theatre.");
                return;
            }
            if (!TheatreDataHandling.isApproved(staff[1])) {
                System.out.println("Your theatre is not approved yet. Please contact your theatre.");
                return;
            }
            System.out.println("\nLogin successful!");
            StaffMenu.staffMenu(staff);
            return;
        }
        System.out.println("Too many wrong attempts!");
    }
}

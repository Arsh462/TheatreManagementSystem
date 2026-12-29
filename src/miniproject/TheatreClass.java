package miniproject;

public class TheatreClass {

    static String askNumber() {
        String number = Input.line("\nEnter mobile number: ");
        while (!number.matches("[0-9]{10}")) {
            System.out.println("Invalid mobile number!");
            number = Input.line("Enter mobile number: ");
        }
        return number;
    }

    static void mainMenu() {
        int choice;
        do {
            System.out.println("\n---------- THEATRE PORTAL ----------");
            System.out.println("1. Login");
            System.out.println("2. Sign Up");
            System.out.println("3. Exit");
            choice = Input.number("Enter your choice: ");
            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    signup();
                    break;
                case 3:
                    System.out.println("Thank you!");
                    break;
                default:
                    System.out.println("Enter a valid choice!");
            }
        } while (choice != 3);
    }

    static void login() {
        String number = askNumber();
        if (!TheatreDataHandling.checkUser(number)) {
            System.out.println("Theatre not registered!");
            signup();
            return;
        }
        for (int attempt = 1; attempt <= 3; attempt++) {
            String password = Input.line("Enter password: ");
            if (TheatreDataHandling.checkPassword(number, password)) {
                System.out.println("\nLogin successful!");
                String status = TheatreDataHandling.getTheatreStatus(number);
                if (status.equals("PENDING")) {
                    TheatreMenu.pendingMenu(number);
                } else if (status.equals("APPROVED")) {
                    TheatreMenu.theatreMenu(TheatreDataHandling.getTheatreId(number));
                } else if (status.equals("REJECTED")) {
                    System.out.println("\nYour registration request has been rejected.");
                    TheatreMenu.rejectedMenu(number);
                } else {
                    System.out.println("\nUnknown registration status. Please contact the administrator.");
                }
                return;
            }
            System.out.println("Incorrect password! Attempts left: " + (3 - attempt));
        }
        System.out.println("Too many wrong attempts!");
    }

    static void signup() {
        String number = askNumber();
        if (TheatreDataHandling.checkUser(number)) {
            System.out.println("Theatre already registered!");
            System.out.println("Login to continue");
            login();
            return;
        }
        String theatreName = Input.text("Enter theatre name: ");
        String password;
        String confirm;
        while (true) {
            password = Input.text("Create password: ");
            confirm = Input.text("Confirm password: ");
            if (password.equals(confirm)) {
                break;
            }
            System.out.println("Passwords do not match!");
        }
        String theatreId = TheatreDataHandling.generateTheatreId();
        TheatreDataHandling.addTheatre(theatreId, number, password, theatreName);
        System.out.println("Please login after admin approval.");
    }

    public static void main(String[] args) {
        MainPage.run(TheatreClass::mainMenu);
    }
}

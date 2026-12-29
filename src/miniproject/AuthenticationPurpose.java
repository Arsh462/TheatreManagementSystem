package miniproject;

public class AuthenticationPurpose {

    static String askNumber() {
        String number = Input.line("Enter your number: ");
        while (!number.matches("[0-9]{10}")) {
            System.out.println("Enter a Valid Number!");
            number = Input.line("Enter your number: ");
        }
        return number;
    }

    static void login() {
        System.out.println("----------------------Welcome to Login Page----------------------");
        String number = askNumber();
        if (!DataHandling.checkUser(number)) {
            System.out.println("User doesn't exist! Signup!");
            signup();
            return;
        }
        for (int attempt = 1; attempt <= 3; attempt++) {
            String password = Input.line("Enter your password: ");
            if (DataHandling.checkPassword(number, password)) {
                System.out.println("User Verified!");
                UserMenu.mainMenu(number);
                return;
            }
            System.out.println("Incorrect password! Attempts left: " + (3 - attempt));
        }
        System.out.println("Too many wrong attempts!");
    }

    static void signup() {
        System.out.println("----------------------Welcome to Sign Up Page----------------------");
        String number = askNumber();
        if (DataHandling.checkUser(number)) {
            System.out.println("User exists please login!");
            login();
            return;
        }
        String name = Input.text("Enter your name: ");
        String password;
        String confirm;
        while (true) {
            password = Input.text("Enter your password: ");
            confirm = Input.text("Confirm your password: ");
            if (password.equals(confirm)) {
                break;
            }
            System.out.println("Password Mismatch!");
        }
        DataHandling.addUser(number, password, name);
        System.out.println("Successfully Signed Up!");
        System.out.println("Please login to continue!");
        login();
    }
}

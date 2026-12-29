package miniproject;

import java.io.UncheckedIOException;
import java.util.NoSuchElementException;

public class MainPage {

    static void run(Runnable task) {
        try {
            task.run();
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Exiting.");
        } catch (UncheckedIOException e) {
            System.out.println("\nFile error: " + e.getMessage());
        }
    }

    static void home() {
        int choice;
        do {
            System.out.println("\n========== MOVIE BOOKING ==========");
            System.out.println("1. User");
            System.out.println("2. Theatre");
            System.out.println("3. Counter Staff");
            System.out.println("4. Admin");
            System.out.println("5. Exit");
            choice = Input.number("Enter your choice: ");
            switch (choice) {
                case 1:
                    UserClass.mainMenu();
                    break;
                case 2:
                    TheatreClass.mainMenu();
                    break;
                case 3:
                    StaffClass.login();
                    break;
                case 4:
                    AdminClass.login();
                    break;
                case 5:
                    System.out.println("Thank you!");
                    break;
                default:
                    System.out.println("Enter a valid choice!");
            }
        } while (choice != 5);
    }

    public static void main(String[] args) {
        run(MainPage::home);
    }
}

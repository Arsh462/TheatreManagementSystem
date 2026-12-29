package miniproject;

public class UserClass {

    static void mainMenu() {
        int value;
        do {
            System.out.println("\n----------------------Welcome to Movie Booking----------------------");
            System.out.println("Press 1 for Login");
            System.out.println("Press 2 for Sign-Up");
            System.out.println("Press 3 to Exit");
            value = Input.number("Enter your choice: ");
            switch (value) {
                case 1:
                    AuthenticationPurpose.login();
                    break;
                case 2:
                    AuthenticationPurpose.signup();
                    break;
                case 3:
                    System.out.println("Thanks for visiting");
                    break;
                default:
                    System.out.println("Enter a valid number!!");
            }
        } while (value != 3);
    }

    public static void main(String[] args) {
        MainPage.run(UserClass::mainMenu);
    }
}

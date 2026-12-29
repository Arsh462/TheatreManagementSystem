package miniproject;

public class AdminClass {

    static void login() {
        System.out.println("\n---------- ADMIN LOGIN ----------");
        for (int attempt = 1; attempt <= 3; attempt++) {
            String username = Input.line("Enter username: ");
            String password = Input.line("Enter password: ");
            for (String[] admin : FileUtil.read("admin_data.csv")) {
                if (admin[1].equals(username) && admin[2].equals(password)) {
                    System.out.println("\nLogin successful!");
                    AdminMenu.adminMenu(username);
                    return;
                }
            }
            System.out.println("Invalid username or password! Attempts left: " + (3 - attempt));
        }
        System.out.println("Too many wrong attempts!");
    }
}

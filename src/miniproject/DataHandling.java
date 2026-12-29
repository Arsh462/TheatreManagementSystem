package miniproject;

public class DataHandling {

    static boolean checkUser(String number) {
        for (String[] r : FileUtil.read("user_data.csv")) {
            if (r[0].equals(number)) {
                return true;
            }
        }
        return false;
    }

    static boolean checkPassword(String number, String password) {
        for (String[] r : FileUtil.read("user_data.csv")) {
            if (r[0].equals(number) && r[1].equals(password)) {
                return true;
            }
        }
        return false;
    }

    static String getUserName(String number) {
        for (String[] r : FileUtil.read("user_data.csv")) {
            if (r[0].equals(number)) {
                return r[2];
            }
        }
        return "";
    }

    static void addUser(String number, String password, String name) {
        FileUtil.append("user_data.csv", number, password, name);
    }
}

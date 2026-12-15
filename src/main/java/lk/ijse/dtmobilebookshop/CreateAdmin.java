
package lk.ijse.dtmobilebookshop;

import lk.ijse.dtmobilebookshop.dao.UserDAO;
import lk.ijse.dtmobilebookshop.model.User;

public class CreateAdmin {

    public static void main(String[] args) {

        try {

            UserDAO userDAO = new UserDAO();

            User admin = new User();

            admin.setUsername("admin");
            admin.setRole("Admin");
            admin.setEmail("admin@dtbookshop.com");

            boolean saved = userDAO.saveUser(
                    admin,
                    "admin123"
            );

            if (saved) {
                System.out.println("Admin account created!");
            } else {
                System.out.println("Admin account not created.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

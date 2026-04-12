package session;

import java.util.Map;
import config.config;
import main.signin;

public class UserSession {

    private static int currentUserId = -1;
    private static String currentUserType = "";
    private static config dbConfig = new config();

    // ===============================
    // BASIC SESSION INFO
    // ===============================

    public static int getCurrentUserId() {
        return currentUserId;
    }

    public static String getCurrentUserType() {
        return currentUserType;
    }

    public static void setCurrentUser(int userId, String userType) {
        currentUserId = userId;
        currentUserType = userType;
        System.out.println("UserSession: User ID " + userId + " logged in as " + userType);
    }

    public static boolean isLoggedIn() {
        return currentUserId != -1;
    }

    public static void logout() {
        currentUserId = -1;
        currentUserType = "";
        System.out.println("UserSession: User logged out.");
    }

    // ===============================
    // LOGIN REQUIRE CHECK (OPTIONAL)
    // ===============================

    public static boolean requireLogin(javax.swing.JFrame frame) {
        if (!isLoggedIn()) {
            javax.swing.JOptionPane.showMessageDialog(frame,
                    "You need to login first!");

            new signin().setVisible(true); // make sure your form name is correct
            frame.dispose();
            return false;
        }
        return true;
    }

    // ===============================
    // FETCH USER DATA
    // ===============================

    public static Map<String, Object> getUserData() {

        if (!isLoggedIn()) {
            System.out.println("UserSession: No user logged in");
            return null;
        }

        String query = "SELECT * FROM tbl_users WHERE u_id = ?";
        java.util.List<Map<String, Object>> results =
                dbConfig.fetchRecords(query, currentUserId);

        if (!results.isEmpty()) {
            return results.get(0);
        }

        return null;
    }

    // ===============================
    // UPDATE USER DATA
    // ===============================

    public static void updateUserData(Map<String, Object> updates) {

        if (!isLoggedIn()) {
            System.out.println("Cannot update - no user logged in");
            return;
        }

        try {
            StringBuilder query = new StringBuilder("UPDATE tbl_users SET ");
            int paramCount = 0;

            for (Map.Entry<String, Object> entry : updates.entrySet()) {
                if (!entry.getKey().equals("u_id")) {
                    if (paramCount > 0) query.append(", ");
                    query.append(entry.getKey()).append(" = ?");
                    paramCount++;
                }
            }

            query.append(" WHERE u_id = ?");

            Object[] values = new Object[paramCount + 1];
            int i = 0;

            for (Map.Entry<String, Object> entry : updates.entrySet()) {
                if (!entry.getKey().equals("u_id")) {
                    values[i++] = entry.getValue();
                }
            }

            values[i] = currentUserId;

            dbConfig.updateRecord(query.toString(), values);

            System.out.println("UserSession: User data updated.");

        } catch (Exception e) {
            System.out.println("UserSession Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static int getU_id() {
    return currentUserId;
}
    
}

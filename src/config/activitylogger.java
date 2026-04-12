package config;

public class activitylogger {

    public static void log(int userId, String uType, String action, String description) {
        try {
            config db = new config();

            db.addRecord(
                "INSERT INTO tbl_history (u_id, utype, action, description, date_time) VALUES (?,?,?,?,datetime('now'))",
                userId,        // ✅ MUST be child ID when logging child activity
                uType,         // ✅ use actual type (kid/parent)
                action,
                description
            );

        } catch (Exception e) {
            System.out.println("Log error: " + e.getMessage());
        }
    }
}
// Who is logged in: a normal user (userId > 0) or an admin (adminId > 0).
// The two accounts live in different tables, so the screens need this switch.

public class Session {

    private final int userId;
    private final int adminId;
    private final String displayName;
    private final String loginName;

    private Session(int userId, int adminId, String displayName, String loginName) {
        this.userId = userId;
        this.adminId = adminId;
        this.displayName = displayName;
        this.loginName = loginName;
    }

    public static Session forUser(int userId, String fullName, String email) {
        return new Session(userId, 0, fullName, email);
    }

    public static Session forAdmin(int adminId, String fullName, String userName) {
        return new Session(0, adminId, fullName, userName);
    }

    public int getUserId() { return userId; }
    public int getAdminId() { return adminId; }
    public String getDisplayName() { return displayName; }
    public String getLoginName() { return loginName; }
    public boolean isAdmin() { return adminId > 0; }

    @Override
    public String toString() {
        return displayName + " (" + (isAdmin() ? "admin" : "user") + ")";
    }
}

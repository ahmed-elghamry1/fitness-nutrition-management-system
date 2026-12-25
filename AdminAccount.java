// Model of one row of dbo.[admin]. Admins are a separate table in this schema,
// they are not rows of Users, so they have their own login.

import java.time.LocalDateTime;

public class AdminAccount {

    private int adminId;
    private String userName;
    private String passwordHash;
    private String fullName;
    private boolean active = true;
    private LocalDateTime createdAt;

    public AdminAccount() {
    }

    public int getAdminId() { return adminId; }
    public void setAdminId(int adminId) { this.adminId = adminId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() { return fullName + " (" + userName + ")"; }
}

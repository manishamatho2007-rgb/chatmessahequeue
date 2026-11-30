/** Represents a chat user. */
public class User {
    private String userId;
    private String userName;

    public User(String userId, String userName) {
        this.userId = userId;
        this.userName = userName;
    }

    public String getUserId() { return userId; }
    public String getUserName() { return userName; }

    @Override
    public String toString() {
        return userId + " - " + userName;
    }
}

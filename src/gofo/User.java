package gofo;

/** What players and owners have in common. */
public abstract class User {
    private final String userName;
    private final String email;

    protected User(String userName, String email) {
        this.userName = Check.text(userName, "user name");
        this.email = Check.email(email);
    }

    public String userName() {
        return userName;
    }

    public String email() {
        return email;
    }
}

package gofo;

/** Someone who rents out playgrounds and earns money from bookings. */
public class Owner extends User {
    private int balance;

    public Owner(String userName, String email) {
        super(userName, email);
    }

    public int balance() {
        return balance;
    }

    void changeBalance(int amount) {
        balance += amount;
    }
}

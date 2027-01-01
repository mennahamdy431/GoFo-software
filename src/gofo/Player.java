package gofo;

/** Someone who books playgrounds. The balance is pretend money, used to pay for bookings. */
public class Player extends User {
    private int balance;

    public Player(String userName, String email) {
        super(userName, email);
    }

    public int balance() {
        return balance;
    }

    public void addMoney(int amount) {
        balance += Check.positive(amount, "amount");
    }

    void changeBalance(int amount) {
        balance += amount;
    }
}

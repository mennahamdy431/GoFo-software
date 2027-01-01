package gofo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/** The rules of GoFo. It knows nothing about the screen, so it can be tested on its own. */
public class BookingSystem {
    public static final int SMALLEST_SIZE = 800;
    private static final int HOURS_IN_DAY = 24;

    private final List<User> users = new ArrayList<>();
    private final List<Playground> playgrounds = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();

    public void register(User user) {
        Check.that(users.stream().noneMatch(u -> u.userName().equalsIgnoreCase(user.userName())),
                "This user name is taken");
        users.add(user);
    }

    public User findUser(String userName) {
        return users.stream().filter(u -> u.userName().equalsIgnoreCase(userName)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No user is called " + userName));
    }

    /** A new playground waits for the administrator before players can see it. */
    public void addPlayground(Playground playground) {
        Check.that(playgrounds.stream().noneMatch(p -> p.name().equalsIgnoreCase(playground.name())),
                "A playground with this name exists");
        playgrounds.add(playground);
    }

    public void approve(Playground playground) {
        Check.that(playground.size() >= SMALLEST_SIZE,
                "A playground needs at least " + SMALLEST_SIZE + " square metres");
        playground.approve();
    }

    public List<Playground> waitingForApproval() {
        return playgrounds.stream().filter(p -> !p.isApproved()).toList();
    }

    public Playground findPlayground(String name) {
        return playgrounds.stream().filter(p -> p.name().equalsIgnoreCase(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No playground is called " + name));
    }

    /** Approved playgrounds in a location, within a price, that are free at that time. */
    public List<Playground> search(String location, int highestPrice, LocalDate day, int hour) {
        return playgrounds.stream()
                .filter(Playground::isApproved)
                .filter(p -> p.location().equalsIgnoreCase(location))
                .filter(p -> p.pricePerHour() <= highestPrice)
                .filter(p -> isFree(p, day, hour))
                .toList();
    }

    public boolean isFree(Playground playground, LocalDate day, int hour) {
        return bookings.stream().noneMatch(b ->
                b.playground() == playground && b.day().equals(day) && b.hour() == hour);
    }

    public List<Integer> freeHours(Playground playground, LocalDate day) {
        return IntStream.range(0, HOURS_IN_DAY).filter(hour -> isFree(playground, day, hour)).boxed().toList();
    }

    /** Book one hour. Everything is checked first, so a refused booking changes nothing. */
    public Booking book(Player player, Playground playground, LocalDate day, int hour) {
        Check.that(playground.isApproved(), "This playground is not approved yet");
        Check.that(hour >= 0 && hour < HOURS_IN_DAY, "The hour must be from 0 to 23");
        Check.that(!day.isBefore(LocalDate.now()), "This day has passed");
        Check.that(isFree(playground, day, hour), "This hour is already booked");
        Check.that(player.balance() >= playground.pricePerHour(), "There is not enough money in the balance");

        player.changeBalance(-playground.pricePerHour());
        playground.owner().changeBalance(playground.pricePerHour());
        Booking booking = new Booking(playground, player, day, hour);
        bookings.add(booking);
        return booking;
    }

    /** Cancel a booking and give the money back. */
    public void cancel(Booking booking) {
        Check.that(bookings.remove(booking), "This booking does not exist");
        booking.player().changeBalance(booking.playground().pricePerHour());
        booking.playground().owner().changeBalance(-booking.playground().pricePerHour());
    }

    public List<Booking> bookingsOf(Player player) {
        return bookings.stream().filter(b -> b.player() == player).toList();
    }
}

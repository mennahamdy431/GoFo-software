package gofo;

import java.time.LocalDate;
import java.util.List;

/** Plain Java tests, so nothing has to be installed. */
public class GoFoTest {
    private static final LocalDate TOMORROW = LocalDate.now().plusDays(1);
    private static int passed;

    private final BookingSystem system = new BookingSystem();
    private final Owner owner = new Owner("owner", "owner@example.com");
    private final Player player = new Player("player", "player@example.com");
    private final Playground playground = new Playground("Star", "Giza", 200, 900, owner);

    private GoFoTest() {
        system.register(owner);
        system.register(player);
        player.addMoney(500);
        system.addPlayground(playground);
        system.approve(playground);
    }

    public static void main(String[] args) {
        new GoFoTest().bookingMovesMoneyAndBlocksTheHour();
        new GoFoTest().refusedBookingChangesNothing();
        new GoFoTest().cancellingUndoesEverything();
        new GoFoTest().searchUsesEveryFilter();
        new GoFoTest().onlyGoodPlaygroundsAreApproved();
        new GoFoTest().registrationRules();
        new GoFoTest().teamsHaveSixPlayers();
        System.out.println("All " + passed + " checks passed");
    }

    private void bookingMovesMoneyAndBlocksTheHour() {
        system.book(player, playground, TOMORROW, 18);
        check("player paid", 300, player.balance());
        check("owner earned", 200, owner.balance());
        check("hour is taken", false, system.isFree(playground, TOMORROW, 18));
        check("the next day is free", true, system.isFree(playground, TOMORROW.plusDays(1), 18));
        check("23 hours left", 23, system.freeHours(playground, TOMORROW).size());
    }

    private void refusedBookingChangesNothing() {
        system.book(player, playground, TOMORROW, 18);
        refused("already booked", () -> system.book(player, playground, TOMORROW, 18));
        refused("from 0 to 23", () -> system.book(player, playground, TOMORROW, 24));
        refused("has passed", () -> system.book(player, playground, LocalDate.now().minusDays(1), 10));
        system.book(player, playground, TOMORROW, 19);
        refused("not enough money", () -> system.book(player, playground, TOMORROW, 20));
        check("only two bookings were paid", 100, player.balance());
        check("only two bookings exist", 2, system.bookingsOf(player).size());
    }

    private void cancellingUndoesEverything() {
        Booking booking = system.book(player, playground, TOMORROW, 18);
        system.cancel(booking);
        check("money back", 500, player.balance());
        check("owner gives it back", 0, owner.balance());
        check("free again", true, system.isFree(playground, TOMORROW, 18));
        refused("does not exist", () -> system.cancel(booking));
    }

    private void searchUsesEveryFilter() {
        check("found", List.of(playground), system.search("giza", 200, TOMORROW, 18));
        check("other location", List.of(), system.search("Cairo", 200, TOMORROW, 18));
        check("too expensive", List.of(), system.search("Giza", 199, TOMORROW, 18));
        system.book(player, playground, TOMORROW, 18);
        check("busy", List.of(), system.search("Giza", 200, TOMORROW, 18));
    }

    private void onlyGoodPlaygroundsAreApproved() {
        Playground small = new Playground("Small", "Giza", 100, 799, owner);
        system.addPlayground(small);
        refused("at least 800", () -> system.approve(small));
        refused("not approved", () -> system.book(player, small, TOMORROW, 10));
        check("still waiting", List.of(small), system.waitingForApproval());
    }

    private void registrationRules() {
        refused("taken", () -> system.register(new Player("PLAYER", "other@example.com")));
        refused("valid email", () -> new Player("new", "not an email"));
        refused("can't be empty", () -> new Player(" ", "a@example.com"));
        refused("above 0", () -> player.addMoney(-5));
    }

    private void teamsHaveSixPlayers() {
        Team team = new Team("Lions");
        for (int i = 0; i < Team.FULL_SIZE; i++) {
            team.add(new Player("p" + i, "p@example.com"));
        }
        check("full", true, team.isFull());
        refused("team is full", () -> team.add(player));
        team.remove(team.players().get(0));
        team.add(player);
        refused("already in the team", () -> team.add(player));
    }

    private static void check(String name, Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(name + ": expected " + expected + " but got " + actual);
        }
        passed++;
    }

    private static void refused(String reason, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException problem) {
            check("reason", true, problem.getMessage().contains(reason));
            return;
        }
        throw new AssertionError("This should be refused: " + reason);
    }
}

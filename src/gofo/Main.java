package gofo;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** The menu. It only asks and prints, and leaves every decision to BookingSystem. */
public class Main {
    private static final String MENU = """

            1  Register a player        5  Search for a playground
            2  Register an owner        6  Book an hour
            3  Add a playground         7  My bookings
            4  Approve playgrounds      8  Cancel a booking
            0  Exit""";

    private final Scanner input = new Scanner(System.in);
    private final BookingSystem system = new BookingSystem();

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        System.out.println("Welcome to GoFo");
        while (true) {
            System.out.println(MENU);
            String choice = ask("Your choice");
            if (choice.equals("0") || choice.isEmpty()) {
                return;
            }
            try {
                act(choice);
            } catch (NumberFormatException problem) {
                System.out.println("That should be a whole number.");
            } catch (DateTimeParseException problem) {
                System.out.println("Write the day like this: " + LocalDate.now());
            } catch (IllegalArgumentException problem) {
                System.out.println(problem.getMessage() + ".");
            }
        }
    }

    private void act(String choice) {
        switch (choice) {
            case "1" -> {
                Player player = new Player(ask("User name"), ask("Email"));
                player.addMoney(askNumber("Starting balance"));
                system.register(player);
                System.out.println("Registered.");
            }
            case "2" -> {
                system.register(new Owner(ask("User name"), ask("Email")));
                System.out.println("Registered.");
            }
            case "3" -> addPlayground();
            case "4" -> approvePlaygrounds();
            case "5" -> print(system.search(ask("Location"), askNumber("Highest price"), askDay(), askNumber("Hour (0-23)")));
            case "6" -> {
                Player player = askPlayer();
                Playground playground = system.findPlayground(ask("Playground"));
                LocalDate day = askDay();
                System.out.println("Free hours: " + system.freeHours(playground, day));
                System.out.println("Booked: " + system.book(player, playground, day, askNumber("Hour (0-23)")));
                System.out.println("Balance: " + player.balance() + " EGP");
            }
            case "7" -> print(system.bookingsOf(askPlayer()));
            case "8" -> cancelBooking();
            default -> System.out.println("Choose a number from the menu.");
        }
    }

    private void addPlayground() {
        if (!(system.findUser(ask("Owner's user name")) instanceof Owner owner)) {
            throw new IllegalArgumentException("Only owners can add playgrounds");
        }
        system.addPlayground(new Playground(ask("Playground name"), ask("Location"),
                askNumber("Price per hour"), askNumber("Size in square metres"), owner));
        System.out.println("Added. It is waiting for approval.");
    }

    private void approvePlaygrounds() {
        for (Playground playground : system.waitingForApproval()) {
            System.out.println(playground);
            if (ask("Approve? (y/n)").equalsIgnoreCase("y")) {
                system.approve(playground);
                System.out.println("Approved.");
            }
        }
    }

    private void cancelBooking() {
        List<Booking> bookings = system.bookingsOf(askPlayer());
        for (int i = 0; i < bookings.size(); i++) {
            System.out.println((i + 1) + "  " + bookings.get(i));
        }
        int number = askNumber("Which one");
        Check.that(number >= 1 && number <= bookings.size(), "There is no booking with this number");
        system.cancel(bookings.get(number - 1));
        System.out.println("Cancelled, and the money is back.");
    }

    private Player askPlayer() {
        if (system.findUser(ask("Player's user name")) instanceof Player player) {
            return player;
        }
        throw new IllegalArgumentException("Only players can do this");
    }

    private String ask(String question) {
        System.out.print(question + ": ");
        return input.hasNextLine() ? input.nextLine().trim() : "";
    }

    private int askNumber(String question) {
        return Integer.parseInt(ask(question));
    }

    private LocalDate askDay() {
        return LocalDate.parse(ask("Day (year-month-day)"));
    }

    private static void print(List<?> items) {
        if (items.isEmpty()) {
            System.out.println("Nothing found.");
        }
        items.forEach(System.out::println);
    }
}

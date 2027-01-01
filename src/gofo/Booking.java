package gofo;

import java.time.LocalDate;

/** One hour on one day. Hour 18 means from 18:00 to 19:00. */
public record Booking(Playground playground, Player player, LocalDate day, int hour) {
    @Override
    public String toString() {
        return String.format("%s on %s at %02d:00 for %s", playground.name(), day, hour, player.userName());
    }
}

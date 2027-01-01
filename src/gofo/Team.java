package gofo;

import java.util.ArrayList;
import java.util.List;

/** Up to six players who play together. */
public class Team {
    public static final int FULL_SIZE = 6;

    private final String name;
    private final List<Player> players = new ArrayList<>();

    public Team(String name) {
        this.name = Check.text(name, "team name");
    }

    public void add(Player player) {
        Check.that(!players.contains(player), player.userName() + " is already in the team");
        Check.that(!isFull(), "The team is full");
        players.add(player);
    }

    public void remove(Player player) {
        Check.that(players.remove(player), player.userName() + " is not in the team");
    }

    public boolean isFull() {
        return players.size() == FULL_SIZE;
    }

    public List<Player> players() {
        return List.copyOf(players);
    }

    public String name() {
        return name;
    }
}

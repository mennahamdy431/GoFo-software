package gofo;

/** A football playground that can be booked by the hour, once the administrator approves it. */
public class Playground {
    private final String name;
    private final String location;
    private final int pricePerHour;
    private final int size;
    private final Owner owner;
    private boolean approved;

    public Playground(String name, String location, int pricePerHour, int size, Owner owner) {
        this.name = Check.text(name, "playground name");
        this.location = Check.text(location, "location");
        this.pricePerHour = Check.positive(pricePerHour, "price");
        this.size = Check.positive(size, "size");
        this.owner = owner;
    }

    public String name() {
        return name;
    }

    public String location() {
        return location;
    }

    public int pricePerHour() {
        return pricePerHour;
    }

    public int size() {
        return size;
    }

    public Owner owner() {
        return owner;
    }

    public boolean isApproved() {
        return approved;
    }

    void approve() {
        approved = true;
    }

    @Override
    public String toString() {
        return name + ", " + location + ", " + size + " square metres, " + pricePerHour + " EGP an hour";
    }
}

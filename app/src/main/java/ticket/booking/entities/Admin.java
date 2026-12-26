package ticket.booking.entities;

public class Admin {
    private String name;
    private String hashedPassword;

    public Admin() {}

    public Admin(String name, String hashedPassword) {
        this.name = name;
        this.hashedPassword = hashedPassword;
    }

    public String getName() { return name; }
    public String getHashedPassword() { return hashedPassword; }
    public void setName(String name) { this.name = name; }
    public void setHashedPassword(String hashedPassword) { this.hashedPassword = hashedPassword; }
}
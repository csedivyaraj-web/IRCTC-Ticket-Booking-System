package ticket.booking.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;

public class User {
    private String name;
    private String password;
    private String hashPassword;
    private List<Ticket> ticketsBooked;
    private String userId;
    private boolean blocked;

    public User(String name, String password, String hashPassword, List<Ticket> ticketsBooked, String userId) {
        this.name = name;
        this.password = password;
        this.hashPassword = hashPassword;
        this.ticketsBooked = ticketsBooked;
        this.userId = userId;
    }

    public User() {
    }

    public String getname() {
        return name;
    }

    @JsonIgnore
    public String getPassword()
    {
        return password;
    }

    public String getHashPassword()
    {
        return hashPassword;
    }

    public List<Ticket> getTicketsBooked()
    {
        return ticketsBooked;
    }

    public void printTickets()
    {
        for (Ticket ticket : ticketsBooked) {
            System.out.println(ticket.getTicketInfo());
        }
    }

    public String getUserId()
    {
        return userId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setHashedPassword(String hashedPassword) {
        this.hashPassword = hashedPassword;
    }

    public void setTicketsBooked(List<Ticket> ticketsBooked) {
        this.ticketsBooked = ticketsBooked;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public boolean isBlocked() { return blocked; }
    public void setBlocked(boolean blocked) { this.blocked = blocked; }

    @JsonIgnore
    public String getHashedPassword() {
        return hashPassword;
    }
}

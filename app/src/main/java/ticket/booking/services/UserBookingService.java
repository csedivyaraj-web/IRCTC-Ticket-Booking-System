package ticket.booking.services;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import ticket.booking.entities.Ticket;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.util.UserServiceUtil;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


public class UserBookingService {
    //private but global across all UserBookingSer --user
    private User user;
    private static final String USER_PATH = "app/src/main/java/ticket/booking/localDb/users.json";
    private List<User> userList;
    private List<Train> available_trains;
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);


    public UserBookingService(User usr) throws IOException//suppose file not found can throw IOexception and caller may catch it
    {
        this.user = usr;
        loadUsers();
    }

    public UserBookingService() throws IOException
    {
        loadUsers();
    }

    private List<User> loadUsers() throws IOException
    {
        File users = new File(USER_PATH);//converts JSON to plain textreturn objectMapper.readValue(users, new TypeReference<List<User>>(){});//deserialization Runtime resolving the type
        return userList = objectMapper.readValue(users, new TypeReference<List<User>>(){});
    }

    public Boolean loginUser()
    {
        //lambda : password and name must match
        Optional<User> foundUser = userList.stream().filter(user1 ->
                user1.getname().equalsIgnoreCase(user.getname()) && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword())).findFirst();

        return foundUser.isPresent();
    }

    public Boolean signUp(User user1)
    {
        if (!reload()) return false;

        boolean taken = userList.stream()
                .anyMatch(u -> u.getname().equalsIgnoreCase(user1.getname()));

        if (taken) return false;

        userList.add(user1);
        try {
            saveUserListToFile();
            return true;
        }
        catch (IOException ex) {
            userList.remove(user1);   // undo if saving fails
            return false;
        }
    }

    private void saveUserListToFile() throws IOException
    {
        File userfile = new File(USER_PATH);
        objectMapper.writeValue(userfile , userList);
    }

    //JSON --> out OBJ deserialize
    //OBJ --> JSON serialize

    public void fetchBooking()
    {
        reload();

        Optional<User> user1 = userList.stream().filter(user2 -> user2.getname().equalsIgnoreCase(user.getname()) &&
                UserServiceUtil.checkPassword(user.getPassword(),user2.getHashedPassword())).findFirst();

        if (user1.isPresent()){
            user1.get().printTickets();
            return;
        }
    }

    public Boolean cancelBooking(String ticketId)
    {
        if (!reload()) return false;

        Optional<User> userOptional = userList.stream().filter(user1 -> user1.getname().equalsIgnoreCase(user.getname()) &&
                UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword())).findFirst();

        if (!userOptional.isPresent()) return false;

        List<Ticket> tickets = userOptional.get().getTicketsBooked();
        Optional<Ticket> ticketOptional = tickets.stream()
                .filter(t -> t.getTicketId().equals(ticketId)).findFirst();

        if (!ticketOptional.isPresent()) return false;

        Ticket ticket = ticketOptional.get();
        tickets.remove(ticket);

        try {
            saveUserListToFile();   // save the cancellation first

            if (ticket.getTrain() != null && ticket.getRow() != null && ticket.getSeat() != null
                    && !new TrainService().freeSeat(ticket.getTrain().getTrainId(), ticket.getRow(), ticket.getSeat()))
            {
                throw new IOException("Seat not found");
            }
            return true;
        }
        catch (IOException ex)
        {
            tickets.add(ticket);    // undo if anything failed
            try {
                saveUserListToFile();
            }
            catch (IOException restoreFailed) {
                System.out.println("Could not restore ticket " + ticketId);
            }
            return false;
        }
    }

    public List<Train> getTrains(String source  ,String dest)
    {
        try {
            TrainService trainService = new TrainService();
            return trainService.searchTrain(source,dest);
        }
        catch (IOException ex)
        {
            return new ArrayList<>();
        }
    }

    public List<List<Integer>> fetchSeats(Train trainSelectedForBooking) {
        try {
            return new TrainService().getSeats(trainSelectedForBooking.getTrainId());   // latest seats from file
        }
        catch (IOException ex) {
            return new ArrayList<>();
        }
    }

    public Boolean bookTrainSeat(Train train, int row, int seat,
                                 String source, String destination, String date)
    {

        if (!reload()) return false;

        Optional<User> userOptional = userList.stream().filter(user1 -> user1.getname().equalsIgnoreCase(user.getname()) &&
                UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword())).findFirst();

        if (!userOptional.isPresent() || userOptional.get().isBlocked()) return false;

        try {
            TrainService trainService = new TrainService();
            if (!trainService.bookSeat(train.getTrainId(), row, seat)) return false;

            Ticket ticket = new Ticket(UUID.randomUUID().toString(), userOptional.get().getUserId(),
                    source, destination, date, train);
            ticket.setRow(row);
            ticket.setSeat(seat);
            userOptional.get().getTicketsBooked().add(ticket);

            try {
                saveUserListToFile();
            }
            catch (IOException ex) {
                userOptional.get().getTicketsBooked().remove(ticket);
                trainService.freeSeat(train.getTrainId(), row, seat);   // undo
                return false;
            }
            return true;
        }
        catch (IOException ex) {
            return false;
        }
    }

    // re-read users.json so changes made by the other app are not lost
    private boolean reload()
    {
        try {
            loadUsers();
            return true;
        }
        catch (IOException ex) {
            return false;
        }
    }

    public List<User> getAllUsers()
    {
        return userList;
    }

    public boolean setBlocked(String name, boolean blocked) throws IOException
    {
        loadUsers();
        for (User u : userList)
        {
            if (u.getname().equalsIgnoreCase(name))
            {
                u.setBlocked(blocked);
                saveUserListToFile();
                return true;
            }
        }
        return false;
    }

    public boolean isCurrentUserBlocked()
    {
        reload();
        return userList.stream()
                .anyMatch(u -> u.getname().equalsIgnoreCase(user.getname()) && u.isBlocked());
    }
}

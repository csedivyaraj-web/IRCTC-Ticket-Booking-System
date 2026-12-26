package ticket.booking.services;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Ticket;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.util.UserServiceUtil;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserBookingService {
    //private but global across all UserBookingSer --user
    private User user;
    private static final String USER_PATH = "app/src/main/java/ticket/booking/localDb/users.json";
    private List<User> userList;
    private List<Train> available_trains;
    private static final ObjectMapper objectMapper = new ObjectMapper();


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
        File users = new File(USER_PATH);//converts JSON to plain text
        return objectMapper.readValue(users, new TypeReference<List<User>>(){});//deserialization Runtime resolving the type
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
        try {
            userList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        }

        catch (IOException ex)
        {
            return Boolean.FALSE;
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
        Optional<User> user1 = userList.stream().filter(user2 -> user2.getname().equalsIgnoreCase(user.getname()) &&
                UserServiceUtil.checkPassword(user.getPassword(),user2.getHashedPassword())).findFirst();

        if (user1.isPresent()){
            user1.get().printTickets();
            return;
        }
    }

    public Boolean cancelBooking(String ticketId)
    {
        Optional<User> userOptional = userList.stream().filter(user1 -> user1.getname().equals(user.getname()) &&
                UserServiceUtil.checkPassword(user.getPassword() , user1.getHashedPassword())).findFirst();

        if (userOptional.isPresent())
        {
            //cancellation
            Optional<Ticket> ticketOptional = userOptional.get().getTicketsBooked().stream().
                    filter(ticket -> ticket.getTicketId().equals(ticketId)).findFirst();

            if (ticketOptional.isPresent())
            {
                userOptional.get().getTicketsBooked().remove(ticketOptional.get());
                return Boolean.TRUE;
            }
            return Boolean.FALSE;
        }

        return Boolean.FALSE;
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
        return trainSelectedForBooking.getSeats();
    }

//    public Boolean bookTrainSeat(Train trainSelectedForBooking, int row, int col) {
//        trainSelectedForBooking.;
//    }
}

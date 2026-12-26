package ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import ticket.booking.entities.Admin;
import ticket.booking.util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class AdminService {
    private static final String ADMIN_PATH = "app/src/main/java/ticket/booking/localDb/admins.json";
    private final ObjectMapper objectMapper = new ObjectMapper()
            .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
    private final List<Admin> adminList;

    public AdminService() throws IOException {
        adminList = objectMapper.readValue(new File(ADMIN_PATH), new TypeReference<List<Admin>>() {});
    }

    public boolean hasAdmin() {
        return !adminList.isEmpty();
    }

    public boolean createFirstAdmin(String name, String password) throws IOException {
        if (hasAdmin()) return false;

        adminList.add(new Admin(name, UserServiceUtil.hashPassword(password)));
        objectMapper.writeValue(new File(ADMIN_PATH), adminList);
        return true;
    }

    public boolean login(String name, String password) {
        return adminList.stream().anyMatch(a -> a.getName().equalsIgnoreCase(name)
                && UserServiceUtil.checkPassword(password, a.getHashedPassword()));
    }
}
package ticket.booking.util;

import org.mindrot.jbcrypt.BCrypt;
//CONCEPT_________________=====>
//- Hashing: Converts a password into a fixed-length, one-way hash.
//Example: hello123 → ABC123
//
//- Salting: Adds a random string to the password before hashing.
//        Example: hello123 + X7P9 → XYZ789
//        - Hashing protects the original password.
//
//- Salting ensures identical passwords produce different hashes.
//        Real-world algorithms: Argon2id, bcrypt, scrypt.

public class UserServiceUtil {
    public static String hashPassword(String plainPassword)
    {
        return BCrypt.hashpw(plainPassword , BCrypt.gensalt());
    }

    public static Boolean checkPassword(String plainPassword , String hashedPassword)
    {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }
}

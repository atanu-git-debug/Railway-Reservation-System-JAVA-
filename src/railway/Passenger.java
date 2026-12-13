package railway;

import java.io.Serializable;
import java.util.UUID;

public class Passenger implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String name;
    private final String email;
    private final String passwordSalt;
    private final String passwordHash;

    public Passenger(String name, String email, String passwordSalt, String passwordHash) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.email = email.toLowerCase();
        this.passwordSalt = passwordSalt;
        this.passwordHash = passwordHash;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordSalt() { return passwordSalt; }
    public String getPasswordHash() { return passwordHash; }
}

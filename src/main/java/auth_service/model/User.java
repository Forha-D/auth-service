package auth_service.model;

import java.time.Instant;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "users")
public class User {

    @Id
    private String id;
    private String email;
    private String password;
    private List<String> roles;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;
    private boolean isActive;
}

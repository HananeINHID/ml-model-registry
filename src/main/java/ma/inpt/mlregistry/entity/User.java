
package ma.inpt.mlregistry.entity;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(name = "uk_users_email", columnNames = "email"))
public class User {

    @Id
    private String id;

    private String title;
    private String firstName;
    private String lastName;
    private String email;
    private String picture;

    private Instant registerDate;

    @Valid
    @Embedded
    private Location location;

    public User() {}

    @PrePersist
    public void generateId() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        if (registerDate == null) {
            registerDate = Instant.now();
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPicture() { return picture; }
    public void setPicture(String picture) {
        this.picture = picture;
    }

    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
    public Instant getRegisterDate() { return registerDate; }
}

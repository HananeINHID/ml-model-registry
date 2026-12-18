package ma.inpt.mlregistry.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Embeddable
public class Location {

    public static final String TIMEZONE_PATTERN = "[+-](?:[0-9]|1[0-4]):[0-5][0-9]";

    @NotBlank
    @Size(min = 5, max = 100)
    @Column(length = 100)
    private String street;

    @NotBlank
    @Size(min = 2, max = 30)
    @Column(length = 30)
    private String city;

    @NotBlank
    @Size(min = 2, max = 30)
    @Column(length = 30)
    private String state;

    @NotBlank
    @Size(min = 2, max = 30)
    @Column(length = 30)
    private String country;

    @NotBlank
    @Pattern(regexp = TIMEZONE_PATTERN)
    @Column(length = 6)
    private String timezone;

    public Location() {}

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
}

package book_recommendation_system_v2.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Förfrågan för användarregistrering med e-post och lösenord.
 */
public class RegisterRequest {

    @NotBlank(message = "Namn krävs")
    @Size(min = 2, max = 100, message = "Namn måste vara mellan 2 och 100 tecken")
    private String name;

    @NotBlank(message = "E-post krävs")
    @Email(message = "Ogiltig e-postadress")
    private String email;

    @NotBlank(message = "Lösenord krävs")
    @Size(min = 6, max = 128, message = "Lösenord måste vara mellan 6 och 128 tecken")
    private String password;

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

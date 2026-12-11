package book_recommendation_system_v2.service;

import book_recommendation_system_v2.model.User;
import book_recommendation_system_v2.repository.UserRepository;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.Optional;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tjänst för att verifiera OAuth2-tokens från Google och GitHub och
 * skapa eller hämta användare från databasen.
 */
@Service
@Transactional
public class OAuth2Service {

    private final UserRepository userRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public OAuth2Service(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Verifierar en OAuth2-token och returnerar den motsvarande användaren.
     * Om användaren inte finns skapas den.
     */
    public User authenticate(String provider, String token) {
        switch (provider) {
            case "google":
                return authenticateGoogle(token);
            case "github":
                return authenticateGitHub(token);
            default:
                throw new IllegalArgumentException("Okänd OAuth2-provider: " + provider);
        }
    }

    /**
     * Verifierar en Google ID-token via Google's tokeninfo-endpoint.
     */
    private User authenticateGoogle(String idToken) {
        try {
            String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" + idToken;
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

            HttpResponse<String> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("Ogiltig Google ID-token: HTTP " + response.statusCode());
            }

            Map<String, Object> info = objectMapper.readValue(response.body(), Map.class);

            String email = (String) info.get("email");
            String name = (String) info.get("name");
            String picture = (String) info.get("picture");
            String providerId = (String) info.get("sub");

            if (email == null) {
                throw new RuntimeException("Google ID-token innehåller ingen e-postadress");
            }

            return findOrCreateUser("google", providerId, email, name, picture, true);

        } catch (Exception e) {
            throw new RuntimeException("Kunde inte verifiera Google ID-token: " + e.getMessage(), e);
        }
    }

    /**
     * Verifierar en GitHub access token genom att anropa GitHub API.
     */
    private User authenticateGitHub(String accessToken) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.github.com/user"))
                .header("Authorization", "Bearer " + accessToken)
                .header("Accept", "application/vnd.github.v3+json")
                .GET()
                .build();

            HttpResponse<String> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("Ogiltig GitHub access token: HTTP " + response.statusCode());
            }

            Map<String, Object> info = objectMapper.readValue(response.body(), Map.class);

            String providerId = String.valueOf(info.get("id"));
            String login = (String) info.get("login");
            String name = (String) info.get("name");
            String avatarUrl = (String) info.get("avatar_url");

            // GitHub returnerar inte alltid email i /user, behöver ev. /user/emails
            String email = (String) info.get("email");
            if (email == null || email.isEmpty()) {
                email = login + "@github.local";
            }

            return findOrCreateUser("github", providerId, email, name != null ? name : login, avatarUrl, false);

        } catch (Exception e) {
            throw new RuntimeException("Kunde inte verifiera GitHub access token: " + e.getMessage(), e);
        }
    }

    /**
     * Hittar befintlig användare eller skapar en ny.
     */
    private User findOrCreateUser(String provider, String providerId, String email,
                                  String name, String avatarUrl, boolean emailVerified) {

        Optional<User> existing = userRepository.findByProviderAndProviderId(provider, providerId);
        if (existing.isPresent()) {
            User user = existing.get();
            // Uppdatera information om den har ändrats
            user.setEmail(email);
            user.setName(name);
            user.setAvatarUrl(avatarUrl);
            user.setEmailVerified(emailVerified);
            return userRepository.save(user);
        }

        // Kolla om e-postadressen redan finns med en annan provider
        Optional<User> existingByEmail = userRepository.findByEmail(email);
        if (existingByEmail.isPresent()) {
            User user = existingByEmail.get();
            user.setProvider(provider);
            user.setProviderId(providerId);
            user.setAvatarUrl(avatarUrl);
            user.setEmailVerified(emailVerified);
            return userRepository.save(user);
        }

        // Skapa ny användare
        User newUser = new User();
        newUser.setEmail(email);
        newUser.setPassword(""); // Inget lösenord för OAuth2-användare
        newUser.setName(name != null ? name : "Användare");
        newUser.setProvider(provider);
        newUser.setProviderId(providerId);
        newUser.setAvatarUrl(avatarUrl);
        newUser.setEmailVerified(emailVerified);
        return userRepository.save(newUser);
    }
}

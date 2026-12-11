package book_recommendation_system_v2.dto;

/**
 * Förfrågan för OAuth2-inloggning med en access token eller ID token från
 * Google eller GitHub.
 */
public class OAuth2TokenRequest {

    private String provider; // "google" eller "github"
    private String token;    // ID token (Google) eller access token (GitHub)

    public OAuth2TokenRequest() {}

    public OAuth2TokenRequest(String provider, String token) {
        this.provider = provider;
        this.token = token;
    }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}

package book_recommendation_system_v2.security.oauth2;

import java.util.Map;

/**
 * Extraherar användarinformation från OAuth2-providern (Google eller GitHub).
 */
public class OAuth2UserInfo {

    private String name;
    private String email;
    private String imageUrl;
    private String provider;
    private String providerId;

    private OAuth2UserInfo() {}

    public static OAuth2UserInfo fromGoogle(Map<String, Object> attributes) {
        OAuth2UserInfo info = new OAuth2UserInfo();
        info.provider = "google";
        info.providerId = String.valueOf(attributes.get("sub"));
        info.name = (String) attributes.get("name");
        info.email = (String) attributes.get("email");
        info.imageUrl = (String) attributes.get("picture");
        return info;
    }

    public static OAuth2UserInfo fromGitHub(Map<String, Object> attributes) {
        OAuth2UserInfo info = new OAuth2UserInfo();
        info.provider = "github";
        info.providerId = String.valueOf(attributes.get("id"));
        info.name = (String) attributes.get("login");
        info.email = (String) attributes.get("email"); // kan vara null om ej publikt
        info.imageUrl = (String) attributes.get("avatar_url");
        return info;
    }

    // Getters
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getImageUrl() { return imageUrl; }
    public String getProvider() { return provider; }
    public String getProviderId() { return providerId; }
}

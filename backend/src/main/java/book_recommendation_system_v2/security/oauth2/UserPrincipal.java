package book_recommendation_system_v2.security.oauth2;

import book_recommendation_system_v2.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

/**
 * Representerar en inloggad användare (både lokal och OAuth2).
 */
public class UserPrincipal implements OAuth2User {

    private Long id;
    private String email;
    private String name;
    private String provider;
    private String providerId;
    private String avatarUrl;
    private boolean emailVerified;
    private Map<String, Object> attributes;

    public UserPrincipal(User user, Map<String, Object> attributes) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.name = user.getName();
        this.provider = user.getProvider();
        this.providerId = user.getProviderId();
        this.avatarUrl = user.getAvatarUrl();
        this.emailVerified = user.isEmailVerified();
        this.attributes = attributes;
    }

    // Getters
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getDisplayName() { return name; }
    public String getProvider() { return provider; }
    public String getProviderId() { return providerId; }
    public String getAvatarUrl() { return avatarUrl; }
    public boolean isEmailVerified() { return emailVerified; }
    public Map<String, Object> getAttributes() { return attributes; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
    }

    // OAuth2User.getName() returnerar e-postadressen som används som principal-namn
    @Override
    public String getName() {
        return email;
    }
}

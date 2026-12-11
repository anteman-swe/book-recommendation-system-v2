package book_recommendation_system_v2.security.oauth2;

import book_recommendation_system_v2.model.User;
import book_recommendation_system_v2.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * Hanterar OAuth2-användare från Google och GitHub.
 * Skapar eller hämtar användare från databasen baserat på provider och providerId.
 */
@Service
@Transactional
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private static final Logger log = LoggerFactory.getLogger(CustomOAuth2UserService.class);

    private final UserRepository userRepository;

    public CustomOAuth2UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = oAuth2User.getAttributes();

        OAuth2UserInfo userInfo;
        switch (registrationId) {
            case "google" -> userInfo = OAuth2UserInfo.fromGoogle(attributes);
            case "github" -> userInfo = OAuth2UserInfo.fromGitHub(attributes);
            default -> throw new IllegalArgumentException("Okänd OAuth2-provider: " + registrationId);
        }

        // Försök hitta befintlig användare
        User user = userRepository.findByProviderAndProviderId(userInfo.getProvider(), userInfo.getProviderId())
            .orElseGet(() -> {
                // Skapa ny användare om inte finns
                User newUser = new User();
                newUser.setEmail(userInfo.getEmail() != null ? userInfo.getEmail() : userInfo.getProviderId() + "@" + userInfo.getProvider() + ".local");
                newUser.setPassword("");
                newUser.setName(userInfo.getName() != null ? userInfo.getName() : "Användare");
                newUser.setProvider(userInfo.getProvider());
                newUser.setProviderId(userInfo.getProviderId());
                newUser.setAvatarUrl(userInfo.getImageUrl());
                newUser.setEmailVerified(userInfo.getEmail() != null);
                return userRepository.save(newUser);
            });

        log.info("OAuth2-inloggning: {} ({})", user.getEmail(), user.getProvider());

        return new UserPrincipal(user, attributes);
    }
}

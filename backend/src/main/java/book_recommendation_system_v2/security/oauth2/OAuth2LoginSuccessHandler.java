package book_recommendation_system_v2.security.oauth2;

import book_recommendation_system_v2.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Hanterar lyckad OAuth2-inloggning.
 * Genererar en JWT-token och returnerar användarinformation som JSON.
 */
@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(OAuth2LoginSuccessHandler.class);

    private final ObjectMapper objectMapper;
    private final JwtUtil jwtUtil;

    public OAuth2LoginSuccessHandler(ObjectMapper objectMapper, JwtUtil jwtUtil) {
        this.objectMapper = objectMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        log.info("OAuth2-inloggning lyckad: {} ({})", userPrincipal.getEmail(), userPrincipal.getProvider());

        // Generera JWT-token för den inloggade användaren
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
            userPrincipal.getEmail(),
            userPrincipal.getProviderId(), // används som lösenord placeholder för OAuth2-användare
            Collections.singletonList(
                new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER")
            )
        );
        String token = jwtUtil.generateToken(userDetails);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);

        Map<String, Object> body = new HashMap<>();
        body.put("status", "success");
        body.put("message", "Inloggad via " + userPrincipal.getProvider());
        body.put("token", token);
        body.put("user", Map.of(
            "id", userPrincipal.getId(),
            "email", userPrincipal.getEmail(),
            "name", userPrincipal.getDisplayName(),
            "provider", userPrincipal.getProvider(),
            "providerId", userPrincipal.getProviderId(),
            "avatarUrl", userPrincipal.getAvatarUrl(),
            "emailVerified", userPrincipal.isEmailVerified()
        ));

        objectMapper.writeValue(response.getWriter(), body);
    }
}

package book_recommendation_system_v2.controller;

import book_recommendation_system_v2.dto.AuthResponse;
import book_recommendation_system_v2.dto.OAuth2TokenRequest;
import book_recommendation_system_v2.dto.UserResponse;
import book_recommendation_system_v2.model.User;
import book_recommendation_system_v2.repository.UserRepository;
import book_recommendation_system_v2.security.JwtUtil;
import book_recommendation_system_v2.service.OAuth2Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

/**
 * REST-controller för OAuth2-inloggning (Google, GitHub).
 * Tar emot en access token eller ID token från frontend, verifierar den med
 * respektive provider och returnerar en JWT-token.
 */
@RestController
@RequestMapping("/auth/oauth2")
public class OAuth2Controller {

    private static final Logger log = LoggerFactory.getLogger(OAuth2Controller.class);

    private final OAuth2Service oAuth2Service;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public OAuth2Controller(OAuth2Service oAuth2Service,
                            UserRepository userRepository,
                            JwtUtil jwtUtil) {
        this.oAuth2Service = oAuth2Service;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Logga in med OAuth2 (Google eller GitHub).
     * Förväntar sig en JSON med "provider" och "token".
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody OAuth2TokenRequest request) {
        if (request.getProvider() == null || request.getToken() == null) {
            return ResponseEntity.badRequest()
                .body(AuthResponse.error("Provider och token krävs"));
        }

        try {
            User user = oAuth2Service.authenticate(request.getProvider(), request.getToken());

            UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getEmail(), user.getPassword(),
                Collections.singletonList(
                    new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER")
                )
            );

            String token = jwtUtil.generateToken(userDetails);

            log.info("OAuth2-inloggning lyckad: {} ({})", user.getEmail(), user.getProvider());

            return ResponseEntity.ok(AuthResponse.success(
                "Inloggad via " + user.getProvider(),
                toUserResponse(user),
                token
            ));

        } catch (Exception e) {
            log.error("OAuth2-inloggning misslyckades: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(AuthResponse.error("Ogiltig " + request.getProvider() + "-token: " + e.getMessage()));
        }
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getName(),
            user.getProvider(),
            user.getProviderId(),
            user.getAvatarUrl(),
            user.isEmailVerified()
        );
    }
}

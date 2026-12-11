package book_recommendation_system_v2.controller;

import book_recommendation_system_v2.dto.AuthResponse;
import book_recommendation_system_v2.dto.LoginRequest;
import book_recommendation_system_v2.dto.RegisterRequest;
import book_recommendation_system_v2.dto.UserResponse;
import book_recommendation_system_v2.model.User;
import book_recommendation_system_v2.repository.UserRepository;
import book_recommendation_system_v2.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

/**
 * REST-controller för autentisering.
 * Stödjer:
 *   - POST /auth/register - registrering med e-post/lösenord
 *   - POST /auth/login - inloggning med e-post/lösenord
 *   - GET  /auth/user - hämta inloggad användare
 *   - POST /auth/logout - utloggning
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Registrera ny användare med e-post och lösenord.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest()
                .body(AuthResponse.error("E-postadressen är redan registrerad"));
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());
        user.setProvider("local");
        user.setProviderId(null);
        user.setAvatarUrl(null);
        user.setEmailVerified(false);

        userRepository.save(user);

        log.info("Ny användare registrerad: {}", user.getEmail());

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
            user.getEmail(), user.getPassword(),
            Collections.singletonList(
                new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER")
            )
        );

        String token = jwtUtil.generateToken(userDetails);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(AuthResponse.success("Användare registrerad", toUserResponse(user), token));
    }

    /**
     * Logga in med e-post och lösenord.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new RuntimeException("Användare inte funnen"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(AuthResponse.error("Felaktigt lösenord"));
        }

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
            user.getEmail(), user.getPassword(),
            Collections.singletonList(
                new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER")
            )
        );

        Authentication authentication = new UsernamePasswordAuthenticationToken(
            userDetails, null, userDetails.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String token = jwtUtil.generateToken(userDetails);

        log.info("Användare inloggad: {}", user.getEmail());

        return ResponseEntity.ok(AuthResponse.success("Inloggning lyckad", toUserResponse(user), token));
    }

    /**
     * Hämta information om den inloggade användaren.
     */
    @GetMapping("/user")
    public ResponseEntity<UserResponse> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Användare inte funnen"));

        return ResponseEntity.ok(toUserResponse(user));
    }

    /**
     * Logga ut (invalidera session på klientsidan).
     */
    @PostMapping("/logout")
    public ResponseEntity<AuthResponse> logout() {
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(AuthResponse.success("Utloggad", null, null));
    }

    /**
     * OAuth2-fel.
     */
    @GetMapping("/oauth2/error")
    public ResponseEntity<AuthResponse> oauth2Error() {
        return ResponseEntity.badRequest()
            .body(AuthResponse.error("OAuth2-inloggning misslyckades"));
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

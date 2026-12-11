package book_recommendation_system_v2.dto;

import java.util.Map;

/**
 * Svar från autentiseringsendpoints.
 */
public class AuthResponse {

    private String status;
    private String message;
    private UserResponse user;
    private String token;

    public AuthResponse() {}

    public AuthResponse(String status, String message, UserResponse user, String token) {
        this.status = status;
        this.message = message;
        this.user = user;
        this.token = token;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public UserResponse getUser() { return user; }
    public void setUser(UserResponse user) { this.user = user; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public static AuthResponse success(String message, UserResponse user, String token) {
        return new AuthResponse("success", message, user, token);
    }

    public static AuthResponse error(String message) {
        return new AuthResponse("error", message, null, null);
    }
}
